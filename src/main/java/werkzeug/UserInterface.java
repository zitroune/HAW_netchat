package werkzeug;


import fachwert.UserInputCancelEvent;
import fachwert.UserInputEvent;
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
        displayOutput(oe.output());
    }

    @Override
    public void start() {
        new Thread(() -> {
            try {
                Terminal terminal = TerminalBuilder.terminal();
                LineReader reader = LineReaderBuilder.builder()
                        .terminal(terminal)
                        .parser(new DefaultParser())
                        .build();

                // Widget für ESC definieren
                Widget handleEsc = () -> {
                    System.out.println("cancelled");
                    dispatcher.publish(new UserInputCancelEvent());
                    return true;
                };

                System.out.println();
                System.out.println("-------- NETCHAT INTERFACE --------");
                System.out.println("based on network chat protocol v05");
                System.out.println();
                Thread.sleep(250);
                System.out.println("👋 welcome, user");
                Thread.sleep(250);

                System.out.println();
                System.out.println("--- MAIN MENU");
                System.out.println("[0] connect to user");
                System.out.println("[1] show user list");
                System.out.println("[2] set your user name");
                System.out.println("[X] exit");
                System.out.println("enter [?]");

                System.out.println("--- USER LIST");
                System.out.println("[0] 192.168.151.6 user1 ✉️ 1 new message");
                System.out.println("[1] 192.168.151.7 user2");
                System.out.println("[2] 192.168.151.7 user3");
                System.out.println("[X] back");
                System.out.println("enter [?] for user options");

                System.out.println("--- USER OPTIONS");
                System.out.println("USER 192.168.151.6 user1");
                System.out.println("[0] open chat");
                System.out.println("[1] set user name");
                System.out.println("[2] disconnect");
                System.out.println("[X] back");

                System.out.println("--- USER CHAT");
                System.out.println("USER 192.168.151.6 user1");
                System.out.println("[ESC] back");
                System.out.println("  you: hello!");
                System.out.println("user1:              how are you?");
                System.out.println("enter new message");
                System.out.println(">>");




                Thread.sleep(250);
                System.out.println();
                System.out.println("please choose from your options [?]:");

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    dispatcher.publish(new UserInputEvent(line));
                }
            } catch (IOException e) {
                System.err.println("error starting the interface: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void displayOutput(String message) {
        System.out.println(message);
    }


}