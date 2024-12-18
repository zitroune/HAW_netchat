package fachwert.events;

import fachwert.message.Message;

public record ReceiveAcknowledgeEvent(Message ackMessage) implements IEvent {
}
