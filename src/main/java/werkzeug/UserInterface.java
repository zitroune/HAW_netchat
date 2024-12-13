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

                Widget handleEsc = () -> {
                    System.out.println("cancelled");
                    dispatcher.publish(new UserInputCancelEvent());
                    return true;
                };

                reader.getWidgets().put("handle-esc", handleEsc);


                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handle-esc"), "\u001b");
                System.out.println();
                System.out.println("-----------------------------------------------------------");
                System.out.println("-------------------- NETCHAT INTERFACE --------------------");
                System.out.println("----------- based on network chat protocol v05 ------------");
                System.out.println("-----------------------------------------------------------");
                System.out.println();
                Thread.sleep(250);
                System.out.println("👋 welcome, user\n");
                System.out.println("                                  connect to RN people ✉️\n");

                Thread.sleep(250);
                dispatcher.publish(new UserInputEvent("Start"));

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