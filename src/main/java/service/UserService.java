package service;

import fachwert.events.*;
import fachwert.message.Message;
import fachwert.message.MessageType;
import fachwert.message.NotAcknowledgePayload;
import fachwert.message.TextPayload;
import fachwert.state.MsgState;
import fachwert.state.SysState;
import fachwert.state.UiState;
import lombok.Setter;
import material.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;
import java.util.function.Consumer;

import static fachwert.message.NotAcknowledgeErrorCodes.*;
import static werkzeug.AnsiColor.*;
import static werkzeug.AnsiColor.colorize;
import static werkzeug.DebugPrinter.*;
import static werkzeug.DebugPrinter.DebugCategory.*;
import static werkzeug.InetAddressHelper.InetEqualsLongAddress;

@Service
public class UserService extends AService {
    private static final int MAX_INBOX_MESSAGES = 25;
    private final Queue<String> inboxMessages = new LinkedList<>(); // Ringbuffer
    private int currentMessageIndex = -1; // Aktuelle Nachricht beim Durchscrollen

    private final Dispatcher dispatcher;
    private User currentUser;
    private List<User> userList;
    private UiState currentUiState = UiState.START;
    private SysState sysState = SysState.ONLINE;

    @Setter
    private Consumer<String> outputConsumer;
    @Setter
    private Consumer<String> inboxConsumer;
    @Setter
    private Consumer<String> clearConsumer;

    @Autowired
    public UserService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        userList = new ArrayList<>();

        dispatcher.getEvents()
                .ofType(ResponseUserListEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(ReceiveAcknowledgeEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(ReceiveNotAcknowledgeEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(ReceiveTextEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(DisconnectUserEvent.class)
                .subscribe(eventQueue::offer);
    }


    @Override
    void handleEvent(IEvent event) {
        try {
            switch (event) {
                case ResponseUserListEvent responseEvent -> handleResponseUserListEvent(responseEvent);
                case UserInputCancelEvent cancelEvent -> handleUserInputCancelEvent(cancelEvent);
                case ReceiveAcknowledgeEvent ackEvent -> handleReceiveAcknowledgeEvent(ackEvent);
                case ReceiveNotAcknowledgeEvent nackEvent -> handleReceiveNotAcknowledgeEvent(nackEvent);
                case ReceiveTextEvent textEvent -> handleReceiveTextEvent(textEvent);
                case DisconnectUserEvent disEvent -> handleDisconnectUserEvent(disEvent);

                default -> DebugPrinter.debug("Unhandled event type: " + event.getClass().getSimpleName());
            }
        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error processing event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleDisconnectUserEvent(DisconnectUserEvent disEvent) {
        InetAddress disAddress = disEvent.disconnectUser();

        boolean found = false;
        for (User user : userList) {
            if (user.getAddress().equals(disAddress)) {
                displayInbox("Disconnected from user " + user.getName());
                found = true;
                break;
            }
        }
        if (!found) {
            displayInbox("Disconnected from unknown user");
        }

        if (currentUiState == UiState.SHOWING_USER_LIST) {
            dispatcher.publish(new RequestUserListEvent());
            //showUserList();
        }
    }

    private void handleUserInputCancelEvent(UserInputCancelEvent userInputCancelEvent) {
        switch (currentUiState) {
            case CONNECTING_TO_USER, SETTING_YOUR_USER_NAME, DISCONNECTING_FROM_USER:
                dispatcher.publish(new UserOutputEvent("canceled"));
                currentUiState = UiState.MAIN_MENU;
                break;
            case ENTER_CHAT:
                dispatcher.publish(new UserOutputEvent("chat closed"));
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                break;
            case SETTING_USER_NAME:
                dispatcher.publish(new UserOutputEvent("canceled"));
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                break;
            default:
                break;
        }
    }

    private void handleReceiveNotAcknowledgeEvent(ReceiveNotAcknowledgeEvent receiveNotAcknowledgeEvent) {
        Message msg = receiveNotAcknowledgeEvent.nackMessage();
        if (msg.getPayload() == null || msg.getPayload().getMsgID() == null) {
            displayInbox("message NACK for unknown msgID");
            return;
        }
        boolean found = false;
        long msgID = msg.getPayload().getMsgID();
        NotAcknowledgePayload nackPayload;
        InetAddress destination = InetAddressHelper.longToInetAddress(msg.getHeader().getSenderIP());
        for (User user : userList) {
            for (Message uMsg : user.getChat().getMessages()) {
                if (uMsg.getPayload().getMsgID() == msgID) {
                    setMsgStateInUserChatForMsgID(MsgState.NACK, msgID);
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            nackPayload = (NotAcknowledgePayload) msg.getPayload();
            String code = switch (nackPayload.getErrorCode()) {
                case 0 -> DESTINATION_IP_NOT_FOUND_ERROR.name();
                case 1 -> TTL_EXPIRED_ERROR.name();
                case 2 -> CRC_INVALID_ERROR.name();
                case 3 -> INVALID_MESSAGE_FORMAT_ERROR.name();
                default -> "unknown error";
            };

            if (currentUiState == UiState.SHOWING_CHAT_OPTIONS) {
                showChatOptions();
                showChatOptions();
            }
            assert destination != null;
            displayInbox("received NACK from: " + destination.getHostAddress() + " ErrorCode: " + nackPayload.getErrorCode());
            displayInbox("received NACK for unknown Message ID: " +  msg.getPayload().getMsgID() + " ErrorCode: " + code);
        }
    }

    private void setMsgStateInUserChatForMsgID(MsgState state, long msgID) {
        for (User user : userList) {
            for (Message savedMessage : user.getChat().getMessages()) {
                if (savedMessage.getPayload().getMsgID() == msgID) {
                    // found in user chat
                    savedMessage.setMsgState(state);
                }
            }
        }
    }

    private void handleReceiveAcknowledgeEvent(ReceiveAcknowledgeEvent receiveAcknowledgeEvent) {
        Message msg = receiveAcknowledgeEvent.ackMessage();
        long msgID = msg.getPayload().getMsgID();
        boolean found = false;

        for (User user : userList) {
            for (Message uMsg : user.getChat().getMessages()) {
                if (uMsg.getPayload().getMsgID() == msgID) {
                    InetAddress destination = InetAddressHelper.longToInetAddress(msg.getHeader().getSenderIP());
                    assert destination != null;
                    setMsgStateInUserChatForMsgID(MsgState.ACK, msgID);
                    found = true;
                    break;
                }
            }
        }
        if (currentUiState == UiState.SHOWING_CHAT_OPTIONS) {
            showChatOfUser();
            showChatOptions();
        }
        displayInbox("received ACK for msgID " + msg.getPayload().getMsgID());
        if (!found) {
            displayInbox("received ACK for unknown Message ID: " +  msg.getPayload().getMsgID());
        }
    }

    private void handleReceiveTextEvent(ReceiveTextEvent msgEvent) {
        Message msg = msgEvent.txtMessage();
        try {
            long senderIP = msg.getHeader().getSenderIP();
            InetAddress inetAddress = InetAddressHelper.longToInetAddress(senderIP);
            boolean found = false;
            TextPayload text = (TextPayload)msg.getPayload();

            for (User user : userList) {
                if (user.getAddress().equals(inetAddress)) {
                    user.incrementMessageID();
                    msg.setMsgState(MsgState.RECEIVED);
                    user.getChat().addMessage(msg);
                    found = true;
                    if (currentUiState == UiState.SHOWING_CHAT_OPTIONS && currentUser.equals(user)) {
                        showChatOfUser();
                        showChatOptions();
                        break;
                    } else {
                        displayInbox("new message by " + user.getName() + ":\n" + text.getText());
                        break;

                    }
                }
            }
            if (!found) {
                displayInbox("new message by unknown user: \n" + text.getText());
            }
        } catch (Exception e) {
            e.printStackTrace();
            DebugPrinter.debug(ERROR, "Error: IP from received Message invalid");
        }
    }

    private void handleResponseUserListEvent(ResponseUserListEvent listEvent) {
        if (currentUiState != UiState.SHOWING_USER_LIST) {
            displayInbox("connected to new user");
        }

        List<User> newUserListTemp = new LinkedList<>();
        List<User> newUsers = listEvent.users();

        for (User newUser : newUsers) {
            boolean found = false;
            for (User oldUser : userList) {
                if (oldUser.getAddress().equals(newUser.getAddress())) {
                    if (!oldUser.getName().startsWith("user")) {
                        // übernehme Name nur, wenn er nicht generisch ist
                        newUser.setName(oldUser.getName());
                    }
                    newUser.setChat(oldUser.getChat());
                    newUserListTemp.add(newUser);
                    found = true;
                    break;
                }
            }
            if (!found) {
                newUserListTemp.add(newUser);
            }
        }
        userList = newUserListTemp;

        currentUiState = UiState.SHOWING_USER_LIST;
        showUserList();
    }

    private void displayOutput(String message) {
        if (inboxConsumer == null) {
            return;
        }
        outputConsumer.accept(message);
    }

    private void displayInbox(String message) {
        if (inboxConsumer == null) {
            return;
        }

//         Nachricht um 75 Zeichen umbrechen
         String wrappedMessage = wrapText(message, 75);

//         Nachricht in die Inbox einfügen
         addMessageToInbox(wrappedMessage);

//         Index zurücksetzen und neue Nachricht anzeigen
         currentMessageIndex = inboxMessages.size() - 1;
        inboxConsumer.accept(message);
    }

    // Nachricht zur Inbox hinzufügen (Ringbuffer)
    private void addMessageToInbox(String message) {
        if (inboxMessages.size() >= MAX_INBOX_MESSAGES) {
            inboxMessages.poll(); // Älteste Nachricht entfernen
        }
        inboxMessages.offer(message); // Neue Nachricht hinzufügen
    }

    // Text umbrechen auf max. Länge
    private String wrapText(String text, int maxLineLength) {
        StringBuilder wrapped = new StringBuilder();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + maxLineLength, text.length());
            wrapped.append(text, start, end).append("\n");
            start = end;
        }
        return wrapped.toString();
    }

    // Keybinding: Pfeiltaste nach oben
    public void scrollUp() {
        DebugPrinter.debug(SYSTEM,"scroll-up triggered");
        if (currentMessageIndex > 0) {
            currentMessageIndex--;
            displayCurrentMessage();
        } else {
            inboxConsumer.accept("");
        }
    }

    // Keybinding: Pfeiltaste nach unten
    public void scrollDown() {
        DebugPrinter.debug(SYSTEM,"scroll-down triggered");
        if (currentMessageIndex < inboxMessages.size() - 1) {
            currentMessageIndex++;
            displayCurrentMessage();
        } else {
            inboxConsumer.accept("");
        }
    }

    // Aktuelle Nachricht anzeigen
    private void displayCurrentMessage() {
        if (currentMessageIndex >= 0 && currentMessageIndex < inboxMessages.size()) {
            String[] messagesArray = inboxMessages.toArray(new String[0]);
            inboxConsumer.accept(messagesArray[currentMessageIndex]);
        }
    }




    private void clearScreen(String message) {
        if (clearConsumer != null) {
            String ownIP = Objects.requireNonNull(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress())).getHostAddress();
            String stateMsg = sysState.name();
            String start = "|------------------------------";

            int totalWidth = 75; // Gesamtlänge der Zeile, inkl. Rand und Zeichen

            String content = String.format("%s %s %s", start, ownIP, stateMsg);
            int paddingLength = totalWidth - content.length() - 2; // -2 für "| " und " |"

            // Padding-String
            String padding = "-".repeat(Math.max(0, paddingLength));

            String headerLine = String.format("%s %s|", content, padding);
            clearConsumer.accept(headerLine);
        }
    }

    public void handleUserInput(String line) {
        switch (currentUiState) {
            case START:
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                break;
            case MAIN_MENU:
                handleMainMenuInput(line);
                break;
            case SHOWING_INBOX:
                handleShowingInbox(line);
                break;
            case CONNECTING_TO_USER:
                handleConnectingToUserInput(line);
                break;
            case SHOWING_USER_LIST:
                handleShowUserListInput(line);
                break;
            case SHOWING_DEBUG_OPTIONS:
                handleShowDebugOptions(line);
                break;
            case SHOWING_USER_OPTIONS:
                handleShowUserOptionsInput(line);
                break;
            case SETTING_YOUR_USER_NAME:
                handleSettingYourNameInput(line);
                break;
            case SHOWING_CHAT_OPTIONS:
                handleShowingChatOptions(line);
                break;
            case SENDING_MESSAGE:
                handleSendingMessage(line);
                break;
            case SETTING_USER_NAME:
                handleSettingNameInput(line);
                break;
            case DISCONNECTING_FROM_USER:
                handleDisconnectFromUserInput(line);
                break;
            case DISCONNECT_FROM_NETWORK:
                handleDisconnectionFromNetworkInput(line);
                break;
            default:
                displayOutput("Error: unknown state");
                break;
        }
    }

    private void handleShowingInbox(String line) {
        switch (line.toLowerCase()) {
            case "a":
                scrollDown();
                break;
            case "z":
                scrollUp();
                break;
            case "x":
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                break;
            default:
                showMainMenu();
                displayOutput("Error: unknown Option");
                break;
        }
    }


    private void handleMainMenuInput(String input) {
        switch (input.toLowerCase()) {
            case "0":
                SysState state = sysState;
                if (state == SysState.OFFLINE) {
                    sysState = SysState.ONLINE;
                    dispatcher.publish(new ConnectToNetworkEvent());
                    showMainMenu();
                    displayOutput("you are now " + sysState.name());
                    DebugPrinter.debug(SYSTEM,"User gone online");
                } else {
                    // disconnect from everyone
                    displayOutput("Are you sure you want to Disconnect from all users? \n enter [y] to proceed or [n] to abort");
                    currentUiState = UiState.DISCONNECT_FROM_NETWORK;
                    //sysState = SysState.OFFLINE;
                }
                break;
            case "1":
                dispatcher.publish(new RequestUserListEvent());
                currentUiState = UiState.SHOWING_USER_LIST;
                break;
            case "2":
                currentUiState = UiState.SHOWING_INBOX;
                showInbox();
                break;
            case "3":
                displayOutput("please enter your new [user name]: ");
                currentUiState = UiState.SETTING_YOUR_USER_NAME;
                break;
            case "4":
                currentUiState = UiState.SHOWING_DEBUG_OPTIONS;
                showDebugOptions();
                break;
            default:
                showMainMenu();
                displayOutput("Error: unknown Option");
                break;
        }
    }

    private void handleShowDebugOptions(String line) {
        switch (line.toLowerCase()) {
            case "0":
                toggleCategory(STANDARD);
                showDebugOptions();
                displayOutput("all debugging toggled");
                DebugPrinter.debug(USER, "all debugging toggled");
                break;
            case "1":
                toggleCategory(MESSAGE);
                showDebugOptions();
                displayOutput("message debugging toggled");
                DebugPrinter.debug(USER, "message debugging toggled");
                break;
            case "2":
                toggleCategory(ROUTING);
                showDebugOptions();
                displayOutput("routing debugging toggled");
                DebugPrinter.debug(USER, "routing debugging toggled");
                break;
            case "3":
                toggleCategory(ACKNOWLEDGE);
                showDebugOptions();
                displayOutput("acknowledge debugging toggled");
                DebugPrinter.debug(USER,"acknowledge debugging toggled");
                break;
            case "4":
                toggleCategory(FORWARDING);
                showDebugOptions();
                displayOutput("forwarding debugging toggled");
                DebugPrinter.debug(USER,"forwarding debugging toggled");
                break;
            case "5":
                toggleCategory(NETWORK);
                showDebugOptions();
                displayOutput("error debugging toggled");
                DebugPrinter.debug(USER, "error debugging toggled");
                break;
            case "6":
                toggleCategory(SELECTOR);
                showDebugOptions();
                displayOutput("selector debugging toggled");
                DebugPrinter.debug(USER, "selector debugging toggled");
                break;
            case "7":
                toggleCategory(USER);
                showDebugOptions();
                displayOutput("selector debugging toggled");
                DebugPrinter.debug(USER, "user debugging toggled");
                break;
            case "8":
                toggleCategory(ERROR);
                showDebugOptions();
                displayOutput("error debugging toggled");
                DebugPrinter.debug(USER, "error debugging toggled");
                break;
            case "x":
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                break;
            default:
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                displayOutput("Error: unknown Option");
                break;
        }

    }




    private void handleConnectingToUserInput(String input) {
        try {
            String[] parts = input.split(" ", 2);

            if (parts.length != 2) {
                currentUiState = UiState.SHOWING_USER_LIST;
                showUserList();
                displayOutput("Error: Input must be in the format [IPv4] [username]\n");
                return;
            }

            String ipString = parts[0];
            String username = parts[1];

            InetAddress ipDestination;
            try {
                ipDestination = InetAddress.getByName(ipString);
            } catch (UnknownHostException e) {
                currentUiState = UiState.SHOWING_USER_LIST;
                showUserList();
                displayOutput("Error: Invalid IPv4 address\n");
                return;
            }

            if  (ipDestination.equals(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress()))) {
                currentUiState = UiState.SHOWING_USER_LIST;
                showUserList();
                displayOutput("Error: can't connect to yourself\n");
                return;
            }

            for (User users : userList) {
                if (ipDestination.equals(users.getAddress()) && users.isNeighbour()) {
                    currentUiState = UiState.SHOWING_USER_LIST;
                    showUserList();
                    displayOutput("Error: already connect to user\n");
                    return;
                }
            }

            if (username.length() > 16) {
                currentUiState = UiState.SHOWING_USER_LIST;
                showUserList();
                displayOutput("Error: Username must not exceed 16 characters\n");
                return;
            }

            //DebugPrinter.debug(TEXT,"RequestSendMessageEvent send from UserService");
            Message routingInformationMessage = Message.build(ipDestination, MessageType.ROUTING_INFORMATION, null);

            int nextIndex = userList.getLast().getIndex() + 1;
            User newUser = new User(username, ipDestination, nextIndex);
            userList.add(newUser);
            currentUiState = UiState.SHOWING_USER_LIST;
            dispatcher.publish(new RequestSendMessageEvent(routingInformationMessage, ipDestination));
            DebugPrinter.debug(NETWORK,"User: Connection to new User");

        } catch (Exception e) {
            currentUiState = UiState.MAIN_MENU;
            showMainMenu();
            displayOutput("An unexpected error occurred: " + e.getMessage() + "\n");
        }
    }

    private void handleShowUserListInput(String input) {

        if (input.equalsIgnoreCase("x")) {
            currentUiState = UiState.MAIN_MENU;
            showMainMenu();
            return;
        }

        if (sysState == SysState.OFFLINE) {
            displayOutput("Error: Invalid Input");
            return;
        }

        if (input.equalsIgnoreCase("n")) {
            displayOutput("please enter [IPv4 address] [user name] to connect \n example: 192.168.141.7 user1");
            currentUiState = UiState.CONNECTING_TO_USER;
            return;
        }

        if (!isNumeric(input)) {
            displayOutput("Error: Input must be a valid number");
            showUserList();
            return;
        }

        int index = Integer.parseInt(input);
        if (index >= userList.size() || index < 0) {
            showUserList();
            displayOutput("Error: Invalid Input");
        } else {
            for (User user : userList) {
                if (user.getIndex()==index) {
                    currentUser = user;
                    currentUiState = UiState.SHOWING_USER_OPTIONS;
                    showUserOptions();
                    break;
                }
            }
        }
    }


    // Überprüfung, ob eine Eingabe numerisch ist
    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void handleSettingYourNameInput(String input) {
        if (input.length() > 16) {
            currentUiState = UiState.MAIN_MENU;
            showMainMenu();
            displayOutput("Error: Username must not exceed 30 characters\n");
            return;
        }
        String oldName = "";

        boolean found = false;
        for (User user : userList) {
            if (InetEqualsLongAddress(user.getAddress(), IpProvider.getIpAddress())) {
                // Wir sind es selbst
                oldName = user.getName();
                user.setName(input);
                currentUser = user;
                found = true;
                break;
            }
        }

        currentUiState = UiState.MAIN_MENU;
        showMainMenu();
        if (!found) {
            displayOutput("User not found");
        } else {
            displayOutput(oldName +  " set to: " + currentUser.getName() + "\n");
        }
    }

    private void handleShowingChatOptions(String input) {

        switch (input.toLowerCase()) {
            case "0":
                showChatOfUser();
                displayOutput("please enter your message");
                currentUiState = UiState.SENDING_MESSAGE;
                break;
            case "1":
                displayOutput("Routing Information not yet implemented");
                currentUiState = UiState.SHOWING_CHAT_OPTIONS;
                break;
            case "2":
                displayOutput("ACK not yet implemented");
                currentUiState = UiState.SHOWING_CHAT_OPTIONS;
                break;
            case "3":
                displayOutput("NACK not yet implemented");
                currentUiState = UiState.SHOWING_CHAT_OPTIONS;
                break;
            case "4":
                displayOutput("refreshed");
                showChatOfUser();
                showChatOptions();
                currentUiState = UiState.SHOWING_CHAT_OPTIONS;
                break;
            case "x":
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                showUserOptions();
                break;
            default:
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                showUserOptions();
                displayOutput("Error: unknown Option");
                break;
        }
    }

    private void handleShowUserOptionsInput(String input) {
        switch (input.toLowerCase()) {
            case "0":
                currentUiState = UiState.SHOWING_CHAT_OPTIONS;
                showChatOfUser();
                showChatOptions();
                break;
            case "1":
                currentUiState = UiState.SETTING_USER_NAME;
                String colorMessage = colorize("Enter new user name for " + currentUser.getName() + ": ", GREEN);
                displayOutput(colorMessage);
                break;
            case "x":
                currentUiState = UiState.SHOWING_USER_LIST;
                dispatcher.publish(new RequestUserListEvent());
                break;
            default:
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                showUserOptions();
                displayOutput("Error: Invalid Input");
        }
    }

    private void handleSendingMessage(String input) {
        if (input.length() > 256) {
            currentUiState = UiState.SHOWING_CHAT_OPTIONS;
            showChatOfUser();
            showChatOptions();
            displayOutput("Error: Message length must not exceed 256 characters\n");
            return;
        }

        Message msg = composeMessage(input);
        msg.setMsgState(MsgState.SEND);
        currentUser.getChat().addMessage(msg);
        dispatcher.publish(new RequestSendMessageEvent(msg, currentUser.getAddress()));

        currentUiState = UiState.SHOWING_CHAT_OPTIONS;
        showChatOfUser();
        showChatOptions();
        displayInbox("Message Send");
        DebugPrinter.debug(MESSAGE, "TextMessage sent to: " + currentUser.getAddress().getHostAddress() + "; message: " + msg.getPayload().toString());
    }

    private void handleDisconnectFromUserInput(String input) {

        switch (input.toLowerCase()) {
            case "y":
                try {
                    InetAddress userAddress = InetAddress.getByName(input);
                    dispatcher.publish(new DisconnectUserEvent(userAddress));
                    // TODO handle DisconnectUserEvent in RoutingService
                } catch (UnknownHostException e) {
                    currentUiState = UiState.SHOWING_USER_OPTIONS;
                    showUserOptions();
                    displayOutput("Error: invalid IPv4 Address");
                }
                currentUiState = UiState.SHOWING_USER_LIST;
                showUserList();
                displayOutput("successfully disconnected from user" + currentUser.getName());
                break;
            case "n":
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                showUserOptions();
                displayOutput("disconnection aborted");
                break;
            default:
                currentUiState = UiState.SHOWING_USER_OPTIONS;
                showUserOptions();
                displayOutput("Error: unknown Option");
                break;
        }

        boolean success = false;
        try {
            InetAddress userAddress = InetAddress.getByName(input);
            dispatcher.publish(new DisconnectUserEvent(userAddress));
            // TODO handle DisconnectUserEvent in RoutingService
            success = true;
        } catch (UnknownHostException e) {
            displayOutput("Error: invalid IPv4 Address");
        }

        currentUiState = UiState.SHOWING_USER_OPTIONS;
        showUserOptions();
        if (success) {
            displayOutput("disconnection from user" + currentUser.getName());
        }
    }

    private void handleSettingNameInput(String input) {
        if (input.length() > 16) {
            currentUiState = UiState.SHOWING_USER_OPTIONS;
            showUserOptions();
            displayOutput("Error: Username must not exceed 16 characters\n");
            return;
        }
        String oldName = "";
        boolean found = false;
        for (User user : userList) {
            if (user.getAddress() ==currentUser.getAddress()) {
                // User gefunden
                oldName = user.getName();
                user.setName(input);
                currentUser = user;
                currentUser.setName(input);
                found = true;
                break;
            }
        }
        currentUiState = UiState.SHOWING_USER_OPTIONS;
        showUserOptions();
        if (!found) {
            displayOutput("User not found");
        } else {
            displayOutput(oldName +  " set to: " + currentUser.getName());
        }
    }

    private void handleDisconnectionFromNetworkInput(String input) {
        switch (input.toLowerCase()) {
            case "y":
                currentUiState = UiState.MAIN_MENU;
                sysState = SysState.OFFLINE;
                dispatcher.publish(new DisconnectFromNetworkEvent());
                showMainMenu();
                displayOutput("👋 goodbye, user");
                DebugPrinter.debug(SYSTEM,"User gone offline");
                break;
            case "n":
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                displayOutput("😎 glad you keep hanging around");
                break;
            default:
                currentUiState = UiState.MAIN_MENU;
                showMainMenu();
                displayOutput("Error: unknown Option");
                break;
        }
    }

    private void showUserOptions() {
        String userOptions = "\n------------------------------- USER OPTIONS ------------------------------" + "\n" +
                currentUser.getAddress().getHostAddress() + " " + currentUser.getName() + "\n" +
                "[0] open chat\n" +
                "[1] set user name\n" +
                "[x] back\n" +
                "enter [?] for user options\n";
        clearScreen("");
        displayOutput(userOptions);
    }

    private void showMainMenu() {

        String switchState;
        if (sysState == SysState.OFFLINE) {
            switchState = SysState.ONLINE.name();
        } else {
            switchState = SysState.OFFLINE.name();
        }
        switchState = switchState.toLowerCase();

        String mainMenu =  String.format("""
                \n------------------------------- MAIN MENU ---------------------------------
                [0] Go %s
                [1] show user list
                [2] show inbox
                [3] set your user name
                [4] show debug options
                enter [?]
                """, switchState);
        clearScreen("");
        displayOutput(mainMenu);
    }

    private void showInbox() {
        String inboxMenu =  String.format("""
                \n------------------------------- INBOX MENU --------------------------------
                [a] next message
                [z] previous message
                [x] back
                enter [?]
                """);
        clearScreen("");
        displayOutput(inboxMenu);
    }

    private void showUserList() {
        StringBuilder userListString = new StringBuilder();

        userListString.append("\n------------------------------- USER LIST ---------------------------------\n\n");

        // Kopfzeile
        userListString.append(String.format("%-3s | %-21s | %-15s | %-15s | %-4s | %-3s %n",
                "   ", "USER NAME", "ADDRESS", "GATEWAY", "HOPS", "N"));

        // Trennzeile
        userListString.append(String.format("%-3s-+-%-21s-+-%-15s-+-%-15s-+-%-4s-+-%-3s%n",
                "---", "---------------------", "---------------", "---------------", "----", "--"));

        for (User user : userList) {
            SysState state = sysState;

            if (state == SysState.OFFLINE) {
                userListString.append("you are offline\n");
                userListString.append("---------------------------------------------------------------------------\n")
                        .append("[x] back\n")
                        .append("enter [?] for USER OPTIONS\n");
                clearScreen("");
                displayOutput(userListString.toString());
                return;
            }

            String userName = user.getName();
            if (user.getAddress().equals(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress()))) {
                // this is our own entry
                userName += " (you)";
            }

            String nFlag = user.isNeighbour() ? "X" : " ";
            int hops = user.getHops();
            String gateway = user.getGateway().getHostAddress();

            userListString.append(String.format("%-3s | %-21s | %-15s | %-15s | %-4d | %-3s %n",
                    "[" + user.getIndex() + "]",
                    userName,
                    user.getAddress().getHostAddress(),
                    gateway,
                    hops,
                    nFlag));
        }

        userListString.append("---------------------------------------------------------------------------\n")
                .append("[n] connect to new user\n")
                .append("[x] back\n")
                .append("enter [?] for USER OPTIONS\n");

        clearScreen("");
        displayOutput(userListString.toString());
    }

    private void showChatOfUser() {
        String chatHistory = "";
        for (User user : userList) {
            if (currentUser.getIndex()==user.getIndex()) {

                chatHistory = user.getChatHistory();
                break;
            }
        }
        clearScreen("");
        displayOutput(chatHistory);
    }

    private void showChatOptions() {
        String chatOptions = """
                [0] send new Text Message
                [1] send Routing Information
                [2] send ACK
                [3] send NACK
                [4] refresh Chat
                [x] back
                enter [?]
                """;
        displayOutput(chatOptions);
    }

    private void showDebugOptions() {
        String stateALL = oppositeStateForCategory(STANDARD);
        String textMessage = oppositeStateForCategory(MESSAGE);
        String routeMessage = oppositeStateForCategory(ROUTING);
        String ackMessage = oppositeStateForCategory(FORWARDING);
        String forwardMessage = oppositeStateForCategory(FORWARDING);
        String networkMessage = oppositeStateForCategory(NETWORK);
        String selectorMessage = oppositeStateForCategory(SELECTOR);
        String userMessage = oppositeStateForCategory(USER);
        String errorMessage = oppositeStateForCategory(ERROR);


        String debugOptions =  String.format("""
                \n------------------------------- DEBUG MENU --------------------------------
                [0] %s ALL debugging
                [1] %s message debugging
                [2] %s routing debugging
                [3] %s acknowledge debugging
                [4] %s forwarding debugging
                [5] %s network debugging
                [6] %s selector debugging
                [7] %s user debugging
                [8] %s error debugging
                [x] back
                enter [?]
                """, stateALL, textMessage, routeMessage, ackMessage, forwardMessage, networkMessage,
                selectorMessage, userMessage, errorMessage);

        clearScreen("");
        displayOutput(debugOptions);
    }



    private Message composeMessage(String text) {
        TextPayload payload = new TextPayload();
        payload.setText(text);
        Long messageID = currentUser.getNextMessageID();
        payload.setMessageId(messageID);
        return Message.build(currentUser.getAddress(), MessageType.TEXT, payload);
    }

    public boolean isInMenu() {
        UiState state = currentUiState;
        return (state == UiState.MAIN_MENU ||
                state == UiState.SHOWING_USER_LIST ||
                state == UiState.SHOWING_CHAT_OPTIONS ||
                state == UiState.SHOWING_DEBUG_OPTIONS ||
                state == UiState.SHOWING_USER_OPTIONS ||
                state == UiState.DISCONNECT_FROM_NETWORK ||
                state == UiState.SHOWING_INBOX
                );
    }
}