package fachwert;

import fachwert.message.Message;

public record ReceiveTextEvent(Message txtMessage) implements IEvent {
}
