package material;

import fachwert.IMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class Client implements IClient {
    @NonNull
    private SocketChannel channel;
    @NonNull
    private InetSocketAddress address;
    private List<IMessage> messagesSend;

    public Client(SocketChannel channel, InetSocketAddress address) {
        this.channel = channel;
        this.address = address;
        this.messagesSend = new ArrayList<>();
    }

    @Override
    public void sendMessage(IMessage message) throws IOException {
        if (message == null) {
            return;
        }
        messagesSend.add(message);
        channel.write(ByteBuffer.wrap(message.toJSONString().getBytes()));
    }

    @Override
    public void ackMessage(Long messageID) {
        for (IMessage message : messagesSend) {
            if (messageID.equals(message.getID())) {
                messagesSend.remove(message);
                return;
            }
        }
    }
}
