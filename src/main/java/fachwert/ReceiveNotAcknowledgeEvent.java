package fachwert;

public record ReceiveNotAcknowledgeEvent(Message nackMessage) implements IEvent {
}
