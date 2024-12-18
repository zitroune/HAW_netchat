package fachwert.events;

import java.nio.channels.SelectionKey;

public record ReadableSelectedKeyEvent(SelectionKey key) implements IEvent {
}
