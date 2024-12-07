package fachwert;

public record SendNackEvent() implements IEvent {
    @Override
    public String getPayload() {
        return "SendNackEvent";
    }
}
