package main;

import fachwert.*;
import org.aspectj.bridge.MessageHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import service.*;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import repository.RoutingTableRepository;
//import repository.UserRepository;
import service.RoutingInformationFeeder;
import service.RoutingService;
import werkzeug.Dispatcher;
import werkzeug.UserInterface;
import entity.Route;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.channels.Selector;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = {"entity"})
@EnableAsync
public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        Dispatcher dispatcher = new Dispatcher();
        /*
        ApplicationContext context = SpringApplication.run(Main.class, args);
        RoutingTableRepository routingRepository = context.getBean(RoutingTableRepository.class);
        //UserRepository userRepository = context.getBean(UserRepository.class);

        RoutingService routingService = new RoutingService(dispatcher, routingRepository);
        RoutingInformationFeeder feeder = new RoutingInformationFeeder(dispatcher);
        ReceivingService receivingService = new ReceivingService(dispatcher);
        UserService userService = new UserService(dispatcher);
        UserInterface userInterface = new UserInterface(dispatcher);

        // Beispiel: Eine Route als RoutingInformation senden
        InetAddress destination = InetAddress.getByName("192.168.0.1");
        InetAddress gateway = InetAddress.getByName("192.168.0.254");
        Route route = new Route(destination, 24, gateway, 2);
        //routingRepository.save(route);

        List<Route> routingTable = new ArrayList<>();
        routingTable.add(route);
        RoutingInformationPayload routePayload = new RoutingInformationPayload();
        routePayload.setRoutingTable(routingTable);

        dispatcher.publish(new RoutingInformationEvent(routePayload));


        // Benutzeroberfläche starten
        userInterface.start();

        // Spring-Kontext beenden
        // SpringApplication.exit(context);
        */
        Selector selector = Selector.open();
        WriteService writeService = new WriteService(dispatcher);
        ConnectionService connectionService = new ConnectionService(selector, dispatcher);
        Thread selectorService = new Thread(new SelectorService(selector, dispatcher));
        selectorService.start();
        dispatcher.publish(new ConnectToNewUserEvent(new InetSocketAddress(InetAddress.getByName("127.0.2.2"), 8080)));
        Thread.sleep(5000);
        String messageJson = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":3232235522,\"CHECKSUM\":0},\"BODY\":{\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\",\"MSG_ID\":0}}";
        Message message = Message.deserializeJson(messageJson);
        dispatcher.publish(new SendMessageEvent(InetAddress.getByName("127.0.2.2"), message));
        selectorService.join();

    }
}
