package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import service.*;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import repository.RoutingTableRepository;
//import repository.UserRepository;
import werkzeug.*;
import service.RoutingService;

import java.io.IOException;
import java.nio.channels.Selector;

@SpringBootApplication(scanBasePackages = {"main", "service", "repository", "werkzeug", "fachwert", "material"})
@ComponentScan(basePackages = {"main", "service", "repository", "werkzeug"})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = {"fachwert/entity"})
@EnableAsync
public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {

        // search for your own IP Address
        IpProvider.initialize();

        ApplicationContext context = SpringApplication.run(Main.class, args);

        Dispatcher dispatcher = context.getBean(Dispatcher.class);
        System.out.println("Dispatcher bean loaded: " + dispatcher);
        Selector selector = context.getBean(Selector.class);
        RoutingTableRepository routingRepository = context.getBean(RoutingTableRepository.class);
        System.out.println("RoutingTableRepository bean loaded: " + (routingRepository != null));


        // Services laden
        RoutingService routingService = context.getBean(RoutingService.class);
        ReceivingService receivingService = context.getBean(ReceivingService.class);
        UserService userService = context.getBean(UserService.class);
        context.getBean(WriteService.class);
        context.getBean(NeighbourWatchDog.class);
        context.getBean(RoutingInformationFeeder.class);
        context.getBean(ConnectionService.class);

        routingService.startListening();
        receivingService.startListening();
        userService.startListening();

        // SelectorService separat starten
        Thread selectorService = new Thread(new SelectorService(selector, dispatcher));
        selectorService.start();

        // UserInterface starten
        UserInterface userInterface = context.getBean(UserInterface.class);
        userInterface.start();
    }
}
