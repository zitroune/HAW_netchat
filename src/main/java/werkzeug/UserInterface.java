package werkzeug;


import material.IUser;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;

public class UserInterface implements IUserInterface {
    private final IUserInputHandler handler;

    public UserInterface(IUserInputHandler handler) {
        this.handler = handler;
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
                handler.handleInput(line);
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Starten der Benutzeroberfläche: " + e.getMessage());
        }
    }

    @Override
    public void displayMessage(String message) {
        System.out.println("Neue Nachricht: " + message);
    }

    @Override
    public void displayUsers() {
        System.out.println("Aktive Benutzer:");
        for (IUser user : handler.getUsers()) {
            System.out.println("- " + user.getUsername());
        }
    }

    @Override
    public void update(String data) {
        System.out.println("Benachrichtigung erhalten: " + data);
    }
}