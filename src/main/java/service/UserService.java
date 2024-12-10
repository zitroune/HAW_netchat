package service;

import fachwert.*;
import material.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repository.UserRepository;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;

import java.net.InetAddress;
import java.util.*;

@Service
public class UserService implements IUserService {
    private final Dispatcher dispatcher;
    private Map<InetAddress, String> userList;
    private String currentChat;
    private List<User> users;

    private final UserRepository userRepository;

    private State currentState = State.MAIN_MENU;

    @Autowired
    public UserService(Dispatcher dispatcher, UserRepository userRepository) {
        this.dispatcher = dispatcher;
        this.userRepository = userRepository;
        currentChat = "";
        this.userList = new HashMap<>();
        this.users = new ArrayList<>();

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
            if (userList.containsKey(inetAddress)) {
                String username = userList.get(inetAddress);
                dispatcher.publish(new UserOutputEvent("new message by " + username));

                TextPayload text = (TextPayload)msg.getPayload();

                dispatcher.publish(new UserOutputEvent(text.getText()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleUserInputEvent(UserInputEvent inEvent) {
        String input = inEvent.input();
        switch (currentState) {
            case MAIN_MENU:
                handleMainMenuInput(input);
                break;
            case CONNECTING_TO_USER:
                handleSettingNameInput(input);
                break;
            case SHOWING_USER_LIST:
                handleShowUserListInput(input);
                break;
            case SETTING_YOUR_USER_NAME:
                handleSettingYourUserNameInput(input);
                break;
            case ENTER_CHAT:
                handleEnterChatInput(input);
                break;
            case SETTING_USER_NAME:
                handleSettingYourNameInput(input);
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

        // TODO DELETE IF REFACTORED

        // Wir wollen einen chat verlassen
        if (inEvent.input().equals("exit")) {
            if (Objects.equals(currentChat, "")) {
                dispatcher.publish(new UserOutputEvent("currently no chat open"));

            } else {
                dispatcher.publish(new UserOutputEvent("exit chat with: " + currentChat));
                currentChat = "";
            }
        } else if (inEvent.input().equals("list")) {
            dispatcher.publish(new RequestUserListEvent());
        } else if (inEvent.input().startsWith("chat")) {
            String[] parts = inEvent.input().split(" ");
            if (parts.length < 2) {
                dispatcher.publish(new UserOutputEvent("unknown prompt; example: chat <username>"));
                return;
            }
            String username = parts[1];

            if (userList.containsValue(username)) {
                currentChat = username;
                // TODO neuen Chat starten
                dispatcher.publish(new UserOutputEvent("enter message: "));
            } else {
                dispatcher.publish(new UserOutputEvent("user not found: " + username));
            }
        } else if (inEvent.input().startsWith("name")) {
            String[] parts = inEvent.input().split(" ");
            if (parts.length < 3) {
                dispatcher.publish(new UserOutputEvent("unknown prompt; example: " +
                        "/name <destination IPv4 address> <name>"));
                return;
            }
            String name = parts[2];
            try {
                InetAddress address = InetAddress.getByName(parts[1]);
                if (userList.containsKey(address)) {
                    boolean nameAvailable = true;
                    for (InetAddress ad : userList.keySet()) {
                        String otherName = userList.get(ad);
                        if (name.equals(otherName)) {
                            dispatcher.publish(new UserOutputEvent("error: name (" + name + ") is already set for " +
                                    "destination " + ad.getHostAddress()));
                            nameAvailable = false;
                            break;
                        }
                    }
                    if (nameAvailable) {
                        userList.put(address, name);
                        dispatcher.publish(new UserOutputEvent("new name (" + name + ") set for destination " +
                                address.toString()));
                    }
                } else {
                    dispatcher.publish(new UserOutputEvent("error: no matching destination found for address " +
                            address.toString()));
                }
            } catch (java.net.UnknownHostException e) {
                dispatcher.publish(new UserOutputEvent("error: not a valid IPv4 address: " + parts[1]));
            }
        } else if (inEvent.input().startsWith("connect")) {
            dispatcher.publish(new UserOutputEvent("not yet implemented"));
        }

        // Wir sind im Chat und wollen eine Nachricht senden
//        if (!Objects.equals(currentChat, "")) {
//            if (userList.containsValue(currentChat)) {
//                InetAddress userAddress;
//                for (Map.Entry<InetAddress, String> entry : userList.entrySet()) {
//                    if (entry.getValue().equals(currentChat)) {
//                        userAddress = entry.getKey();
//                        dispatcher.publish(new SendTextEvent(userAddress, inEvent.output()));
//                        break;
//                    }
//                }
//            } else {
//                dispatcher.publish(new UserOutputEvent("user is offline: " + currentChat));
//                currentChat = "";
//            }
//        }
    }

    private void handleShowUserListInput(String input) {

        int index = Integer.parseInt(input);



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

    private void handleExitInput(String input) {
    }

    private void handleDisconnectFromUserInput(String input) {
    }

    private void handleSettingYourNameInput(String input) {
    }

    private void handleSettingYourUserNameInput(String input) {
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
        int index = Integer.parseInt(input);
        String chatHistory = "";
        for (User user : users) {
            if (index==user.getIndex()) {
                chatHistory = user.getChatHistory();
                break;
            }
        }
        dispatcher.publish(new UserOutputEvent(chatHistory));
    }

    private void handleConnectingToUserInput(String input) {
    }

    private void handleSettingNameInput(String input) {
        dispatcher.publish(new UserOutputEvent("your user name is : " + input));
        // Zurück zum Hauptmenü
        currentState = State.MAIN_MENU;

    }


    private void handleResponseUserListEvent(ResponseUserListEvent listEvent) {

        // TODO auf REPOSITORY umschreiben

        List<InetAddress> users = listEvent.users();
        //System.out.println("Received UserList " + users.toString());
        Map<InetAddress, String> newUserList = new HashMap<>();

        for (InetAddress address : users) {
            newUserList.put(address, userList.getOrDefault(address, ""));
        }

        userList = newUserList;
        StringBuilder userListString = new StringBuilder();
        userListString.append("--- USER LIST\n");
        int option = 0;
        // TODO APPEND NEW MESSAGE
        for (InetAddress user : userList.keySet()) {
            userListString.append("[").append(option).append("]").
                    append(user.getHostAddress()).
                    append(" ").
                    append(userList.get(user)).append("\n");
            option++;
        }
        userListString.append("[X] back").append("\n").append("enter [?]");
        dispatcher.publish(new UserOutputEvent(userListString.toString()));
    }
}