package werkzeug;
/*
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.Scanner;

public class UserClient {
    private final WebSocketClient client;

    public UserClient(String serverUri) throws Exception {
        client = new WebSocketClient(new URI(serverUri)) {
            @Override
            public void onOpen(ServerHandshake handshake) {
                System.out.println("Connected to server!");
            }

            @Override
            public void onMessage(String message) {
                System.out.println("Server: " + message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("Disconnected from server: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                ex.printStackTrace();
            }
        };
    }

    public void start() throws Exception {
        client.connectBlocking(); // Blockiert, bis die Verbindung hergestellt ist

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Type a message (type 'exit' to quit):");
            while (true) {
                String input = scanner.nextLine();
                if ("exit".equalsIgnoreCase(input)) {
                    client.close();
                    break;
                }
                client.send(input);
            }
        }
    }
}
*/