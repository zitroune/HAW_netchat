package fachwert;

import java.nio.channels.SelectionKey;

public record WritableSelectedKeyEvent(SelectionKey selectionKey) implements IEvent {
}
