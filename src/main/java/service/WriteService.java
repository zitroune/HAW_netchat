package service;

import fachwert.events.*;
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

public class WriteService extends AService {
    private final Dispatcher dispatcher;
    private final Map<InetAddress, Queue<IMessage>> messages;

    public WriteService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.messages = new ConcurrentHashMap<>();

        dispatcher.getEvents()
                .ofType(SendMessageEvent.class)
                .subscribe(eventQueue::offer);

        dispatcher.getEvents()
                .ofType(ResponseSelectedKeyWritableEvent.class)
                .subscribe(eventQueue::offer);
    }

    @Override
    void handleEvent(IEvent event) {
        try {
            switch (event) {
                case SendMessageEvent sendMessageEvent -> handleSendMessageEvent(sendMessageEvent);
                case ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent -> ResponseSelectedKeyWritableEvent(responseSelectedKeyWritableEvent);
                default -> DebugPrinter.debug("Unhandled event type: " + event.getClass().getSimpleName());
            }
        } catch (Exception e) {
            DebugPrinter.debug("Error processing event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void ResponseSelectedKeyWritableEvent(ResponseSelectedKeyWritableEvent responseSelectedKeyWritableEvent) {
        SelectionKey key = responseSelectedKeyWritableEvent.selectionKey();
        SocketChannel channel = (SocketChannel) key.channel();
        InetAddress channelAddress = channel.socket().getInetAddress();
        //Queue<IMessage> queue = messages.get(channelAddress);

        synchronized (messages) {
            Queue<IMessage> queue = messages.get(channelAddress);
            IMessage message;
            if (queue == null) {
                System.err.println("No message queue found for " + channelAddress);
                return;
            }
            message = queue.poll();
            if(message == null) {
                System.err.println("No message found for " + channelAddress);
                return;
            }

            String messageAsJson = message.toJSONString();
            byte[] messageByte = messageAsJson.getBytes();
            ByteBuffer buffer = ByteBuffer.wrap(messageByte);

            try(channel) {
                channel.write(buffer);
            } catch (IOException e) {
                System.err.println("sending to" + channelAddress + " failed. Error: " + e.getMessage());
            }
            finally {
                key.cancel();
            }
            DebugPrinter.debug("send message: " + messageAsJson);

            if(!queue.isEmpty()) {
                dispatcher.publish(new OpenChannelToWriteEvent(channelAddress));
            }
            else {
                messages.remove(channelAddress);
            }
        }


    }

    private void handleSendMessageEvent(SendMessageEvent sendMessageEvent) {
        InetAddress gatewayAddress = sendMessageEvent.gatewayAddress();
        messages.putIfAbsent(gatewayAddress, new ArrayDeque<>());
        messages.get(gatewayAddress).add(sendMessageEvent.message());
        dispatcher.publish(new OpenChannelToWriteEvent(gatewayAddress));
    }


}
