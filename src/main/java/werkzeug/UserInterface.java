package werkzeug;


import fachwert.events.UserInputCancelEvent;
import fachwert.events.UserInputEvent;
import fachwert.events.UserOutputClearEvent;
import fachwert.events.UserOutputEvent;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;

public class UserInterface implements IUserInterface {
    private final Dispatcher dispatcher;
    Terminal terminal;

    public UserInterface(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

    // Der UserInputHandler interessiert sich für UserOutputEvents
        dispatcher.getEvents()
                .ofType(UserOutputEvent.class)
                .subscribe(this::handleOutputEventEvent);

        dispatcher.getEvents()
                .ofType(UserOutputClearEvent.class)
                .subscribe(this::handleOutputClearEventEvent);
    }

    private void handleOutputClearEventEvent(UserOutputClearEvent userOutputClearEvent) {
        clearScreen();
    }

    private void handleOutputEventEvent(UserOutputEvent oe) {
        displayOutput(oe.output());
    }

    @Override
    public void start() {
        new Thread(() -> {
            try {
                terminal = TerminalBuilder.terminal();
                LineReader reader = LineReaderBuilder.builder()
                        .terminal(terminal)
                        .parser(new DefaultParser())
                        .build();

                Widget handleEsc = () -> {
                    System.out.println("cancelled");
                    dispatcher.publish(new UserInputCancelEvent());
                    return true;
                };

                reader.getWidgets().put("handle-esc", handleEsc);

                //terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                System.out.println("Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handle-esc"), "\u001b");
                clearScreen();
                dispatcher.publish(new UserInputEvent("Start"));

//                Thread.sleep(250);
//                System.out.println("👋 welcome, user\n");
//                System.out.println("                                  connect to RN people ✉️\n");
//
//
//

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    if (line.trim().isEmpty()) {
                        // Ignoriere leere Eingaben
                        continue;
                    }
                    Thread.sleep(50);
                    dispatcher.publish(new UserInputEvent(line));
                }
            } catch (IOException e) {
                System.err.println("error starting the interface: " + e.getMessage());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    private void displayOutput(String message) {
        System.out.println(message);
    }

    private void clearScreen() {
        terminal.writer().print("\u001b[H\u001b[2J");
        terminal.flush();
        showHeader();
    }

    private void showHeader() {
        System.out.println();
        System.out.println("-----------------------------------------------------------");
        System.out.println("-------------------- NETCHAT INTERFACE --------------------");
        System.out.println("----------- based on network chat protocol v05 ------------");
        System.out.println("-----------------------------------------------------------");
        System.out.println();
    }
}