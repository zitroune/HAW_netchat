package werkzeug;

import org.java_websocket.server.WebSocketServer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;

import java.net.InetSocketAddress;

public class WebSocketChatServer extends WebSocketServer {
    private final UserInputHandler inputHandler;

    public WebSocketChatServer(int port, UserInputHandler inputHandler) {
        super(new InetSocketAddress(port));
        this.inputHandler = inputHandler;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("Client connected: " + conn.getRemoteSocketAddress());
        conn.send("Welcome to the Chat Server!");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        System.out.println("Message from client: " + message);
        inputHandler.notifyObservers(message); // Nachricht weiterleiten
        conn.send("Server received: " + message); // Antwort senden
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("Client disconnected: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("Error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("WebSocket Server started on port " + getPort());
    }
}
