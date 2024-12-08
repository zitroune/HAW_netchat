package werkzeug;

import fachwert.*;
import material.IUser;

public class InputMessageHandler implements IInputMessageHandler {
    private final Dispatcher dispatcher;
    private final long ownIp;
    public InputMessageHandler(Dispatcher dispatcher, long ipv4) {
        this.dispatcher = dispatcher;
        ownIp = ipv4;
    }

    @Override
    public void handleMessage(Message message) {

        // TODO 1. Read Message from Socket
        // TODO 2. Determine Destination for Message
        // TODO 3. Dispatch Message accordingly

        if (message.getHeader().getDestinationIP() == ownIp) {
            // Nachricht ist für uns
            switch (message.getHeader().getMsgType()) {
                case TEXT -> dispatcher.publish(new TextEvent((TextPayload) message.getPayload()));
                case ACKNOWLEDGE -> dispatcher.publish(new AcknowledgeEvent((AcknowledgePayload) message.getPayload()));
                case NOT_ACKNOWLEDGE -> dispatcher.publish(new NotAcknowledgeEvent((NotAcknowledgePayload) message.getPayload()));
                case ROUTING_INFORMATION -> dispatcher.publish(new RoutingInformationEvent((RoutingInformationPayload) message.getPayload()));
            }
        } else {
            // Nachricht ist für jemand anderes, ClientService muss auf TTL und SplitHorizon checken
            dispatcher.publish(new MessageForwardingEvent(message));
        }
    }
}
