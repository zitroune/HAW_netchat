package werkzeug;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;

public class ChatApplication {
    private final UserInputHandler inputHandler;

    public ChatApplication(UserInputHandler inputHandler) {
        this.inputHandler = inputHandler;
    }

    public void start() throws IOException {
        // Terminal und Screen mit Lanterna erstellen
        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory();
        Terminal terminal = terminalFactory.createTerminal(); // Terminal erstellen
        Screen screen = terminalFactory.createScreen(); // Screen erstellen
        screen.startScreen(); // Screen starten

        // GUI erstellen
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(), new EmptySpace());

        // Hauptfenster
        BasicWindow mainWindow = new BasicWindow("Chat Application");
        Panel mainPanel = new Panel(new LinearLayout(Direction.VERTICAL));

        // Benutzerliste (navigierbar)
        ComboBox<String> userList = new ComboBox<>();
        userList.addItem("User1");
        userList.addItem("User2");
        userList.addItem("User3");

        // Nachrichtenanzeige (read-only)
        TextBox messageBox = new TextBox(new TerminalSize(50, 15), TextBox.Style.MULTI_LINE);
        messageBox.setReadOnly(true); // Nachrichtenanzeige vor Bearbeitung schützen

        // Eingabefeld
        TextBox inputBox = new TextBox(new TerminalSize(50, 1));
        //inputBox.setHint("Nachricht eingeben...");

        // Senden-Button mit Aktion
        Button sendButton = new Button("Senden", () -> {
            String selectedUser = userList.getSelectedItem();
            String message = inputBox.getText();

            if (selectedUser != null && !message.isEmpty()) {
                // Nachricht verarbeiten
                messageBox.addLine("Du an " + selectedUser + ": " + message);
                inputHandler.notifyObservers("Nachricht an " + selectedUser + ": " + message);

                // Simulierte Antwort
                messageBox.addLine(selectedUser + ": Antwort auf: " + message);

                inputBox.setText(""); // Eingabefeld leeren
            } else {
                messageBox.addLine("Bitte einen Benutzer auswählen und eine Nachricht eingeben.");
            }
        });

        // Elemente dem Panel hinzufügen
        mainPanel.addComponent(new Label("Benutzerliste:"));
        mainPanel.addComponent(userList); // Navigierbar
        mainPanel.addComponent(new Label("Chatverlauf:"));
        mainPanel.addComponent(messageBox); // Read-only TextBox
        mainPanel.addComponent(inputBox); // Eingabefeld
        mainPanel.addComponent(sendButton); // Button

        // Fensterinhalt setzen
        mainWindow.setComponent(mainPanel);

        // GUI starten
        gui.addWindowAndWait(mainWindow);

        // Terminal zurücksetzen, wenn GUI geschlossen wird
        screen.stopScreen();
    }
}
