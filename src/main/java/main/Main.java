package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import service.*;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import repository.RoutingTableRepository;
import werkzeug.*;
import service.RoutingService;

import java.io.IOException;
import java.nio.channels.Selector;

import static werkzeug.DebugPrinter.DebugCategory.SYSTEM;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = {"fachwert/entity"})
@EnableAsync
public class Main {
    public static void main(String[] args) throws IOException {

        // starte Debugger
        DebugPrinter.startThread();
        DebugPrinter.debug(SYSTEM, "Starting Netchat");
        // search for your own IP Address
        IpProvider.initialize();

        Dispatcher dispatcher = new Dispatcher();

        ApplicationContext context = SpringApplication.run(Main.class, args);
        RoutingTableRepository routingRepository = context.getBean(RoutingTableRepository.class);

        UserService userService = new UserService(dispatcher);
        WriteService writeService = new WriteService(dispatcher);
        ReceivingService receivingService = new ReceivingService(dispatcher);
        NeighbourWatchDog neighbourWatchDog = new NeighbourWatchDog(dispatcher);
        RoutingService routingService = new RoutingService(dispatcher, routingRepository);
        RoutingInformationFeeder feeder = new RoutingInformationFeeder(routingService, dispatcher);


        //writeService.startListening();
        //receivingService.startListening();
        routingService.startListening();
        userService.startListening();

        Selector selector = Selector.open();
        ConnectionService connectionService = new ConnectionService(selector, dispatcher);
        //connectionService.startListening();

        Thread selectorService = new Thread(new SelectorService(writeService, receivingService, connectionService, selector));
        selectorService.start();

        // Benutzeroberfläche starten
        UserInterface userInterface = new UserInterface(userService);
        userInterface.start();

        DebugPrinter.debug(SYSTEM, "all Systems running");
    }
}
