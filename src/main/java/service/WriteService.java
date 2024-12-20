package service;

import fachwert.events.OpenChannelToWriteEvent;
import fachwert.events.ResponseSelectedKeyWritableEvent;
import fachwert.events.SendMessageEvent;
import fachwert.message.IMessage;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WriteService {
    private final Dispatcher dispatcher;
    private final Map<InetAddress, Queue<IMessage>> messages;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();


    public WriteService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.messages = new ConcurrentHashMap<>();

        dispatcher.getEvents()
                .ofType(SendMessageEvent.class)
                .subscribe(this::handleSendMessageEvent);

        dispatcher.getEvents()
                .ofType(ResponseSelectedKeyWritableEvent.class)
                .subscribe(this::ResponseSelectedKeyWritableEvent);
    }

    private void ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent) {
        DebugPrinter.debug("entered ResponseSelectedKeyWritableEvent");
        String messageAsJson = "";
        InetAddress channelAddress = null;
        SelectionKey key = responseSelectedKeyWritableEvent.selectionKey();

        try (SocketChannel channel = (SocketChannel) key.channel()) {
            channelAddress = channel.socket().getInetAddress();
            Queue<IMessage> queue = messages.get(channelAddress);

            if (queue == null || queue.isEmpty()) {
                key.interestOpsAnd(~SelectionKey.OP_WRITE); // OP_WRITE entfernen
                System.err.println("No messages or queue for " + channelAddress);
                return;
            }

            IMessage message = queue.poll();
            if (message == null) {
                System.err.println("Message in the queue is null");
                return;
            }

            messageAsJson = message.toJSONString();
            ByteBuffer buffer = ByteBuffer.wrap(messageAsJson.getBytes());
            channel.write(buffer);

            if (!queue.isEmpty()) {
                dispatcher.publish(new OpenChannelToWriteEvent(channelAddress));
            } else {
                key.interestOpsAnd(~SelectionKey.OP_WRITE); // Keine weiteren Daten -> Schreibinteresse entfernen
                messages.remove(channelAddress);
            }

        } catch (IOException e) {
            System.err.println("Sending to " + channelAddress + " failed. Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        } finally {
            key.cancel();
        }
        DebugPrinter.debug("Sent message: " + messageAsJson);
    }

    private void handleSendMessageEvent(SendMessageEvent sendMessageEvent) {
        InetAddress gatewayAddress = sendMessageEvent.gatewayAddress();
        messages.putIfAbsent(gatewayAddress, new ArrayDeque<>());
        messages.get(gatewayAddress).add(sendMessageEvent.message());
        dispatcher.publish(new OpenChannelToWriteEvent(gatewayAddress));
    }

}

