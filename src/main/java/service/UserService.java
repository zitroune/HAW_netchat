package service;

import fachwert.*;
import material.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import repository.UserRepository;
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
    private List<Integer> sendMessagesID;

    private State currentState = State.START;

    @Autowired
    public UserService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        //this.userRepository = userRepository;
        this.userList = new LinkedList<>();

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
        dispatcher.publish(new UserOutputEvent(userListString.toString()));
    }


    private void handleUserInputEvent(UserInputEvent inEvent) {
        String input = inEvent.input();
        switch (currentState) {
            case START:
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
            case ENTER_CHAT:
                handleEnterChatInput(input);
                break;
            case SHOWING_CHAT_OPTIONS:
                handleShowingChatOptions(input);
            case SETTING_USER_NAME:
                handleSettingNameInput(input);
                break;
            case DISCONNECTING_FROM_USER:
                handleDisconnectFromUserInput(input);
                break;
            case EXITING:
                handleExitInput(input);
                break;
            default:
                dispatcher.publish(new UserOutputEvent("Error: unknown state"));
                break;
        }
    }

    // HANDLE INPUT

    private void handleShowingChatOptions(String input) {
        switch (input.toLowerCase()) {
            case "0":
                currentState = State.ENTER_CHAT;
                break;
            case "1":
                currentState = State.ENTER_CHAT;
                // TODO Refresh?
                break;
            case "x":
                currentState = State.SHOWING_USER_LIST;
                dispatcher.publish(new RequestUserListEvent());
                break;
            default:
                currentState = State.SHOWING_USER_OPTIONS;
                dispatcher.publish(new UserOutputEvent("Error: Invalid Input"));
        }
    }

    private void handleShowUserOptionsInput(String input) {
        switch (input.toLowerCase()) {
            case "0":
                currentState = State.ENTER_CHAT;
                showChatOfUser();
                break;
            case "1":
                currentState = State.SETTING_USER_NAME;
                dispatcher.publish(new UserOutputEvent("Enter your new user name: "));
                break;
            case "2":
                currentState = State.DISCONNECTING_FROM_USER;
                dispatcher.publish(new UserOutputEvent("not yet implemented"));
                break;
            case "x":
                currentState = State.SHOWING_USER_LIST;
                dispatcher.publish(new RequestUserListEvent());
                break;
            default:
                currentState = State.SHOWING_USER_OPTIONS;
                dispatcher.publish(new UserOutputEvent("Error: Invalid Input"));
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
            dispatcher.publish(new UserOutputEvent("Error: Invalid Input"));
            return;
        }
        for (User user : userList) {
            if (user.getIndex()==index) {
                currentUser = user;
                showUserOptions();
                break;
            }
        }
        currentState = State.SHOWING_USER_OPTIONS;
    }

    private void handleExitInput(String input) {
        dispatcher.publish(new UserOutputEvent("not yet implemented"));
    }

    private void handleDisconnectFromUserInput(String input) {
        boolean success = false;
        try {
            InetAddress userAddress = InetAddress.getByName(input);
            dispatcher.publish(new DisconnectUserEvent(userAddress));
            // TODO handle DisconnectUserEvent in RoutingService
            success = true;
        } catch (UnknownHostException e) {
            dispatcher.publish(new UserOutputEvent("Error: invalid IPv4 Address"));
        }
        if (success) {
            dispatcher.publish(new UserOutputEvent("disconnection from user" + currentUser));
        }
        showUserOptions();
        currentState = State.SHOWING_USER_OPTIONS;
    }


    private void handleMainMenuInput(String input) {
        switch (input) {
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
            case "X":
                dispatcher.publish(new UserOutputEvent("Beenden..."));
                currentState = State.EXITING;
                break;
            default:
                dispatcher.publish(new UserOutputEvent("Error: unknown Option"));
                break;
        }
    }

    private void handleEnterChatInput(String input) {
        dispatcher.publish(new UserOutputEvent("Message Send\n"));
        Message msg = composeMessage(input);
        currentUser.getChat().addMessage(msg);
        dispatcher.publish(new RequestSendMessageEvent(msg, currentUser.getAddress()));
        currentState = State.SHOWING_USER_OPTIONS;
        showUserOptions();
    }


    private void handleConnectingToUserInput(String input) {
        try {
            InetAddress ipDestination = InetAddress.getByName(input);
            dispatcher.publish(new ConnectToNewUserEvent(ipDestination));
        } catch(java. net. UnknownHostException e) {
            dispatcher.publish(new UserOutputEvent("Error: invalid IPv4 Address\n0"));
            currentState = State.MAIN_MENU;
            showMainMenu();
        }
    }

    private void handleSettingYourNameInput(String input) {
        boolean found = false;
        for (User user : userList) {
            if (InetEqualsLongAddress(user.getAddress(), IpProvider.getIpAddress())) {
                // Wir sind es selbst
                user.setName(input);
                dispatcher.publish(new UserOutputEvent(user.getName() +  " set to: " + user.getName() + "\n"));
                found = true;
                break;
            }
        }
        if (!found) {
            dispatcher.publish(new UserOutputEvent("User not found"));
        }

        currentState = State.MAIN_MENU;
        showMainMenu();
    }

    private void handleSettingNameInput(String input) {

        boolean found = false;
        for (User user : userList) {
            if (user.getAddress() ==currentUser.getAddress()) {
                // User gefunden
                user.setName(input);
                currentUser.setName(input);
                dispatcher.publish(new UserOutputEvent(user.getName() +  " set to: " + user.getName()));
                found = true;
                break;
            }
        }
        if (!found) {
            dispatcher.publish(new UserOutputEvent("User not found"));
        }
        showUserOptions();
        currentState = State.SHOWING_USER_OPTIONS;
    }

    private void showUserOptions() {
        StringBuilder userOptions = new StringBuilder();

        userOptions.append("\n--------------------- USER OPTIONS ------------------------").append("\n").
                append(currentUser.getAddress().getHostAddress()).append(" ").append(currentUser.getName()).append("\n");
        userOptions.
                append("[0] open chat\n").
                append("[1] set user name\n").
                append("[2] disconnect\n").
                append("[x] back\n").
                append("enter [?] for user options\n");
        dispatcher.publish(new UserOutputEvent(userOptions.toString()));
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
        currentState = State.MAIN_MENU;
        dispatcher.publish(new UserOutputEvent(mainMenu));
    }

    private void showChatOfUser() {
        String chatHistory = "";
        for (User user : userList) {
            if (currentUser.getIndex()==user.getIndex()) {

                chatHistory = user.getChatHistory();
                break;
            }
        }
        dispatcher.publish(new UserOutputEvent(chatHistory));
    }

    private Message composeMessage(String text) {
        TextPayload payload = new TextPayload();
        payload.setText(text);
        return Message.build(currentUser.getAddress(), MessageType.TEXT, payload);
    }
}