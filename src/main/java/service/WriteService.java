package service;

import fachwert.events.DisconnectUserEvent;
import fachwert.events.OpenChannelToWriteEvent;
import fachwert.events.ResponseSelectedKeyWritableEvent;
import fachwert.events.SendMessageEvent;
import fachwert.message.IMessage;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static werkzeug.DebugPrinter.DebugCategory.*;

public class WriteService {
    private final Dispatcher dispatcher;
    private final Map<InetAddress, Queue<IMessage>> messages;

    public WriteService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.messages = new ConcurrentHashMap<>();

        dispatcher.getEvents()
                .ofType(SendMessageEvent.class)
                .subscribe(this::handleSendMessageEvent);

        dispatcher.getEvents()
                .ofType(DisconnectUserEvent.class)
                .subscribe(this::handleDisconnectUserEvent);
    }

    private void handleDisconnectUserEvent(DisconnectUserEvent disconnectUserEvent) {
        messages.remove(disconnectUserEvent.disconnectUser());
    }

    public void ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent) {
        SelectionKey key = responseSelectedKeyWritableEvent.selectionKey();
        DebugPrinter.debug(NETWORK, "entered ResponseSelectedKeyWritableEvent for key" + key.hashCode() + " for channel " + InetAddressHelper.InetAddressToLong(((SocketChannel) key.channel()).socket().getInetAddress()));
        String messageAsJson = "";
        InetAddress channelAddress = null;

        try (SocketChannel channel = (SocketChannel) key.channel()) {
            channelAddress = channel.socket().getInetAddress();
            Queue<IMessage> queue = messages.get(channelAddress);

            if (queue == null || queue.isEmpty()) {
                DebugPrinter.debug(ERROR, "Error: No messages or queue for " + channelAddress);
                return;
            }

            IMessage message = queue.poll();
            if (message == null) {
                DebugPrinter.debug(ERROR, "Error: Message in the queue is null");
                return;
            }

            messageAsJson = message.toJSONString();
            ByteBuffer buffer = ByteBuffer.wrap(messageAsJson.getBytes());
            channel.write(buffer);

            if (!queue.isEmpty()) {
                dispatcher.publish(new OpenChannelToWriteEvent(channelAddress));
            }
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Sending to " + channelAddress + " failed. Error: " + e.getMessage());
        } catch (Exception e) {
            DebugPrinter.debug(ERROR, "Unexpected error: " + e.getMessage());
        } finally {
            key.cancel();
        }
        DebugPrinter.debug(NETWORK, "WriteService: Sent message: " + messageAsJson);
    }

    private void handleSendMessageEvent(SendMessageEvent sendMessageEvent) {
        InetAddress gatewayAddress = sendMessageEvent.gatewayAddress();
        messages.putIfAbsent(gatewayAddress, new ArrayDeque<>());
        Queue<IMessage> queue = messages.get(gatewayAddress);
        queue.add(sendMessageEvent.message());
        if (!(queue.size() > 1)) {
            dispatcher.publish(new OpenChannelToWriteEvent(gatewayAddress));
        }
        DebugPrinter.debug(NETWORK, "Write Service: queue size " + queue.size());
    }
}