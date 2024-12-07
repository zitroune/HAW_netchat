package fachwert;

public record UserInputEvent(String output) implements IEvent {
    @Override
    public String getPayload() {
        return this.output();
    }
}
