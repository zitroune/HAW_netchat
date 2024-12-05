package material;

import fachwert.Message;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class ClientImpl implements Client {
    @NonNull
    private SocketChannel channel;
    @NonNull
    private InetAddress address;
    private List<Message> messagesSend;

    public ClientImpl(SocketChannel channel, InetAddress address) {
        this.channel = channel;
        this.address = address;
        this.messagesSend = new ArrayList<>();
    }

    @Override
    public void sendMessage(Message message) throws IOException {
        messagesSend.add(message);
        channel.write(ByteBuffer.wrap(message.toJSONString().getBytes()));
    }

    @Override
    public void ackMessage(String messageID) {
        for (Message message : messagesSend) {
            if (messageID.equals(message.getID())) {
                messagesSend.remove(message);
                return;
            }
        }
    }
}
