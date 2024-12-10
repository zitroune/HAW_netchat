package fachwert;

public record ReceiveAcknowledgeEvent(Message ackMessage) implements IEvent {
}
