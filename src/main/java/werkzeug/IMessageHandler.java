package werkzeug;

import material.IUser;

public interface IMessageHandler {
    void receiveMessage(IUser from, String message);
}
