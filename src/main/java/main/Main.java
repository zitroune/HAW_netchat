package main;

import werkzeug.*;

import java.io.IOException;


public class Main {
    public static void main(String[] args) {
        UserInputHandler inputHandler = new UserInputHandler(); // Handler erstellen
        ChatApplication chatApp = new ChatApplication(inputHandler);

        // Observer hinzufügen (Beispiel: Einfacher Observer, der Nachrichten in die Konsole schreibt)
        inputHandler.addObserver(message -> System.out.println("[Observer]: " + message));

        try {
            chatApp.start();
        } catch (IOException e) {
            System.err.println("Fehler beim Start der Chat-Anwendung: " + e.getMessage());
        }
    }
}
