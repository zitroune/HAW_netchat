package werkzeug;

import io.socket.engineio.server.EngineIoServer;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoSocket;

public class UserServer {
    private static final int PORT = 3000;
    private final EngineIoServer engineIoServer;
    private final SocketIoServer server;
    private final SocketIoNamespace namespace;

    public UserServer() {
        engineIoServer = new EngineIoServer();
        server = new SocketIoServer(engineIoServer);
        namespace = server.namespace("/"); // Standard-Namespace
    }

    public void start() {
        namespace.on("connection", args -> {
            SocketIoSocket socket = (SocketIoSocket) args[0];
            System.out.println("Client connected");

            socket.on("message", args2 -> {
                String message = (String) args2[0];
                System.out.println("Received: " + message);
                // Hier kann der UserInputHandler die Observer benachrichtigen
                UserInputHandler.getInstance().notifyObservers(message);

                // Optional: Sende die Nachricht zurück an den Client
                socket.send("message", "Server received: " + message);
            });

            socket.on("disconnect", args3 -> {
                System.out.println("Client disconnected");
            });
        });

        // Starten des Engine.IO-Servers
        // Hier müssen Sie sicherstellen, dass der Engine.IO-Server HTTP-Anfragen auf dem angegebenen PORT akzeptiert.
        // Dies kann je nach Umgebung unterschiedlich implementiert werden.
        // Beispiel: Integration mit einem Servlet-Container oder Starten eines einfachen HTTP-Servers.
    }
}
