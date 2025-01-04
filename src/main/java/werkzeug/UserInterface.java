package werkzeug;

import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import service.UserService;
//import org.fusesource.jansi.AnsiConsole;
import java.io.IOException;

import static werkzeug.DebugPrinter.DebugCategory.ERROR;
import static werkzeug.DebugPrinter.DebugCategory.SYSTEM;

public class UserInterface implements IUserInterface {
    Terminal terminal;
    LineReader reader;


    private final UserService userService;

    public UserInterface(UserService userService) {
        this.userService = userService;
        this.userService.setOutputConsumer(this::displayOutput);
        this.userService.setClearConsumer(this::clearScreen);
        this.userService.setInboxConsumer(this::displayInbox);
    }

    @Override
    public void start() {
        new Thread(() -> {
            try {
                // System-Terminal erzwingen
                terminal = TerminalBuilder.builder()
                        .jna(true) // Aktiviert JNA für die Terminalunterstützung
                        .jansi(true) // Aktiviert Jansi-Unterstützung
                        .system(true) // Echtes System-Terminal erzwingen
                        .build();

                terminal.enterRawMode(); // Aktiviert den Raw-Modus
                // LineReader konfigurieren
                reader = LineReaderBuilder.builder()
                        .terminal(terminal)
                        .parser(new DefaultParser())
                        .build();

                Widget handleEsc = () -> {
                    reader.printAbove("cancelled");
                    return true;
                };

                //terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                DebugPrinter.debug(SYSTEM,"Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handleEsc"), "\u001b");
                terminal.puts(InfoCmp.Capability.clear_screen);

                userService.handleUserInput("Start");

//                AnsiConsole.systemInstall();
//                System.out.println("\u001B[31mThis text is red!\u001B[0m"); // ANSI-Codes für Farbe
//                AnsiConsole.systemUninstall();

                while (true) {
                    terminal.flush();
                    if (userService.isInMenu()) {
                        //reader.printAbove("\u001B[31m in Menu\u001B[0m");
                        //System.out.print("[ ]\033[1D\033[1D"); // ANSI: Setzt den Cursor zurück zwischen [ ]
                        var key = terminal.reader().read(); // Liest einzelne Tastenanschläge
                        char input = (char) key;

                        if (Character.isDigit(input) || input == 'x' || input == 'X' || input == 'N'||
                                input == 'n' || input == 'y'  || input == 'Y') {
                            userService.handleUserInput(String.valueOf(input));
                        } else {
                            continue;
                        }
                    } else {
                        String line = reader.readLine("\u001B[32m>> \u001B[0m"); // ANSI: Grüner Text für >>
                        if (line != null && !line.trim().isEmpty()) {
                            userService.handleUserInput(line);
                        }
                    }
                    Thread.sleep(50);
                }
            } catch (IOException e) {
                DebugPrinter.debug(ERROR,"error starting the interface: " + e.getMessage());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    private void displayOutput(String message) {
        reader.printAbove(message);
    }

    private void displayInbox(String message) {
        if (terminal.getType().equals("dumb")) {
            reader.printAbove(message);
            return;
        }

        // Cursor auf Zeile 7, Spalte 0 setzen
        terminal.puts(InfoCmp.Capability.cursor_address, 7, 0);
        reader.printAbove(message);
        terminal.flush();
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

        if (terminal.getType().equals("dumb")) {
            return;
        }

        reader.printAbove("\n");
        reader.printAbove("------------------------------- MESSAGE INBOX -----------------------------\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        //reader.printAbove("---------------------------------------------------------------------------\n");
    }
}