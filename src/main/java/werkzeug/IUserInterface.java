package werkzeug;

public interface IUserInterface extends IObserver<String> {
    void start();
    void displayMessage(String message);
    void displayUsers();
}
