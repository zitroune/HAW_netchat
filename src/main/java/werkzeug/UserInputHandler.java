package werkzeug;

import entity.Route;
import fachwert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UserInputHandler implements IUserInputHandler {
    private final Dispatcher dispatcher;

    private Map<String, InetAddress> userList;

    private String currentChat;

    public UserInputHandler(Dispatcher dispatcher) throws UnknownHostException  {
        this.dispatcher = dispatcher;

        // Der UserInputHandler interessiert sich z.B. für SystemEvents
        dispatcher.getEvents()
                .ofType(RoutingUpdateEvent.class)
                .subscribe(this::handleRoutingEvent);

        dispatcher.getEvents()
                .ofType(UserInputEvent.class)
                .subscribe(this::handleUserInputEvent);

        dispatcher.getEvents()
                .ofType(UserOutputEvent.class)
                .subscribe(this::handleUserOutputEvent);



    }


    private void handleUserOutputEvent(UserOutputEvent outEvent) {
        // ...
    }

    private void handleUserInputEvent(UserInputEvent inEvent) {


        // Wir wollen einen chat verlassen
        if (inEvent.output().startsWith("/exit")) {
            if (Objects.equals(currentChat, "")) {
                dispatcher.publish(new UserOutputEvent("no chat open"));

            } else {
                dispatcher.publish(new UserOutputEvent("exit chat with: " + currentChat));
                currentChat = "";
            }
        }

        // Wir wollen die user liste anzeigen lassen
        if (inEvent.output().startsWith("/list")) {
            dispatcher.publish(new RequestRoutingUpdateEvent());
        }

        // Wir wollen in einen neuen Chat gehen
        if (inEvent.output().startsWith("/chat")) {
            String[] parts = inEvent.output().split(" ");
            if (parts.length < 2) {
                System.out.println("unknown prompt. example: /chat <username>");
                return;
            }
            String username = parts[1];
            if (userList.containsKey(username)) {
                currentChat = username;
                // TODO neuen Chat starten
                dispatcher.publish(new UserOutputEvent("enter message: "));
                //System.out.println("Nachricht eingeben: ");
            } else {
                dispatcher.publish(new UserOutputEvent("user not found: " + username));
            }
        }

        // Wir sind im Chat und wollen eine Nachricht senden
        if (!Objects.equals(currentChat, "")) {
            if (userList.containsKey(currentChat)) {
                try {
                    InetAddress userAddress = InetAddress.getByAddress(userList.get(currentChat).getAddress());
                    dispatcher.publish(new RequestSendEvent(userAddress, inEvent.output()));
                } catch (UnknownHostException e) {
                    dispatcher.publish(new UserOutputEvent("Error finding the correct Address " + currentChat));
                }
            } else {
                dispatcher.publish(new UserOutputEvent("Benutzer ist offline: " + currentChat));
                currentChat = "";
            }

        }
    }

    private void handleRoutingEvent(RoutingUpdateEvent routeEvent) {
        // ...
    }

}