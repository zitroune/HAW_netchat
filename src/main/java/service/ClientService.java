package service;

import fachwert.*;
import material.Client;
import werkzeug.Dispatcher;

import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ClientService implements IClientService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Dispatcher dispatcher;

    private Map<InetAddress, Client> clients;

    public ClientService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        scheduler.scheduleAtFixedRate(this::scheduleRequestRoutingUpdateEvent, 0, 1, TimeUnit.SECONDS);

        clients = new HashMap<>();

        // Der RoutingService interessiert sich für RoutingInformationPayload
        dispatcher.getEvents()
                .ofType(RoutingUpdateEvent.class)
                .subscribe(this::handleRoutingUpdateEvent);

        dispatcher.getEvents()
                .ofType(TextEvent.class)
                .subscribe(this::handleTextEvent);

        dispatcher.getEvents()
                .ofType(AcknowledgeEvent.class)
                .subscribe(this::handleAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(NotAcknowledgeEvent.class)
                .subscribe(this::handleNotAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(RoutingUpdateEvent.class)
                .subscribe(this::handleRoutingUpdateEvent);

        dispatcher.getEvents()
                .ofType(MessageForwardingEvent.class)
                .subscribe(this::handleMessageForwardingEvent);
    }

    private void handleMessageForwardingEvent(MessageForwardingEvent messageForwardingEvent) {
        // TODO implementiere das Weiterleiten einer Nachricht
    }

    private void handleTextEvent(TextEvent textEvent) {
        // TODO implementiere das Erhalten von TextPayload
    }

    private void handleAcknowledgeEvent(AcknowledgeEvent acknowledgeEvent) {
        // TODO implementiere das Erhalten des NotAcknowledgePayload
    }

    private void handleNotAcknowledgeEvent(NotAcknowledgeEvent notAcknowledgeEvent) {
        // TODO implementiere das Erhalten des AcknowledgePayload
    }

    private void handleRoutingUpdateEvent(RoutingUpdateEvent routingInformation) {
        // TODO implementiere Erhalten der RoutingInformation vom RoutingTableRepository
        Map<InetAddress, Client> clients;
        Set<InetAddress> updatedNeighbours = routingInformation.gateways();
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
