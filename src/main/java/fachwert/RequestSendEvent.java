package fachwert;

public record RequestSendEvent() implements IEvent {
    @Override
    public String getPayload() {
        return "RequestSendEvent";
    }
}
