package main;

import fachwert.ConnectToNewUserEvent;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import service.ConnectionService;
import service.SelectorService;
import werkzeug.Dispatcher;
import werkzeug.MessageHandler;
import service.UserInterfaceService;
import werkzeug.UserInterface;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.channels.Selector;

@SpringBootApplication
public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        // Starte den Spring-Kontext, um das Repository zu nutzen
//        ApplicationContext context = SpringApplication.run(Main.class, args);
//
//        // Hole das Repository aus dem Spring-Kontext
//        RoutingTableRepository repository = context.getBean(RoutingTableRepository.class);
//
//        // Beispiel: Einen Eintrag in die Datenbank schreiben
//        InetAddress destination = InetAddress.getByName("192.168.0.1");
//        InetAddress gateway = InetAddress.getByName("192.168.0.254");
//        Route route = new Route(null, 24, destination, 1, gateway);
//        repository.save(route);
//
//        // Beispiel: Alle Routen ausgeben
//        repository.findAll().forEach(System.out::println);

        // Test UserInterface ObsSub
        Dispatcher dispatcher = new Dispatcher();
        Selector selector = Selector.open();
        ConnectionService connectionService = new ConnectionService(selector, dispatcher);
        Thread selectorService = new Thread(new SelectorService(selector, dispatcher));
        selectorService.start();
        //dispatcher.publish(new ConnectToNewUserEvent(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 8080)));
        selectorService.join();
        /*
        MessageHandler messageHandler = new MessageHandler(dispatcher);
        UserInterfaceService userInputhandler = new UserInterfaceService(dispatcher);
        UserInterface userInterface = new UserInterface(dispatcher);


        // Benutzer hinzufügen


        // Benutzeroberfläche starten
        userInterface.start();

        // Spring-Kontext beenden
        //SpringApplication.exit(context);

         */
    }
}
