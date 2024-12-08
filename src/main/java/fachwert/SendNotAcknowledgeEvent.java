package fachwert;

public record SendNotAcknowledgeEvent(String messageJson) implements IEvent {
}
