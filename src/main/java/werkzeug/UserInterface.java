package werkzeug;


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

                System.out.println("netchat interface (based on nmp v01)");

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    if ("exit".equalsIgnoreCase(line)) {
                        System.out.println("netchat is being terminated.");
                        break;
                    } else {
                        dispatcher.publish(new UserInputEvent(line));
                        //System.out.println("published UserInputEvent");
                    }
                }
            } catch (IOException e) {
                System.err.println("error starting the interface: " + e.getMessage());
            }
        }).start();
    }

    private void displayOutput(String message) {
        System.out.println(message);
    }


}