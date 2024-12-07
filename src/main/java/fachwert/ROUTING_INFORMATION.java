package fachwert;

public record ROUTING_INFORMATION(IMessageHeader header, IPayload payload) implements IEvent {
    @Override
    public String getPayload() {
        return payload.toString();
    }
}
