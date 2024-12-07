package werkzeug;

import material.IUser;

public class MessageHandler implements IMessageHandler{

    private final Dispatcher dispatcher;

    public MessageHandler(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public void receiveMessage(IUser from, String message) {
        System.out.println("Nachricht von " + from.getUsername() + ": " + message);
    }
}
