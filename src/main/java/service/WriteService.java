package service;

import fachwert.*;
import werkzeug.Dispatcher;

public class WriteService implements IWriteService {
    private final Dispatcher dispatcher;

    public WriteService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(SendTextEvent.class)
                .subscribe(this::handleSendTextEvent);

        dispatcher.getEvents()
                .ofType(SendAcknowledgeEvent.class)
                .subscribe(this::handleSendAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(SendNotAcknowledgeEvent.class)
                .subscribe(this::handleSendNotAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(SendRoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationEvent);
    }

    private void handleRoutingInformationEvent(SendRoutingInformationEvent sendRoutingInformationEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendNotAcknowledgeEvent(SendNotAcknowledgeEvent sendNotAcknowledgeEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendAcknowledgeEvent(SendAcknowledgeEvent sendAcknowledgeEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendTextEvent(SendTextEvent sendTextEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

}
