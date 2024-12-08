package fachwert;

public record SendMessageEvent(String address, String message) implements IEvent {
}
