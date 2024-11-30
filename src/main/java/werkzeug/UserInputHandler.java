package werkzeug;

import java.util.ArrayList;
import java.util.List;

public class UserInputHandler implements IUserInputHandler {
    private static UserInputHandler instance;

    private final List<IObserver<String>> observers = new ArrayList<>();

    public static synchronized UserInputHandler getInstance() {
        if (instance == null) {
            instance = new UserInputHandler();
        }
        return instance;
    }


    @Override
    public void addObserver(IObserver<String> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(IObserver<String> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (IObserver<String> observer : observers) {
            observer.update(message);
        }
    }

}
