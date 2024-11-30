package werkzeug;

public interface IMessageHandler extends IObserver<String> {
    void handleMessage(String message);
}
