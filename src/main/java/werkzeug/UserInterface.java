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

                Widget handleEsc = () -> {
                    reader.printAbove("cancelled");
                    return true;
                };

//                DebugPrinter.debug(SYSTEM, "Wait for Keyinput");
//                // Debugging der Keymap für Pfeiltasten
//                String keyPressed = reader.readLine();
//                DebugPrinter.debug(SYSTEM, "Key pressed: " + keyPressed);
//
//                if ("\u001b[A".equals(keyPressed)) { // Escape-Sequenz für Pfeil hoch
//                    userService.scrollUp();
//                } else if ("\u001b[B".equals(keyPressed)) { // Escape-Sequenz für Pfeil runter
//                    userService.scrollDown();
//                }

                //terminal.puts(InfoCmp.Capability.clear_screen);
                terminal.flush();
                DebugPrinter.debug(SYSTEM,"Terminal type: " + terminal.getType());

                reader.getKeyMaps().get(LineReader.MAIN).bind(new Reference("handleEsc"), "\u001b");
                terminal.puts(InfoCmp.Capability.clear_screen);

                userService.handleUserInput("Start");

//                AnsiConsole.systemInstall();
//                System.out.println("\u001B[31mThis text is red!\u001B[0m"); // ANSI-Codes für Farbe
//                AnsiConsole.systemUninstall();

//                while (true) {
//                    terminal.flush();
//                    int key = terminal.reader().read(); // Liest einzelne Tastenanschläge
//                    DebugPrinter.debug(SYSTEM, "Key pressed (raw): " + key);
//
//                    // Escape-Sequenzen verarbeiten
//                    if (key == 27) { // ESC (\u001b)
//                        int next1 = terminal.reader().read();
//                        int next2 = terminal.reader().read();
//
//                        DebugPrinter.debug(SYSTEM, "Escape sequence: " + key + ", " + next1 + ", " + next2);
//
//                        if (next1 == 91 && next2 == 65) { // \u001b[A (Pfeil hoch)
//                            DebugPrinter.debug(SYSTEM, "Arrow Up recognized");
//                            userService.scrollUp();
//                            continue;
//                        } else if (next1 == 91 && next2 == 66) { // \u001b[B (Pfeil runter)
//                            DebugPrinter.debug(SYSTEM, "Arrow Down recognized");
//                            userService.scrollDown();
//                            continue;
//                        }
//                    }
//
//                    // Menüeingaben prüfen
//                    if (userService.isInMenu()) {
//                        DebugPrinter.debug(SYSTEM, "Processing menu input...");
//                        char input = (char) key;
//
//                        if (Character.isDigit(input) || input == 'x' || input == 'X' || input == 'N' ||
//                                input == 'n' || input == 'y' || input == 'Y') {
//                            userService.handleUserInput(String.valueOf(input));
//                        } else {
//                            DebugPrinter.debug(SYSTEM, "Invalid menu input: " + input);
//                        }
//                        continue;
//                    }
//
//                    // Reguläre Eingabe prüfen
//                    DebugPrinter.debug(SYSTEM, "Processing line input...");
//                    String line = reader.readLine("\u001B[32m>> \u001B[0m"); // ANSI: Grüner Text für >>
//                    if (line != null && !line.trim().isEmpty()) {
//                        userService.handleUserInput(line);
//                    }
//
//                    Thread.sleep(50);
//                }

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

        if (terminal.getType().equals("dumb")) {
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
                DebugPrinter.debug(ERROR, "Cursor position reporting is not supported");
                return;
            }

            // Cursor auf Zeile 6, Spalte 0 setzen
            eraseLineAndPlaceCursor();
            terminal.writer().println(message);

            // Zur ursprünglichen Position zurückkehren
            terminal.puts(InfoCmp.Capability.cursor_address, originalPosition.getY(), originalPosition.getX());
            terminal.flush();

        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Error handling cursor position: " + e.getMessage());
        }
    }

    private void eraseLineAndPlaceCursor() {
        terminal.puts(InfoCmp.Capability.cursor_address, 6, 0);
        reader.printAbove("                                                                           ");
        terminal.puts(InfoCmp.Capability.cursor_address, 6, 0);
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
        reader.printAbove(lastInboxMessage+"\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        reader.printAbove("\n");
        //reader.printAbove("---------------------------------------------------------------------------\n");
    }
}