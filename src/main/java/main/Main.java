package main;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import service.ClientService;
import werkzeug.Dispatcher;
import werkzeug.InputMessageHandler;
import service.UserInterfaceService;
import werkzeug.UserInterface;

import java.net.UnknownHostException;

@SpringBootApplication
public class Main {
    public static void main(String[] args) throws UnknownHostException {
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
        InputMessageHandler messageHandler = new InputMessageHandler(dispatcher, 1921680254);
        UserInterfaceService userInputhandler = new UserInterfaceService(dispatcher);
        UserInterface userInterface = new UserInterface(dispatcher);
        ClientService clientService = new ClientService(dispatcher);


        // Benutzeroberfläche starten
        userInterface.start();

        // Spring-Kontext beenden
        //SpringApplication.exit(context);
    }
}
