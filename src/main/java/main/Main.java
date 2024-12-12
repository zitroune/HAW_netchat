package main;

import fachwert.*;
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
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;
import werkzeug.UserInterface;
import entity.Route;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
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

        // Check for IP argument
        if (args.length != 0 && !args[0].isEmpty()) {
            try {
                InetAddress ownIP = InetAddress.getByAddress(args[0].getBytes());
                long longIO = InetAddressHelper.InetAddressToLong(ownIP);
                IpProvider.setIpAddress(longIO);
                System.out.println("IP is" + IpProvider.getIpAddress());
            } catch (UnknownHostException e) {
                System.out.println("invalid IP argument");
                throw new RuntimeException();
            }
        }

        InetAddress ownIP = InetAddress.getByName("10.8.0.58");
        long longIO = InetAddressHelper.InetAddressToLong(ownIP);
        IpProvider.setIpAddress(longIO);
        IpProvider.setIpAddress(longIO);
        System.out.println("IP is" + IpProvider.getIpAddress());

        Dispatcher dispatcher = new Dispatcher();

        ApplicationContext context = SpringApplication.run(Main.class, args);
        RoutingTableRepository routingRepository = context.getBean(RoutingTableRepository.class);
        //UserRepository userRepository = context.getBean(UserRepository.class);

        RoutingService routingService = new RoutingService(dispatcher, routingRepository);
        RoutingInformationFeeder feeder = new RoutingInformationFeeder(dispatcher);
        //ReceivingService receivingService = new ReceivingService(dispatcher);
        UserService userService = new UserService(dispatcher);
        UserInterface userInterface = new UserInterface(dispatcher);

        // Beispiel: Eine Route als RoutingInformation senden
        // InetAddress destination = InetAddress.getByName("192.168.0.1");
        // InetAddress gateway = InetAddress.getByName("192.168.0.254");
        // Route route = new Route(destination, 24, gateway, 2);
        //routingRepository.save(route);

        // List<Route> routingTable = new ArrayList<>();
        // routingTable.add(route);
        // RoutingInformationPayload routePayload = new RoutingInformationPayload();
        // routePayload.setRoutingTable(routingTable);

        // dispatcher.publish(new ReceiveRoutingInformationEvent(routePayload));


        // Benutzeroberfläche starten

        Selector selector = Selector.open();
        WriteService writeService = new WriteService(dispatcher);
        ReceivingService receivingService = new ReceivingService(dispatcher);
        ConnectionService connectionService = new ConnectionService(selector, dispatcher);
        Thread selectorService = new Thread(new SelectorService(selector, dispatcher));
        selectorService.start();
        //dispatcher.publish(new ConnectToNewUserEvent(InetAddress.getByName("10.8.0.22")));
        //Thread.sleep(5000);
        //long dest = InetAddressHelper.InetAddressToLong(InetAddress.getByName("10.8.0.22"));
        //String messageJson  = "{\"HEADER\":{\"MSG_TYPE\":0,\"TTL\":16,\"SIZE\":40,\"SENDER_IP\":3232235521,\"DESTINATION_IP\":"+dest+",\"CHECKSUM\":0},\"BODY\":{\"MSG_ID\":0,\"TEXT\":\"Hallo, dies ist eine Beispielnachricht.\"}}";
        //Message message = Message.deserializeJson(messageJson);
        //dispatcher.publish(new SendMessageEvent(InetAddress.getByName("10.8.0.22"), message));
        //selectorService.join();

        userInterface.start();
    }
}
