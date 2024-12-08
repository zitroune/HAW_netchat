package fachwert;

public record AcknowledgeEvent(AcknowledgePayload ackPayload) implements IEvent {
}
