package service;

import fachwert.*;
import material.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import repository.UserRepository;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

import static werkzeug.InetAddressHelper.InetEqualsLongAddress;

@Service
public class UserService implements IUserService {
    private final Dispatcher dispatcher;
    private User currentUser;

    private List<User> userList;
    private List<Message> sendMessages;

    private State currentState = State.START;

    private long msgID;

    @Autowired
    public UserService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        //this.userRepository = userRepository;
        this.userList = new LinkedList<>();
        this.msgID = 0;
        this.sendMessages = new ArrayList<>();

        // Der UserInputHandler interessiert sich z.B. für SystemEvents
        dispatcher.getEvents()
                .ofType(ResponseUserListEvent.class)
                .subscribe(this::handleResponseUserListEvent);

        dispatcher.getEvents()
                .ofType(UserInputEvent.class)
                .subscribe(this::handleUserInputEvent);

        dispatcher.getEvents()
                .ofType(UserInputCancelEvent.class)
                .subscribe(this::handleUserInputCancelEvent);

        dispatcher.getEvents()
                .ofType(ReceiveAcknowledgeEvent.class)
                .subscribe(this::handleReceiveAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(ReceiveNotAcknowledgeEvent.class)
                .subscribe(this::handleReceiveNotAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(ReceiveTextEvent.class)
                .subscribe(this::handleReceiveTextEvent);
    }

    private void handleUserInputCancelEvent(UserInputCancelEvent userInputCancelEvent) {
        switch (currentState) {

            case CONNECTING_TO_USER, SETTING_YOUR_USER_NAME, DISCONNECTING_FROM_USER:
                dispatcher.publish(new UserOutputEvent("canceled"));
                currentState = State.MAIN_MENU;
                break;
            case ENTER_CHAT:
                dispatcher.publish(new UserOutputEvent("chat closed"));
                currentState = State.SHOWING_USER_OPTIONS;
                break;
            case SETTING_USER_NAME:
                dispatcher.publish(new UserOutputEvent("canceled"));
                currentState = State.SHOWING_USER_OPTIONS;
                break;
            default:
                break;
        }
    }

    private void handleReceiveNotAcknowledgeEvent(ReceiveNotAcknowledgeEvent receiveNotAcknowledgeEvent) {
        Message msg = receiveNotAcknowledgeEvent.nackMessage();
        dispatcher.publish(new UserOutputEvent("message NACK for msgID " + msg.getMessageId()));
    }

    private void handleReceiveAcknowledgeEvent(ReceiveAcknowledgeEvent receiveAcknowledgeEvent) {
        Message msg = receiveAcknowledgeEvent.ackMessage();
        dispatcher.publish(new UserOutputEvent("message ACK for msgID " + msg.getMessageId()));
    }

    private void handleReceiveTextEvent(ReceiveTextEvent msgEvent) {
        Message msg = msgEvent.txtMessage();
        try {
            long senderIP = msg.getHeader().getSenderIP();
            InetAddress inetAddress = InetAddressHelper.longToInetAddress(senderIP);

            for (User user : userList) {
                if (user.getAddress()==inetAddress) {
                    user.getChat().addMessage(msg);

                    dispatcher.publish(new UserOutputEvent("new message by " + user.getName() + ": "));
                    TextPayload text = (TextPayload)msg.getPayload();

                    dispatcher.publish(new UserOutputEvent(text.getText()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleResponseUserListEvent(ResponseUserListEvent listEvent) {

        List<User> newUserListTemp = new LinkedList<>();
        List<InetAddress> usersAddresses = listEvent.users();

        int index = 0;

        for (InetAddress userAddress : usersAddresses) {
            boolean found = false;
            for (User user : userList) {
                if (user.getAddress().equals(userAddress)) {
                    user.setIndex(index);
                    newUserListTemp.add(user);
                    found = true;
                    break;
                }
            }

            if (!found) {
                String username = "user" + index;
                User newUser = new User(userAddress, username, index);
                newUserListTemp.add(newUser);
            }
            index++;
        }
        userList = newUserListTemp;
        DebugPrinter.debug("User List from US: " + userList.toString());

        currentState = State.SHOWING_USER_LIST;
        showUserList();
    }




    private void handleUserInputEvent(UserInputEvent inEvent) {
        String input = inEvent.input();
        switch (currentState) {
            case START:
                currentState = State.MAIN_MENU;
                showMainMenu();
                break;
            case MAIN_MENU:
                handleMainMenuInput(input);
                break;
            case CONNECTING_TO_USER:
                handleConnectingToUserInput(input);
                break;
            case SHOWING_USER_LIST:
                handleShowUserListInput(input);
                break;
            case SHOWING_USER_OPTIONS:
                handleShowUserOptionsInput(input);
                break;
            case SETTING_YOUR_USER_NAME:
                handleSettingYourNameInput(input);
                break;
            case SHOWING_CHAT_OPTIONS:
                handleShowingChatOptions(input);
                break;
            case SENDING_MESSAGE:
                handleSendingMessage(input);
                break;
            case SETTING_USER_NAME:
                handleSettingNameInput(input);
                break;
            case DISCONNECTING_FROM_USER:
                handleDisconnectFromUserInput(input);
                break;
            case DISCONNECT_FROM_NETWORK:
                handleDisconnectionFromNetworkInput(input);
                break;
            default:
                dispatcher.publish(new UserOutputEvent("Error: unknown state"));
                break;
        }
    }

    private void handleMainMenuInput(String input) {
        switch (input.toLowerCase()) {
            case "0":
                dispatcher.publish(new UserOutputEvent("please enter [IPv4 address] [user name] to connect"));
                dispatcher.publish(new UserOutputEvent("example: 192.168.141.7 user1"));
                currentState = State.CONNECTING_TO_USER;
                break;
            case "1":
                dispatcher.publish(new RequestUserListEvent());
                currentState = State.SHOWING_USER_LIST;
                break;
            case "2":
                dispatcher.publish(new UserOutputEvent("please enter your new [user name]: "));
                currentState = State.SETTING_YOUR_USER_NAME;
                break;
            case "x":
                dispatcher.publish(new UserOutputEvent("Are you sure you want to Disconnect from all users?"));
                dispatcher.publish(new UserOutputEvent("enter [y] to proceed or [n] to abort"));
                currentState = State.DISCONNECT_FROM_NETWORK;
                break;
            default:
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("Error: unknown Option"));
                break;
        }
    }

    private void handleConnectingToUserInput(String input) {
        try {
            String[] parts = input.split(" ", 2);

            if (parts.length != 2) {
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("Error: Input must be in the format [IPv4] [username]\n"));
                return;
            }

            String ipString = parts[0];
            String username = parts[1];

            InetAddress ipDestination;
            try {
                ipDestination = InetAddress.getByName(ipString);
            } catch (UnknownHostException e) {
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("Error: Invalid IPv4 address\n"));
                return;
            }

            if (username.length() > 30) {
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("Error: Username must not exceed 30 characters\n"));
                return;
            }
            DebugPrinter.debug("RequestSendMessageEvent send from UserService");
            Message routingInformationMessage = Message.build(ipDestination, MessageType.ROUTING_INFORMATION, null);
            dispatcher.publish(new RequestSendMessageEvent(routingInformationMessage, ipDestination));


        } catch (Exception e) {
            currentState = State.MAIN_MENU;
            showMainMenu();
            dispatcher.publish(new UserOutputEvent("An unexpected error occurred: " + e.getMessage() + "\n"));

            showMainMenu();
        }
    }


    private void handleShowUserListInput(String input) {
        if (input.equalsIgnoreCase("x")) {
            currentState = State.MAIN_MENU;
            showMainMenu();
            return;
        }

        int index = Integer.parseInt(input);
        if (index >= userList.size() || index < 0) {
            currentState = State.SHOWING_USER_OPTIONS;
            showUserOptions();
            dispatcher.publish(new UserOutputEvent("Error: Invalid Input"));
        } else {
            for (User user : userList) {
                if (user.getIndex()==index) {
                    currentUser = user;
                    currentState = State.SHOWING_USER_OPTIONS;
                    showUserOptions();
                    break;
                }
            }
        }
    }

    private void handleSettingYourNameInput(String input) {
        if (input.length() > 30) {
            currentState = State.MAIN_MENU;
            showMainMenu();
            dispatcher.publish(new UserOutputEvent("Error: Username must not exceed 30 characters\n"));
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

        currentState = State.MAIN_MENU;
        showMainMenu();
        if (!found) {
            dispatcher.publish(new UserOutputEvent("User not found"));
        } else {
            dispatcher.publish(new UserOutputEvent(oldName +  " set to: " + currentUser.getName() + "\n"));
        }
    }


    private void handleShowingChatOptions(String input) {

        switch (input.toLowerCase()) {
            case "0":
                showChatOfUser();
                dispatcher.publish(new UserOutputEvent("please enter your message"));
                currentState = State.SENDING_MESSAGE;
                break;
            case "1":
                dispatcher.publish(new UserOutputEvent("Routing Information not yet implemented"));
                currentState = State.SHOWING_CHAT_OPTIONS;
                break;
            case "2":
                dispatcher.publish(new UserOutputEvent("ACK not yet implemented"));
                currentState = State.SHOWING_CHAT_OPTIONS;
                break;
            case "3":
                dispatcher.publish(new UserOutputEvent("NACK not yet implemented"));
                currentState = State.SHOWING_CHAT_OPTIONS;
                break;
            case "4":
                dispatcher.publish(new UserOutputEvent("refreshed"));
                showChatOfUser();
                showChatOptions();
                currentState = State.SHOWING_CHAT_OPTIONS;
                break;
            case "x":
                currentState = State.SHOWING_USER_OPTIONS;
                showUserOptions();
                break;
            default:
                currentState = State.SHOWING_USER_OPTIONS;
                showUserOptions();
                dispatcher.publish(new UserOutputEvent("Error: unknown Option"));
                break;
        }
    }

    private void handleShowUserOptionsInput(String input) {
        switch (input.toLowerCase()) {
            case "0":
                currentState = State.SHOWING_CHAT_OPTIONS;
                showChatOfUser();
                showChatOptions();
                break;
            case "1":
                currentState = State.SETTING_USER_NAME;
                dispatcher.publish(new UserOutputEvent("Enter new user name for " + currentUser.getName() + ": "));
                break;
            case "2":
                currentState = State.DISCONNECTING_FROM_USER;
                dispatcher.publish(new UserOutputEvent("Are you sure you want to Disconnect from user " + currentUser.getName() + "?"));
                dispatcher.publish(new UserOutputEvent("enter [y] to proceed or [n] to abort"));
                break;
            case "x":
                currentState = State.SHOWING_USER_LIST;
                dispatcher.publish(new RequestUserListEvent());
                break;
            default:
                currentState = State.SHOWING_USER_OPTIONS;
                showUserOptions();
                dispatcher.publish(new UserOutputEvent("Error: Invalid Input"));
        }
    }

    private void handleSendingMessage(String input) {
        if (input.length() > 256) {
            currentState = State.SHOWING_CHAT_OPTIONS;
            showChatOfUser();
            showChatOptions();
            dispatcher.publish(new UserOutputEvent("Error: Message length must not exceed 256 characters\n"));
            return;
        }

        Message msg = composeMessage(input);
        currentUser.getChat().addMessage(msg);
        //dispatcher.publish(new RequestSendMessageEvent(msg, currentUser.getAddress()));
        dispatcher.publish(new RequestSendeTextMessageEvent(msg, currentUser.getAddress()));

        sendMessages.add(msg);
        currentState = State.SHOWING_CHAT_OPTIONS;
        showChatOfUser();
        showChatOptions();
        dispatcher.publish(new UserOutputEvent("Message Send\n"));
    }

    private void handleDisconnectFromUserInput(String input) {

        switch (input.toLowerCase()) {
            case "y":
                try {
                    InetAddress userAddress = InetAddress.getByName(input);
                    dispatcher.publish(new DisconnectUserEvent(userAddress));
                    // TODO handle DisconnectUserEvent in RoutingService
                } catch (UnknownHostException e) {
                    currentState = State.SHOWING_USER_OPTIONS;
                    showUserOptions();
                    dispatcher.publish(new UserOutputEvent("Error: invalid IPv4 Address"));
                }
                currentState = State.SHOWING_USER_LIST;
                showUserList();
                dispatcher.publish(new UserOutputEvent("successfully disconnected from user" + currentUser.getName()));
                break;
            case "n":
                currentState = State.SHOWING_USER_OPTIONS;
                showUserOptions();
                dispatcher.publish(new UserOutputEvent("disconnection aborted"));
                break;
            default:
                currentState = State.SHOWING_USER_OPTIONS;
                showUserOptions();
                dispatcher.publish(new UserOutputEvent("Error: unknown Option"));
                break;
        }







        boolean success = false;
        try {
            InetAddress userAddress = InetAddress.getByName(input);
            dispatcher.publish(new DisconnectUserEvent(userAddress));
            // TODO handle DisconnectUserEvent in RoutingService
            success = true;
        } catch (UnknownHostException e) {
            dispatcher.publish(new UserOutputEvent("Error: invalid IPv4 Address"));
        }

        currentState = State.SHOWING_USER_OPTIONS;
        showUserOptions();
        if (success) {
            dispatcher.publish(new UserOutputEvent("disconnection from user" + currentUser.getName()));
        }
    }




    private void handleSettingNameInput(String input) {
        if (input.length() > 30) {
            currentState = State.SHOWING_USER_OPTIONS;
            showUserOptions();
            dispatcher.publish(new UserOutputEvent("Error: Username must not exceed 30 characters\n"));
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
        currentState = State.SHOWING_USER_OPTIONS;
        showUserOptions();
        if (!found) {
            dispatcher.publish(new UserOutputEvent("User not found"));
        } else {
            dispatcher.publish(new UserOutputEvent(oldName +  " set to: " + currentUser.getName()));
        }
    }

    private void handleDisconnectionFromNetworkInput(String input) {

        switch (input.toLowerCase()) {
            case "y":
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("👋 goodbye, user"));
                dispatcher.publish(new DisconnectFromNetworkEvent());

                break;
            case "n":
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("😎 glad you keep hanging around"));

                break;
            default:
                currentState = State.MAIN_MENU;
                showMainMenu();
                dispatcher.publish(new UserOutputEvent("Error: unknown Option"));
                break;
        }
    }

    private void showUserOptions() {
        String userOptions = "\n--------------------- USER OPTIONS ------------------------" + "\n" +
                currentUser.getAddress().getHostAddress() + " " + currentUser.getName() + "\n" +
                "[0] open chat\n" +
                "[1] set user name\n" +
                "[2] disconnect\n" +
                "[x] back\n" +
                "enter [?] for user options\n";
        dispatcher.publish(new UserOutputClearEvent()); // Clear Screen
        dispatcher.publish(new UserOutputEvent(userOptions));
    }

    private void showMainMenu() {
        String mainMenu = """
                \n--------------------- MAIN MENU ---------------------------
                [0] connect to user
                [1] show user list
                [2] set your user name
                [x] exit
                enter [?]
                """;
        //currentState = State.MAIN_MENU;
        dispatcher.publish(new UserOutputClearEvent()); // Clear Screen
        dispatcher.publish(new UserOutputEvent(mainMenu));
    }

    private void showUserList() {
        StringBuilder userListString = new StringBuilder();

        userListString.append("\n--------------------- USER LIST ---------------------------\n");

        // Kopfzeile
        userListString.append(String.format("%-3s | %-20s | %-32s%n", "   ", "IPv4", "USER NAME"));

        // Trennzeile
        userListString.append(String.format("%-3s-+-%-20s-+-%-32s%n", "---", "--------------------", "------------------------------"));

        for (User user : userList) {
            // ID mit eckigen Klammern, z.B. "[0]", wird in einem 5 Zeichen breiten Feld
            // linksbündig ausgegeben. "[0]" hat 3 Zeichen, wird also mit Leerzeichen aufgefüllt.
            userListString.append(String.format("%-3s | %-20s | %-32s%n",
                    "[" + user.getIndex() + "]",
                    user.getAddress().getHostAddress(),
                    user.getName()));
        }

        userListString.append("-----------------------------------------------------------\n")
                .append("[X] back\n")
                .append("enter [?] for USER OPTIONS\n");

        // Ausgabe
        dispatcher.publish(new UserOutputClearEvent()); // Clear Screen
        dispatcher.publish(new UserOutputEvent(userListString.toString()));
    }

    private void showChatOfUser() {
        String chatHistory = "";
        for (User user : userList) {
            if (currentUser.getIndex()==user.getIndex()) {

                chatHistory = user.getChatHistory();
                break;
            }
        }
        dispatcher.publish(new UserOutputClearEvent()); // Clear Screen
        dispatcher.publish(new UserOutputEvent(chatHistory));
        //showChatOptions();
    }

    private void showChatOptions() {
        String chatOptions = """
                \n--------------------- CHAT OPTIONS ------------------------
                [0] send new Text Message
                [1] send Routing Information
                [2] send ACK
                [3] send NACK
                [4] refresh Chat
                [x] back
                enter [?]
                """;
        // dispatcher.publish(new UserOutputClearEvent()); // Clear Screen
        dispatcher.publish(new UserOutputEvent(chatOptions));
    }

    private Message composeMessage(String text) {
        TextPayload payload = new TextPayload();
        payload.setText(text);
        payload.setMessageId(msgID);
        msgID++;
        return Message.build(currentUser.getAddress(), MessageType.TEXT, payload);
    }
}