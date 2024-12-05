package werkzeug;

import material.IUser;

import java.util.ArrayList;
import java.util.List;

public class UserInputHandler implements IUserInputHandler {
    private final List<IObserver<String>> observers = new ArrayList<>();
    private final List<IUser> users = new ArrayList<>();
    private final IMessageHandler messageHandler;

    public UserInputHandler(IMessageHandler messageHandler) {
        this.messageHandler = messageHandler;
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
    public void notifyObservers(String data) {
        for (IObserver<String> observer : observers) {
            observer.update(data);
        }
    }
    @Override
    public void update(String data) {
    }

    // TODO hier stattdessen notify an die jeweils Interessierten der Nachricht
    @Override
    public void handleInput(String data) {
        // Verarbeitung der Benutzereingaben
        if (data.startsWith("list")) {
            notifyObservers("list");
        } else if (data.startsWith("chat")) {
            String[] parts = data.split(" ");
            if (parts.length < 2) {
                System.out.println("Ungültiger Befehl. Beispiel: chat <username>");
                return;
            }
            String username = parts[1];
            IUser user = users.stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username))
                    .findFirst()
                    .orElse(null);
            if (user == null) {
                System.out.println("Benutzer nicht gefunden: " + username);
            } else {
                System.out.println("Nachricht eingeben:");
            }
        }
    }

    @Override
    public List<IUser> getUsers() {
        return users;
    }

    @Override
    public void sendMessageToUser(IUser user, String message) {
        messageHandler.receiveMessage(user, message);
    }
}
