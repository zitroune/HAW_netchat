package fachwert;

public record SendAckEvent() implements IEvent {
    @Override
    public String getPayload() {
        return "SendAckEvent";
    }
}
