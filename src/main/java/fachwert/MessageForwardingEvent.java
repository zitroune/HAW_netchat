package fachwert;

public record MessageForwardingEvent(Message forwardMessage) implements IEvent {
}
