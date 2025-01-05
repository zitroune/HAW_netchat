package werkzeug;

import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Cursor;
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

    String lastInboxMessage = "";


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

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("scroll-up"), "\u001b");  // Ctrl + [
                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("scroll-down"), "\u001d"); // Ctrl + ]

                DebugPrinter.debug(SYSTEM, "KeyMap: " + reader.getKeyMaps().get(LineReader.MAIN));

                reader.getWidgets().put("scroll-up", () -> {
                    DebugPrinter.debug(SYSTEM,"scroll-up recognized");
                    userService.scrollUp();
                    return true;
                });

                reader.getWidgets().put("scroll-down", () -> {
                    DebugPrinter.debug(SYSTEM,"scroll-down recognized");
                    userService.scrollDown();
                    return true;
                });
//
//                Widget handleEsc = () -> {
//                    reader.printAbove("cancelled");
//                    return true;
//                };

                //terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                DebugPrinter.debug(SYSTEM,"Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handleEsc"), "\u001b");
                terminal.puts(InfoCmp.Capability.clear_screen);

                userService.handleUserInput("Start");

                while (true) {
                    //terminal.flush();
                    if (userService.isInMenu()) {
                        var key = terminal.reader().read(); // Liest einzelne Tastenanschläge
                        char input = (char) key;

                        if (Character.isDigit(input) || input == 'a' || input == 'A' || input == 'x' || input == 'X' || input == 'N'||
                                input == 'n' || input == 'y'  || input == 'Y' || input == 'Z' || input == 'z') {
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
            }
            catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    private void displayOutput(String message) {
        reader.printAbove(message);
    }

    private void displayInbox(String message) {
        lastInboxMessage = message;

        if (terminal.getType().equals("dumb") || terminal.getType().equals("xterm-256color")) {
            reader.printAbove(message);
            return;
        }

        try {
            // Variable zur Speicherung der ursprünglichen Cursorposition
            Cursor originalPosition = terminal.getCursorPosition(discarded -> {
                // Optional: Verarbeite verworfene Zeichen
                DebugPrinter.debug(ERROR, "Discarded: " + discarded);
            });

            if (originalPosition == null) {
                DebugPrinter.debug(ERROR, "Cursor position reporting not supported.");
                reader.printAbove(message);
                terminal.flush();
                return;
            }

            // Cursor auf Zeile 6, Spalte 0 setzen
            eraseLineAndPlaceCursor();
            DebugPrinter.debug(SYSTEM, "Setting Cursor to inbox");
            //terminal.puts(InfoCmp.Capability.cursor_address, 6, 0);
            reader.printAbove(message);

            // Zur ursprünglichen Position zurückkehren
            DebugPrinter.debug(SYSTEM, "Setting Cursor to original");
            terminal.puts(InfoCmp.Capability.cursor_address, originalPosition.getY(), originalPosition.getX());
            terminal.flush();

        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error handling cursor position: " + e.getMessage());
        }
    }

    private void eraseLineAndPlaceCursor() {
        terminal.puts(InfoCmp.Capability.cursor_address, 6, 0);
        terminal.writer().print("\033[2K"); // ANSI-Sequenz: Zeile löschen
        terminal.puts(InfoCmp.Capability.cursor_address, 7, 0);
        terminal.writer().print("\033[2K"); // ANSI-Sequenz: Zeile löschen
        terminal.puts(InfoCmp.Capability.cursor_address, 8, 0);
        terminal.writer().print("\033[2K"); // ANSI-Sequenz: Zeile löschen
        terminal.puts(InfoCmp.Capability.cursor_address, 9, 0);
        terminal.writer().print("\033[2K"); // ANSI-Sequenz: Zeile löschen
        terminal.puts(InfoCmp.Capability.cursor_address, 6, 0);
        terminal.flush();
    }

    private void clearScreen(String message) {

        if (terminal.getType().equals("dumb") || terminal.getType().equals("xterm-256color")) {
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

        if (terminal.getType().equals("dumb") || terminal.getType().equals("xterm-256color")) {
            return;
        }

        reader.printAbove("\n");
        reader.printAbove("------------------------------- MESSAGE HISTORY --------------------------\n");
        reader.printAbove(lastInboxMessage + "\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        //reader.printAbove("---------------------------------------------------------------------------\n");
    }
}