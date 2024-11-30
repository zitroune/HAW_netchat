package werkzeug;

public class MessageHandler implements IMessageHandler {
    @Override
    public void handleMessage(String message) {
        // TODO implementation
        System.out.println("Message received: " + message);
    }

    @Override
    public void update(String data) {
        // TODO implementation
    }
}
