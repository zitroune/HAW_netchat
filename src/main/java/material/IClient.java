package material;

import fachwert.IMessage;

import java.io.IOException;

public interface IClient {
    void sendMessage(IMessage message) throws IOException;
    void ackMessage(Long messageID);
}
