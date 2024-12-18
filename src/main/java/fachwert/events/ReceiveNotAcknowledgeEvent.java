package fachwert.events;

import fachwert.message.Message;

public record ReceiveNotAcknowledgeEvent(Message nackMessage) implements IEvent {
}
