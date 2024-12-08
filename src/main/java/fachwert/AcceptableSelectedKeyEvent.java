package fachwert;

import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;

public record AcceptableSelectedKeyEvent(Selector selector, SelectionKey key) implements IEvent {
}
