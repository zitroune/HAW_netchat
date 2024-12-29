package material;

import fachwert.message.Message;
import fachwert.message.TextPayload;
import fachwert.state.MsgState;
import lombok.Data;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;
import java.util.Objects;

import static werkzeug.InetAddressHelper.InetEqualsLongAddress;

@Data
public class User {
    private InetAddress address;
    private InetAddress gateway;
    private int hops;
    private boolean neighbour;
    private String name;
    private int index;
    private Long sendMessageIDs;
    private final Chat chat = new Chat();

    public User(String name, InetAddress address, InetAddress gateway, int hops, int index) {
        this.name = name;
        this.address = address;
        this.gateway = gateway;
        this.hops = hops;
        this.index = index;
        this.sendMessageIDs = 0L;
        this.neighbour = isUserNeighbour();
    }

    private boolean isUserNeighbour() {
        return this.address.equals(this.gateway) && !this.address.equals(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress()));
    }

    public User(String name, InetAddress address, int index) {
        this.name = name;
        this.address = address;
        this.gateway = address;
        this.hops = 0;
        this.index = index;
        this.neighbour = false;
        this.sendMessageIDs = 0L;
    }

    public String getChatHistory() {

        StringBuilder history = new StringBuilder();
        history.append("\n------------------------------- USER CHAT ---------------------------------").append("\n");

        String chatUsers = getString();

        history.append(chatUsers).append("\n")
                .append("---------------------------------------------------------------------------\n");

        if (chat.getMessages().isEmpty()) {
            history.append("chat is empty\n");
        }

        for (Message msg : chat.getMessages()) {

            InetAddress msgInetAddress = InetAddressHelper.longToInetAddress(msg.getHeader().getSenderIP());
            if (address.equals(msgInetAddress)) {
                // Message ist vom anderen User
                TextPayload txt = (TextPayload) msg.getPayload();
                Long ID = msg.getPayload().getMsgID();
                String state = msg.getMsgState().name();
                String print = txt.getText() + " (id:" + ID + ")";
                appendFormattedMessage(history, print, 50, false); // Links ausgerichtet
            } else {
                // Message ist vom eigenen User
                TextPayload txt = (TextPayload) msg.getPayload();
                Long ID = msg.getPayload().getMsgID();
                String state = msg.getMsgState().name();
                String print = txt.getText() + " (id:" + ID + ", " + state + ")";
                appendFormattedMessage(history, print, 50, true); // Rechts ausgerichtet
            }
        }
        history.append("---------------------------------------------------------------------------\n");
        return history.toString();
    }

    private void appendFormattedMessage(StringBuilder history, String text, int width, boolean alignRight) {
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + width, text.length());
            String line = text.substring(start, end);

            if (alignRight) {
                // Nachricht vom Benutzer, eingerückt und rechtsbündig
                history.append(String.format("%" + (width + 25) + "s\n", line));
            } else {
                // Nachricht vom anderen Benutzer, linksbündig
                history.append(String.format("%-" + width + "s\n", line));
            }

            start += width;
        }
    }
    private String getString() {
        int totalWidth = 75; // Breite der Zeile, basierend auf dem Header

        // Inhalt links erstellen (IP + name)
        String user = address.getHostAddress() + " " + name;

        String you = Objects.requireNonNull(InetAddressHelper.longToInetAddress(IpProvider.getIpAddress())).getHostAddress() + " you";

        // Abstand für "YOU" berechnen
        int paddingLength = totalWidth - user.length() - you.length();

        // Padding-String
        String padding = " ".repeat(Math.max(0, paddingLength));

        // Zeile zusammenfügen
        return String.format("%s%s%s", user, padding, you);
    }

    public void incrementMessageID() {
        sendMessageIDs = sendMessageIDs+1;
    }

    public Long getNextMessageID() {
        sendMessageIDs = sendMessageIDs+1;
        return sendMessageIDs;
    }
}