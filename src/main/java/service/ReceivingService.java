package service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.*;
import fachwert.message.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import werkzeug.DebugPrinter;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
@EnableAsync
public class ReceivingService {
    private static final int BUFFER_SIZE = 4096;
    private static final int INVALID_MESSAGE_FORMAT_ERROR = 3;
    private static final int TTL_EXPIRED_ERROR = 1;

    private final Dispatcher dispatcher;
    private final BlockingQueue<ReadableSelectedKeyEvent> eventQueue = new LinkedBlockingQueue<>();

    public ReceivingService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        // Events werden in die Queue eingefügt
        dispatcher.getEvents()
                .ofType(ReadableSelectedKeyEvent.class)
                .subscribe(eventQueue::offer);
    }

    @Async
    public void startListening() {
        while (true) {
            try {
                // Blockiert, bis ein Event verfügbar ist
                ReadableSelectedKeyEvent event = eventQueue.take();
                processEvent(event);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Thread wurde unterbrochen: " + e.getMessage());
                break;
            }
        }
    }

    private void processEvent(ReadableSelectedKeyEvent event) {
        SelectionKey key = event.key();
        SocketChannel socketChannel = (SocketChannel) key.channel();

        try (socketChannel) {
            String jsonString = readChannel(socketChannel);
            DebugPrinter.debug("Received message: " + jsonString);
            Message message = parseMessage(jsonString);
            handleMessage(socketChannel.socket().getInetAddress(), message);
        } catch (Exception e) {
            // TODO  wirf jetzt einen null Error
            //System.err.println("Fehler beim Lesen aus dem SocketChannel: " + e.getMessage());
        } finally {
            key.cancel();
        }
    }
    private static String readChannel(SocketChannel socketChannel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        StringBuilder jsonBuilder = new StringBuilder();

        while (socketChannel.read(buffer) > 0) {
            buffer.flip();
            jsonBuilder.append(StandardCharsets.UTF_8.decode(buffer).toString());
            buffer.clear();
        }
        return jsonBuilder.toString();
    }

    private static Message parseMessage(String jsonString) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);

            JsonNode headerNode = rootNode.path("HEADER");
            Header header = null;
            if (!headerNode.isMissingNode()) {
                header = objectMapper.treeToValue(headerNode, Header.class);
            }

            if (header == null) {
                return null;
            }

            JsonNode bodyNode = rootNode.path("BODY");
            IPayload payload = null;
            if (!bodyNode.isMissingNode()) {
                payload = objectMapper.treeToValue(bodyNode, IPayload.getPayloadClass(header.getMsgType()));
            }

            return new Message(header, payload);
        } catch (Exception e) {
            System.err.println("Fehler beim Parsing des JSON: " + e.getMessage());
            return null;
        }
    }

    public void handleMessage(InetAddress senderAddress, Message message) {
        DebugPrinter.debug("ReceivingService: entered handleMessage");
        if (message == null) {
            IEvent sendNotAckMessageEvent = createSendNotAckMessageEvent(senderAddress, INVALID_MESSAGE_FORMAT_ERROR, null);
            dispatcher.publish(sendNotAckMessageEvent);
            return;
        }
        //TODO check Message on errors

        long destinationAddress = message.getHeader().getDestinationIP();
        if (!isMessageForUs(destinationAddress)) {
            forwardMessage(message, destinationAddress);
            return;
        }

        MessageType messageType = message.getHeader().getMsgType();
        IEvent receivedMessageEvent = createReceivedMessageEvent(senderAddress, message);
        DebugPrinter.debug("Received Message for us");
        dispatcher.publish(receivedMessageEvent);
        if (messageType == MessageType.TEXT) {
            long sourceAddress = message.getHeader().getSenderIP();
            IEvent sendAckMessageEvent = createSendAckMessageEvent(message, sourceAddress);
            dispatcher.publish(sendAckMessageEvent);
        }
    }

    private IEvent createReceivedMessageEvent(InetAddress senderAddress, Message message) {
        return switch (message.getHeader().getMsgType()) {
            case TEXT -> new ReceiveTextEvent(message);
            case ACKNOWLEDGE -> new ReceiveAcknowledgeEvent(message);
            case NOT_ACKNOWLEDGE -> new ReceiveNotAcknowledgeEvent(message);
            case ROUTING_INFORMATION -> new ReceiveRoutingInformationEvent(senderAddress, (RoutingInformationPayload) message.getPayload());
            default -> null;
        };

    }

    private void forwardMessage(Message message, long destinationAddress) {
        int ttl = message.getHeader().getTtl() - 1;
        if (ttl <= 0) {
            createSendNotAckMessageEvent(InetAddressHelper.longToInetAddress(destinationAddress), TTL_EXPIRED_ERROR, message);
            return;
        }
        message.getHeader().setTtl((short) ttl);
        IEvent messageForwardingEvent = createMessageForwardingEvent(message, destinationAddress);
        dispatcher.publish(messageForwardingEvent);
    }

    private IEvent createSendNotAckMessageEvent(InetAddress neighbour, int errorCode, Message message) {
        MessageType type = MessageType.NOT_ACKNOWLEDGE;
        NotAcknowledgePayload notAcknowledgePayload = new NotAcknowledgePayload();
        notAcknowledgePayload.setErrorCode(errorCode);
        InetAddress destinationAddress = neighbour;

        if(message != null) {
            destinationAddress = InetAddressHelper.longToInetAddress(message.getHeader().getDestinationIP());
        }
        Message notAckMessage = Message.build(destinationAddress, type, notAcknowledgePayload);
        return new RequestSendMessageEvent(notAckMessage, destinationAddress);
    }

    private IEvent createMessageForwardingEvent(Message message, long destinationAddress) {
        return new RequestSendMessageEvent(message, InetAddressHelper.longToInetAddress(destinationAddress));
    }


    private static boolean isMessageForUs(long destinationAddress) {
        return destinationAddress == IpProvider.getIpAddress();
    }

    private IEvent createSendAckMessageEvent(Message message, long sourceAddress) {
        InetAddress destinationAddressInet = InetAddressHelper.longToInetAddress(sourceAddress);
        AcknowledgePayload payload = new AcknowledgePayload(message.getPayload().getMsgID());
        Message ackMessage = Message.build(destinationAddressInet, MessageType.ACKNOWLEDGE, payload);
        return new RequestSendMessageEvent(ackMessage, destinationAddressInet);
    }
}
