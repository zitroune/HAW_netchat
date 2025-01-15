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

/**
 * Main class for the Netchat application.
 *
 * Authors:
 * - Leon Fischer
 * - Stepan Konoplev
 *
 * License: MIT
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = {"fachwert/entity"})
@EnableAsync
public class Main {
    public static void main(String[] args) throws IOException {
        DebugPrinter.startThread();
        DebugPrinter.debug(SYSTEM, "Starting Netchat");

        IpProvider.initialize();

        ApplicationContext context = SpringApplication.run(Main.class, args);
        RoutingTableRepository routingRepository = context.getBean(RoutingTableRepository.class);

        Dispatcher dispatcher = new Dispatcher();
        UserService userService = new UserService(dispatcher);
        WriteService writeService = new WriteService(dispatcher);
        ReceivingService receivingService = new ReceivingService(dispatcher);
        NeighbourWatchDog neighbourWatchDog = new NeighbourWatchDog(dispatcher);
        RoutingService routingService = new RoutingService(dispatcher, routingRepository);
        RoutingInformationFeeder feeder = new RoutingInformationFeeder(routingService, dispatcher);

        routingService.startListening();
        userService.startListening();

        Selector selector;
        try {
            selector = Selector.open();
        } catch (IOException e) {
            DebugPrinter.debug(SYSTEM, "Failed to open Selector: " + e.getMessage());
            throw e; // Fail fast
        }

        ConnectionService connectionService = new ConnectionService(selector, dispatcher);
        Thread selectorService = new Thread(new SelectorService(writeService, receivingService, connectionService, selector));
        selectorService.start();

        UserInterface userInterface = new UserInterface(userService);
        userInterface.start();

        DebugPrinter.debug(SYSTEM, "All systems running");
    }
}
