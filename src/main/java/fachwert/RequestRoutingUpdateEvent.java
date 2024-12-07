package fachwert;

public record RequestRoutingUpdateEvent() implements IEvent {
    @Override
    public String getPayload() {
        return "RequestRoutingUpdateEvent";
    }
}
