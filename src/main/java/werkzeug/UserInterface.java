package werkzeug;


import fachwert.UserOutputEvent;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;

public class UserInterface implements IUserInterface {
    private final Dispatcher dispatcher;

    public UserInterface(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

    // Der UserInputHandler interessiert sich für UserOutputEvents
        dispatcher.getEvents()
                .ofType(UserOutputEvent.class)
                .subscribe(this::handleOutputEventEvent);
    }

    private void handleOutputEventEvent(UserOutputEvent oe) {
        System.out.println("UserInputHandler hat RoutingEvent erhalten: " + oe.getPayload());
        // Reaktion z.B. ein UserOutputEvent publizieren:
        displayMessage(oe.getPayload());
    }

    @Override
    public void start() {
        try {
            Terminal terminal = TerminalBuilder.terminal();
            LineReader reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .parser(new DefaultParser())
                    .build();

            System.out.println("Willkommen im Chat-System!");

            String line;
            while ((line = reader.readLine(">> ")) != null) {
                if ("exit".equalsIgnoreCase(line)) {
                    System.out.println("Chat-System wird beendet.");
                    break;
                }
                //handler.handleInput(line);
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Starten der Benutzeroberfläche: " + e.getMessage());
        }
    }

    private void displayMessage(String message) {
        System.out.println("Neue Nachricht: " + message);
    }

    private void displayUsers() {
        System.out.println("Aktive Benutzer:");
//        for (IUser user : handler.getUsers()) {
//            System.out.println("- " + user.getUsername());
//        }
    }

}