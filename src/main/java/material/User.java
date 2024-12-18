package material;

import fachwert.message.Message;
import fachwert.message.TextPayload;
import lombok.Data;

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

        if (chat.getMessages().isEmpty()) {
            history.append("chat is empty\n");
        } else {

        }

        for (Message msg : chat.getMessages()) {
            long msgAddress = msg.getHeader().getSenderIP();
            if (InetEqualsLongAddress(address, msgAddress)) {
                // Message ist vom eigenen User
                TextPayload txt = (TextPayload) msg.getPayload();
                String myText = "you: " + txt.getText();
                history.append(String.format("%-50s\n", myText)); // Links ausgerichteter String mit Breite 50
            } else {
                // Message ist vom anderen User
                String otherText = name + ": " + msg.getPayload();
                history.append(String.format("%50s\n", otherText)); // Rechts ausgerichteter String mit Breite 50
            }
        }
        return history.toString();
    }

    public Long getNextMessageID() {
        return ++sendMessageIDs;
    }
}