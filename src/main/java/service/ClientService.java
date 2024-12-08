package service;

import fachwert.RequestRoutingUpdateEvent;
import fachwert.RoutingUpdateEvent;
import werkzeug.Dispatcher;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ClientService implements IClientService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Dispatcher dispatcher;

    public ClientService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        scheduler.scheduleAtFixedRate(this::scheduleRequestRoutingUpdateEvent, 0, 1, TimeUnit.SECONDS);

        // Der RoutingService interessiert sich für RoutingInformationEvent
        dispatcher.getEvents()
                .ofType(RoutingUpdateEvent.class)
                .subscribe(this::handleRoutingUpdateEvent);
    }

    // TODO impementiere auslesen der Routing Information für alle Clients
    private void handleRoutingUpdateEvent(RoutingUpdateEvent routingInformation) {
    }

    // frage jede Sekunde nach aktuellen Routing Informationen
    private void scheduleRequestRoutingUpdateEvent() {
        try {
            dispatcher.publish(new RequestRoutingUpdateEvent());
        } catch (Exception ex) {
            ex.printStackTrace(); // Fehlerprotokollierung
        }
    }
}
