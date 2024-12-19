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
                .subscribe(SendMessageEvent -> {
                    executorService.submit(() -> handleSendMessageEvent(SendMessageEvent));
                });

        dispatcher.getEvents()
                .ofType(ResponseSelectedKeyWritableEvent.class)
                .subscribe(ResponseSelectedKeyWritableEvent -> {
                    executorService.submit(() -> ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent));
                });
    }

    private void ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent) {
        SelectionKey key = responseSelectedKeyWritableEvent.selectionKey();
        InetAddress channelAddress = null;
        String messageAsJson = "";

        try(SocketChannel channel = (SocketChannel) key.channel()) {
            channelAddress = channel.socket().getInetAddress();
            Queue<IMessage> queue = messages.get(channelAddress);

            IMessage message = queue.poll();

            messageAsJson = message.toJSONString();
            byte[] messageByte = messageAsJson.getBytes();
            ByteBuffer buffer = ByteBuffer.wrap(messageByte);
            channel.write(buffer);

            if(!queue.isEmpty()) {
                dispatcher.publish(new OpenChannelToWriteEvent(channelAddress));
            }
            else {
                messages.remove(channelAddress);
            }
        } catch (IOException e) {
            System.err.println("sending to" + channelAddress + " failed. Error: " + e.getMessage());
        } catch (NullPointerException n) {
            System.err.println("message or queue is null");
        }
        finally {
            key.cancel();
        }
        DebugPrinter.debug("send message: " + messageAsJson);
    }

    private void handleSendMessageEvent(SendMessageEvent sendMessageEvent) {
        InetAddress gatewayAddress = sendMessageEvent.gatewayAddress();
        messages.putIfAbsent(gatewayAddress, new ArrayDeque<>());
        messages.get(gatewayAddress).add(sendMessageEvent.message());
        dispatcher.publish(new OpenChannelToWriteEvent(gatewayAddress));
    }

}

