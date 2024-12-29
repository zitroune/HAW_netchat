package werkzeug;


import fachwert.events.UserInputCancelEvent;
import fachwert.events.UserInputEvent;
import fachwert.events.UserOutputClearEvent;
import fachwert.events.UserOutputEvent;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import service.UserService;

import java.io.IOException;

public class UserInterface implements IUserInterface {
    Terminal terminal;
    LineReader reader;


    private final UserService userService;

    public UserInterface(UserService userService) {
        this.userService = userService;
        this.userService.setOutputConsumer(this::displayOutput);
        this.userService.setClearConsumer(this::clearScreen);
    }

    @Override
    public void start() {
        new Thread(() -> {
            try {
                // System-Terminal erzwingen
                terminal = TerminalBuilder.builder()
                        .system(true) // Echtes System-Terminal erzwingen
                        .build();

                // LineReader konfigurieren
                reader = LineReaderBuilder.builder()
                        .terminal(terminal)
                        .parser(new DefaultParser())
                        .build();

                Widget handleEsc = () -> {
                    reader.printAbove("cancelled");
                    return true;
                };

                reader.getWidgets().put("handle-esc", handleEsc);

                terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                System.out.println("Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handle-esc"), "\u001b");
                //clearScreen("");
                terminal.puts(InfoCmp.Capability.clear_screen);

                userService.handleUserInput("Start");

                String line;
                while ((line = reader.readLine(">> ")) != null) {
                    terminal.flush();
                    if (line.trim().isEmpty()) {
                        // Ignoriere leere Eingaben
                        continue;
                    }
                    userService.handleUserInput(line);

                }
            } catch (IOException e) {
                System.err.println("error starting the interface: " + e.getMessage());
            }
        }).start();
    }

    private void displayOutput(String message) {
        reader.printAbove(message);
    }

    private void clearScreen(String message) {

        if (terminal.getType().equals("dumb")) {
            // Genug Leerzeilen ausgeben, um das Terminal zu "leeren"
            for (int i = 0; i < 100; i++) {
                System.out.println();
            }
            //System.out.print("\033[H");
            terminal.writer().print("\033[H\033[2J\033[3J");

        } else {
            //terminal.puts(InfoCmp.Capability.clear_screen);
            //terminal.puts(InfoCmp.Capability.cursor_home);
            terminal.writer().print("\033[H\033[2J\033[3J");
            //
        }
        terminal.flush();
        showHeader(message);
    }

    private void showHeader(String message) {
        reader.printAbove("---------------------------------------------------------------------------\n");
        reader.printAbove("|------------------------------ NETCHAT INTERFACE-------------------------|");
        reader.printAbove(message);
        reader.printAbove("---------------------------------------------------------------------------\n");
        //reader.printAbove("");
    }
}