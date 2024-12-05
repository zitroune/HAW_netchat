package material;

import fachwert.Message;

import java.io.IOException;

public interface Client {
    void sendMessage(Message message) throws IOException;
    void ackMessage(String messageID);
}
