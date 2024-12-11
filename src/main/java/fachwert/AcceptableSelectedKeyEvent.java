package fachwert;

import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;

public record AcceptableSelectedKeyEvent(SelectionKey key) implements IEvent {
}
