package fachwert;

public record UserOutputEvent(String output) implements IEvent {
    @Override
    public String getPayload() {
        return this.output();
    }
}
