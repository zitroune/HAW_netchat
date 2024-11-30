
/*

package werkzeug;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


import java.io.IOException;
public class ChatApplication {
    private final Terminal terminal;
    private final Screen screen;
    private final MultiWindowTextGUI gui;
    private final Window window;
    private final TextBox chatBox;
    private final TextBox inputBox;
    private final IUserInputHandler userInputHandler;

    public ChatApplication(IUserInputHandler userInputHandler) throws IOException {
        this.userInputHandler = userInputHandler;
        terminal = new DefaultTerminalFactory().setForceTextTerminal(true).createTerminal();
        screen = new DefaultTerminalFactory().setForceTextTerminal(true).createScreen();
        screen.startScreen();

        gui = new MultiWindowTextGUI(screen);
        window = new BasicWindow("Chat Application");

        Panel panel = new Panel();
        panel.setLayoutManager(new LinearLayout());

        Label chatLabel = new Label("Chat:");
        panel.addComponent(chatLabel);

        chatBox = new TextBox().setReadOnly(true)
                .setPreferredSize(new TerminalSize(50, 10));
        panel.addComponent(chatBox);

        inputBox = new TextBox().setPreferredSize(new TerminalSize(50, 3));
        panel.addComponent(inputBox);

        Button sendButton = new Button("Send", () -> {
            String message = inputBox.getText();
            if (!message.isEmpty()) {
                // Update the chat box with the message
                chatBox.setText(chatBox.getText() + "\n" + "You: " + message);
                inputBox.setText("");
                // Notify observers
                userInputHandler.notifyObservers(message);
            }
        });
        panel.addComponent(sendButton);

        window.setComponent(panel);
        gui.addWindow(window);
    }



    public void start() {
        gui.waitForWindowToClose(window);
    }
}

 */