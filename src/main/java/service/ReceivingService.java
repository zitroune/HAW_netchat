package service;

import fachwert.*;
import werkzeug.Dispatcher;
import werkzeug.IpProvider;

public class ReceivingService implements IReceivingService {
    private final Dispatcher dispatcher;
    public ReceivingService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @Override
    public void handleMessage(Message message) {

        // TODO 1. Read Message from Socket
        // TODO 2. Determine Destination for Message
        // TODO 3. Dispatch Message accordingly

        if (message.getHeader().getDestinationIP() == IpProvider.getIpAddress()) {
            // Nachricht ist für uns
            switch (message.getHeader().getMsgType()) {
                case TEXT -> dispatcher.publish(new ReceiveTextEvent((TextPayload) message.getPayload()));
                case ACKNOWLEDGE -> dispatcher.publish(new ReceiveAcknowledgeEvent((AcknowledgePayload) message.getPayload()));
                case NOT_ACKNOWLEDGE -> dispatcher.publish(new ReceiveNotAcknowledgeEvent((NotAcknowledgePayload) message.getPayload()));
                case ROUTING_INFORMATION -> dispatcher.publish(new RoutingInformationEvent((RoutingInformationPayload) message.getPayload()));
            }
        } else {
            // Nachricht ist für jemand anderes, ClientService muss auf TTL und SplitHorizon checken
            dispatcher.publish(new MessageForwardingEvent(message));
        }
    }
}
