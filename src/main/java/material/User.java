package material;

import fachwert.message.Message;
import fachwert.message.TextPayload;
import lombok.Data;
import werkzeug.InetAddressHelper;

import java.net.InetAddress;

import static werkzeug.InetAddressHelper.InetEqualsLongAddress;

@Data
public class User {
    private InetAddress address;
    private String name;
    private int index;
    private Long sendMessageIDs;
    private final Chat chat = new Chat();

    public User(InetAddress address, String name, int index) {
        this.address = address;
        this.name = name;
        this.index = index;
        this.sendMessageIDs = 0L;
    }

    public void receiveMessage(Message msg) {
        chat.addMessage(msg);
    }

    public String getChatHistory() {

        StringBuilder history = new StringBuilder();
        history.append("\n--------------------- USER CHAT ---------------------------").append("\n");

        String chatUsers = getString();

        history.append(chatUsers).append("\n")
                .append("-----------------------------------------------------------\n");

        if (chat.getMessages().isEmpty()) {
            history.append("chat is empty\n");
        }

        for (Message msg : chat.getMessages()) {

            InetAddress msgInetAddress = InetAddressHelper.longToInetAddress(msg.getHeader().getSenderIP());
            if (address.equals(msgInetAddress)) {
                // Message ist vom eigenen User
                TextPayload txt = (TextPayload) msg.getPayload();
                history.append(String.format("%59s\n", txt.getText())); // Rechts ausgerichteter String mit Breite 50
            } else {
                // Message ist vom anderen User
                TextPayload txt = (TextPayload) msg.getPayload();
                history.append(String.format("%-59s\n", txt.getText())); // Links ausgerichteter String mit Breite 50
            }
        }
        history.append("-----------------------------------------------------------\n");
        return history.toString();
    }

    private String getString() {
        int totalWidth = 59; // Breite der Zeile, basierend auf dem Header

        // Inhalt links erstellen (IP + name)
        String user = address.getHostAddress() + " " + name;

        // Abstand für "YOU" berechnen
        int paddingLength = totalWidth - user.length() - 3; // -3 für "| " und "YOU"

        // Padding-String
        String padding = " ".repeat(Math.max(0, paddingLength));

        // Zeile zusammenfügen
        String row = String.format("%s%syou", user, padding);
        return row;
    }

    public Long getNextMessageID() {
        return ++sendMessageIDs;
    }
}