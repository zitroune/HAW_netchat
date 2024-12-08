package service;

import entity.Route;
import fachwert.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;

import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class UserInterfaceService implements IUserInterfaceService {
    private final Dispatcher dispatcher;
    private Map<InetAddress, String> userList;
    private String currentChat;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    @Autowired
    public UserInterfaceService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        currentChat = "";

        scheduler.scheduleAtFixedRate(this::scheduleRequestUserListUpdateEvent, 0, 1, TimeUnit.SECONDS);


        // Der UserInputHandler interessiert sich z.B. für SystemEvents
        dispatcher.getEvents()
                .ofType(UserListUpdateEvent.class)
                .subscribe(this::handleRoutingEvent);

        dispatcher.getEvents()
                .ofType(UserInputEvent.class)
                .subscribe(this::handleUserInputEvent);

        dispatcher.getEvents()
                .ofType(MessageEvent.class)
                .subscribe(this::handleMessageEvent);
    }

    private void handleMessageEvent(MessageEvent msgEvent) {
        Message msg = msgEvent.message();
        switch (msg.getHeader().getMsgType()) {
            case TEXT:
                try {
                    long senderIP = msg.getHeader().getSenderIP();
                    InetAddress inetAddress = InetAddressHelper.longToInetAddress(senderIP);
                    System.out.println("InetAddress: " + inetAddress.getHostAddress());
                    if (userList.containsKey(inetAddress)) {
                        String username = userList.get(inetAddress);
                        dispatcher.publish(new UserOutputEvent("new message by " + username));

                        TextPayload text = (TextPayload)msg.getPayload();

                        dispatcher.publish(new UserOutputEvent(text.getText()));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case ROUTING_INFORMATION:
                // ignore, should not be received here
                break;
            case ACKNOWLEDGE:

                break;
            case NOT_ACKNOWLEDGE:
                break;
            default:
                dispatcher.publish(new UserOutputEvent("error: unknown message type received"));
        };

    }


    // frage jede Sekunde nach der aktuellen UserList
    private void scheduleRequestUserListUpdateEvent() {
        try {
            dispatcher.publish(new RequestUserListUpdateEvent());
        } catch (Exception ex) {
            ex.printStackTrace(); // Fehlerprotokollierung
        }
    }

    private void handleAcknowledgePayload(AcknowledgePayload ackEvent) {
        dispatcher.publish(new UserOutputEvent("message sent"));
    }

    private void handleNotAcknowledgePayload(NotAcknowledgePayload nackEvent) {
        dispatcher.publish(new UserOutputEvent("error: unable to deliver message"));
    }

    private void handleUserInputEvent(UserInputEvent inEvent) {

        // Wir wollen einen chat verlassen
        if (inEvent.output().startsWith("/exit")) {
            if (Objects.equals(currentChat, "")) {
                dispatcher.publish(new UserOutputEvent("currently no chat open"));

            } else {
                dispatcher.publish(new UserOutputEvent("exit chat with: " + currentChat));
                currentChat = "";
            }
        }

        // Wir wollen die user liste anzeigen lassen
        if (inEvent.output().startsWith("/list")) {
            String printList = "available users: " + "\n";

            for (InetAddress address : userList.keySet()) {
                printList = address.toString() + " " + userList.get(address) + "\n";
            }
            dispatcher.publish(new UserOutputEvent(printList));
        }

        // Wir wollen in einen neuen Chat gehen
        if (inEvent.output().startsWith("/chat")) {
            String[] parts = inEvent.output().split(" ");
            if (parts.length < 2) {
                dispatcher.publish(new UserOutputEvent("unknown prompt; example: /chat <username>"));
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
        }

        if (inEvent.output().startsWith("/name")) {
            String[] parts = inEvent.output().split(" ");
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
        }

        // TODO Connection Request with new IP
        if (inEvent.output().startsWith("/connect")) {
            dispatcher.publish(new UserOutputEvent("not yet implemented"));
        }

        // Wir sind im Chat und wollen eine Nachricht senden
        if (!Objects.equals(currentChat, "")) {
            if (userList.containsValue(currentChat)) {
                InetAddress userAddress;
                for (Map.Entry<InetAddress, String> entry : userList.entrySet()) {
                    if (entry.getValue().equals(currentChat)) {
                        userAddress = entry.getKey();
                        dispatcher.publish(new RequestSendTextEvent(userAddress, inEvent.output()));
                        break;
                    }
                }
            } else {
                dispatcher.publish(new UserOutputEvent("user is offline: " + currentChat));
                currentChat = "";
            }
        }
    }

    private void handleRoutingEvent(UserListUpdateEvent routeEvent) {
        Map<InetAddress, List<Route>> newTable = routeEvent.routingTable();
        Map<InetAddress, String> newUserList = new HashMap<>();

        for (InetAddress newAddress : newTable.keySet()) {
            newUserList.put(newAddress, userList.getOrDefault(newAddress, ""));
        }
        userList = newUserList;
    }
}