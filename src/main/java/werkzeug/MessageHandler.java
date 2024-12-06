package werkzeug;

import material.IUser;

public class MessageHandler implements IMessageHandler{
    @Override
    public void receiveMessage(IUser from, String message) {
        System.out.println("Nachricht von " + from.getUsername() + ": " + message);
    }
}
