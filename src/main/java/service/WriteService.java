package service;

import fachwert.*;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

import static com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolver.iterator;

public class WriteService implements IWriteService {
    private final Dispatcher dispatcher;
    private Map<InetAddress, Queue<IMessage>> messages;

    public WriteService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(SendMessageEvent.class)
                .subscribe(this::handleSendMessageEvent);

        dispatcher.getEvents()
                .ofType(ResponseSelectedKeyWritableEvent.class)
                .subscribe(this::ResponseSelectedKeyWritableEvent);

        dispatcher.getEvents()
                .ofType(SendTextEvent.class)
                .subscribe(this::handleSendTextEvent);

        dispatcher.getEvents()
                .ofType(SendAcknowledgeEvent.class)
                .subscribe(this::handleSendAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(SendNotAcknowledgeEvent.class)
                .subscribe(this::handleSendNotAcknowledgeEvent);

        dispatcher.getEvents()
                .ofType(SendRoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationEvent);
    }

    private void ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent) {
        SelectionKey key = responseSelectedKeyWritableEvent.selectionKey();
        SocketChannel channel = (SocketChannel) key.channel();
        InetAddress channelAddress = channel.socket().getInetAddress();
        Queue<IMessage> queue = messages.get(channelAddress);
        IMessage message = queue.poll();

        if(message == null) {
            System.err.println("No message found for " + channelAddress);
            return;
        }

        String messageAsJson = message.toJSONString();
        byte[] messageByte = messageAsJson.getBytes();

        ByteBuffer buffer = ByteBuffer.wrap(messageByte);
        try {
            channel.write(buffer);
        } catch (IOException e) {
            System.err.println("sending failed. Error: " + e.getMessage());
        }
        System.out.println("send message: " + messageAsJson);

        buffer.clear();
        key.interestOpsAnd(~SelectionKey.OP_WRITE);
        if(!queue.isEmpty()) {
            dispatcher.publish(new RequestWriteKeyEvent(channelAddress));
        }
    }

    private void handleSendMessageEvent(SendMessageEvent sendMessageEvent) {
        InetAddress gatewayAddress = sendMessageEvent.gatewayAddress();
        messages.putIfAbsent(gatewayAddress, new LinkedList<>());
        messages.get(gatewayAddress).add(sendMessageEvent.message());

    }

    private void handleRoutingInformationEvent(SendRoutingInformationEvent sendRoutingInformationEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendNotAcknowledgeEvent(SendNotAcknowledgeEvent sendNotAcknowledgeEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendAcknowledgeEvent(SendAcknowledgeEvent sendAcknowledgeEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

    private void handleSendTextEvent(SendTextEvent sendTextEvent) {
        // TODO Hau ins Netzwerk das Ding
    }

}
