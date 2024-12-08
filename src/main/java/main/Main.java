package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import repository.RoutingTableRepository;
import service.RoutingService;
import werkzeug.Dispatcher;
import service.ReceivingService;
import service.UserService;
import werkzeug.UserInterface;
import entity.Route;

import java.net.InetAddress;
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

        ApplicationContext context = SpringApplication.run(Main.class, args);
        RoutingTableRepository repository = context.getBean(RoutingTableRepository.class);

        RoutingService routingService = new RoutingService(dispatcher, repository);
        ReceivingService receivingService = new ReceivingService(dispatcher);
        UserService userService = new UserService(dispatcher);
        UserInterface userInterface = new UserInterface(dispatcher);

        // Beispiel: Einen Eintrag in die Datenbank schreiben
        InetAddress destination = InetAddress.getByName("192.168.0.1");
        InetAddress gateway = InetAddress.getByName("192.168.0.254");
        Route route = new Route(destination, 24, gateway, 2);
        repository.save(route);

        // Benutzeroberfläche starten
        userInterface.start();

        // Spring-Kontext beenden
        //SpringApplication.exit(context);
    }
}
