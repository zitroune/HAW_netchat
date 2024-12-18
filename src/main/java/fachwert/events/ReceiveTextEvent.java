package fachwert.events;

import fachwert.message.Message;

public record ReceiveTextEvent(Message txtMessage) implements IEvent {
}
