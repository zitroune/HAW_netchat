package werkzeug;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ChatApplication {
    private final Map<String, StringBuilder> chatTabs; // Offene Chats für jeden Benutzer
    private String currentChat; // Aktiver Benutzer
    private final UserInputHandler inputHandler; // Observer-Handler

    public ChatApplication(UserInputHandler inputHandler) {
        this.chatTabs = new HashMap<>();
        this.currentChat = null;
        this.inputHandler = inputHandler;

        // Beispiel-Benutzer zur Demonstration
        chatTabs.put("User1", new StringBuilder());
        chatTabs.put("User2", new StringBuilder());
    }

    public void start() throws IOException {
        Terminal terminal = TerminalBuilder.builder()
                .jna(false)
                .system(true)
                .encoding("UTF-8")
                .build();

        LineReader reader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();

        System.out.println("Willkommen im Chat-Tool!");

        while (true) {
            if (currentChat == null) {
                showUserList();
                System.out.println("Wählen Sie einen Benutzer, 'tabs' für offene Chats oder 'exit', um zu beenden:");
                String input = reader.readLine("> ");

                if ("exit".equalsIgnoreCase(input)) {
                    System.out.println("Programm wird beendet.");
                    break;
                } else if ("tabs".equalsIgnoreCase(input)) {
                    showOpenChats();
                } else if (chatTabs.containsKey(input)) {
                    currentChat = input;
                } else {
                    System.out.println("Ungültige Auswahl. Bitte erneut versuchen.");
                }
            } else {
                showChat();
                System.out.println("(Nachricht eingeben, 'back', um zur Benutzerliste zurückzukehren, oder 'tabs' für offene Chats):");
                String input = reader.readLine("> ");

                if ("back".equalsIgnoreCase(input)) {
                    currentChat = null;
                } else if ("tabs".equalsIgnoreCase(input)) {
                    showOpenChats();
                } else {
                    sendMessage(input);
                }
            }
        }
    }

    private void showUserList() {
        System.out.println("\n[Benutzerliste]");
        for (String user : chatTabs.keySet()) {
            System.out.println("- " + user);
        }
    }

    private void showOpenChats() {
        System.out.println("\n[Offene Chats]");
        for (String user : chatTabs.keySet()) {
            if (chatTabs.get(user).length() > 0) { // Zeige nur Benutzer mit aktiven Chats an
                System.out.println("- " + user);
            }
        }
    }

    private void showChat() {
        System.out.println("\n[Chat mit " + currentChat + "]");
        System.out.println(chatTabs.get(currentChat).toString());
    }

    private void sendMessage(String message) {
        chatTabs.get(currentChat).append("Du: ").append(message).append("\n");

        // Nachricht an UserInputHandler weiterleiten (Observer benachrichtigen)
        inputHandler.notifyObservers("Nachricht an " + currentChat + ": " + message);

        // Simulierte Antwort vom Benutzer (nur zur Demonstration)
        chatTabs.get(currentChat).append(currentChat).append(": Antwort auf: ").append(message).append("\n");
    }
}
