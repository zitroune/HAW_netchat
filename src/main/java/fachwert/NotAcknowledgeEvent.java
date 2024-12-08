package fachwert;

public record NotAcknowledgeEvent(NotAcknowledgePayload nackPayload) implements IEvent {
}
