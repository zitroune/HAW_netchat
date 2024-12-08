package service;

import java.io.IOException;
import java.nio.channels.Selector;

public class SelectorService {
    Selector selector;

    public SelectorService() throws IOException {
        this.selector = Selector.open();
    }
}
