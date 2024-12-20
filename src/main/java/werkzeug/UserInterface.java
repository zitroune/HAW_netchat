package werkzeug;


import fachwert.events.UserInputCancelEvent;
import fachwert.events.UserInputEvent;
import fachwert.events.UserOutputClearEvent;
import fachwert.events.UserOutputEvent;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import service.UserService;

import java.io.IOException;

public class UserInterface implements IUserInterface {
    Terminal terminal;
    LineReader reader;


    private final UserService userService;

    public UserInterface(UserService userService) {
        this.userService = userService;
        this.userService.setOutputConsumer(this::displayOutput);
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
                reader = LineReaderBuilder.builder()
                        .terminal(terminal)
                        .parser(new DefaultParser())
                        .build();

//                Widget handleEsc = () -> {
//                    System.out.println("cancelled");
//                    dispatcher.publish(new UserInputCancelEvent());
//                    return true;
//                };

//                reader.getWidgets().put("handle-esc", handleEsc);

                //terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                System.out.println("Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handle-esc"), "\u001b");
                clearScreen();
                //dispatcher.publish(new UserInputEvent("Start"));
                userService.handleUserInput("Start");

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    if (line.trim().isEmpty()) {
                        // Ignoriere leere Eingaben
                        continue;
                    }
                    userService.handleUserInput(line); // Direkter Aufruf
                }
            } catch (IOException e) {
                System.err.println("error starting the interface: " + e.getMessage());
            }
        }).start();
    }

    private void displayOutput(String message) {
        reader.printAbove(message); // Verwende printAbove
        //System.out.println(message);
    }

    private void clearScreen() {
        terminal.writer().print("\u001b[H\u001b[2J");
        terminal.flush();
        showHeader();
    }

    private void showHeader() {
        reader.printAbove("-----------------------------------------------------------");
        reader.printAbove("-------------------- NETCHAT INTERFACE --------------------");
        reader.printAbove("----------- based on network chat protocol v05 ------------");
        reader.printAbove("-----------------------------------------------------------");
        reader.printAbove("");
    }
}