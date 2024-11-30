package main;

import werkzeug.*;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {

        UserServer server = new UserServer();
        server.start();


        /*
        try {
            IUserInputHandler userInputHandler = new UserInputHandler();
            IMessageHandler messageHandler = new MessageHandler();
            userInputHandler.addObserver(messageHandler);

            ChatApplication chatApp = new ChatApplication(userInputHandler);
            chatApp.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
         */
    }
}
