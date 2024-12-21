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
        history.append("\n--------------------- USER CHAT ---------------------------").append("\n").
                append(address.getHostAddress()).append(" ").append(name).append("\n");

        String userNameHeader = name + ":".toUpperCase();
        history.append(String.format("%50s\n", userNameHeader)); // Rechts ausgerichteter String mit Breite 50
        String yourNameHeader = "YOU: ";
        history.append(String.format("%50s\n", yourNameHeader)); // Rechts ausgerichteter String mit Breite 50

        if (chat.getMessages().isEmpty()) {
            history.append("chat is empty\n");
        }

        for (Message msg : chat.getMessages()) {

            InetAddress msgInetAddress = InetAddressHelper.longToInetAddress(msg.getHeader().getSenderIP());
            if (address.equals(msgInetAddress)) {
                // Message ist vom eigenen User
                TextPayload txt = (TextPayload) msg.getPayload();
                history.append(String.format("%50s\n", txt.getText())); // Rechts ausgerichteter String mit Breite 50
            } else {
                // Message ist vom anderen User
                TextPayload txt = (TextPayload) msg.getPayload();
                history.append(String.format("%-50s\n", txt.getText())); // Links ausgerichteter String mit Breite 50
            }
        }
        return history.toString();
    }

    public Long getNextMessageID() {
        return ++sendMessageIDs;
    }
}