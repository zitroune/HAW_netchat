package fachwert.events;

import java.nio.channels.SelectionKey;

public record AcceptableSelectedKeyEvent(SelectionKey key) implements IEvent {
}
