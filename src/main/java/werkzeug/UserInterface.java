package werkzeug;


import fachwert.UserInputCancelEvent;
import fachwert.UserInputEvent;
import fachwert.UserOutputClearEvent;
import fachwert.UserOutputEvent;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class UserInterface implements IUserInterface {
    private final Dispatcher dispatcher;
    Terminal terminal;

    public UserInterface(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

    // Der UserInputHandler interessiert sich für UserOutputEvents
        dispatcher.getEvents()
                .ofType(UserOutputEvent.class)
                .subscribe(this::handleOutputEventEvent);

//        dispatcher.getEvents()
//                .ofType(UserOutputClearEvent.class)
//                .subscribe(this::handleOutputClearEventEvent);
    }

    private void handleOutputClearEventEvent(UserOutputClearEvent userOutputClearEvent) {
        //clearScreen();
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

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    if (line.trim().isEmpty()) {
                        // Ignoriere leere Eingaben
                        continue;
                    }
                    Thread.sleep(20); // 20 Millisekunden schlafen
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
        //clearScreen();
        System.out.println(message);
        System.out.println();
    }

    private void clearScreen() {
        terminal.writer().print("\033[1;1H\033[J"); // Cursor nach oben + Rest löschen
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