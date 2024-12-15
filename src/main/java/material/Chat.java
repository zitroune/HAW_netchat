package material;

import fachwert.message.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Chat {
    private final List<Message> messages = new ArrayList<>();

    public void addMessage(Message msg) {
        messages.add(msg);
    }

    public List<Message> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}