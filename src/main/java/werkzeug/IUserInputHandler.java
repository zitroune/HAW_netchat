package werkzeug;

import material.IUser;

import java.util.List;

public interface IUserInputHandler extends ISubject<String>, IObserver<String> {
    List<IUser> getUsers();
    void sendMessageToUser(IUser user, String message);
    public void handleInput(String data);
}
