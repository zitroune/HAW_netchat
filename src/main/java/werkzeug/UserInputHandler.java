package werkzeug;

import fachwert.RoutingUpdateEvent;
import fachwert.UserInputEvent;
import fachwert.UserOutputEvent;

public class UserInputHandler implements IUserInputHandler {
    private final Dispatcher dispatcher;

    public UserInputHandler(Dispatcher dispatcher) {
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
                .subscribe(this::handleUserOutputEvent);    }


    private void handleUserOutputEvent(UserOutputEvent outEvent) {
        // ...
    }

    private void handleUserInputEvent(UserInputEvent inEvent) {


        //dispatcher.publish(new SystemEvent("Verarbeitung abgeschlossen: " + inEvent.getInput());
    }

    private void handleRoutingEvent(RoutingUpdateEvent routeEvent) {
        // ...
    }

    // TODO hier stattdessen notify an die jeweils Interessierten der Nachricht
    @Override
    public void handleInput(String data) {
        // Verarbeitung der Benutzereingaben
        if (data.startsWith("list")) {
            //notifyObservers("list");
        } else if (data.startsWith("chat")) {
            String[] parts = data.split(" ");
            if (parts.length < 2) {
                System.out.println("Ungültiger Befehl. Beispiel: chat <username>");
                return;
            }
//            String username = parts[1];
//            IUser user = users.stream()
//                    .filter(u -> u.getUsername().equalsIgnoreCase(username))
//                    .findFirst()
//                    .orElse(null);
//            if (user == null) {
//                System.out.println("Benutzer nicht gefunden: " + username);
//            } else {
//                System.out.println("Nachricht eingeben:");
//            }
        }
    }
}