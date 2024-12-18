package fachwert.events;

import java.nio.channels.SelectionKey;

public record ResponseSelectedKeyWritableEvent(SelectionKey selectionKey) implements IEvent {
}
