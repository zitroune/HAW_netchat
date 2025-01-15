package service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.events.*;
import fachwert.message.*;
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
import java.util.Objects;

import static fachwert.message.MessageType.NOT_ACKNOWLEDGE;
import static fachwert.message.MessageType.TEXT;
import static werkzeug.DebugPrinter.DebugCategory.*;

public class ReceivingService {
    private static final int BUFFER_SIZE = 4096;
    private static final int MESSAGE_SIZE = 1024 * 1024;
    private final Dispatcher dispatcher;

    public ReceivingService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(ReadableSelectedKeyEvent.class)
                .subscribe(this::handleReadableSelectedKeyEvent);

    }

    public void handleReadableSelectedKeyEvent(ReadableSelectedKeyEvent readableSelectedKeyEvent) {
        SelectionKey key = readableSelectedKeyEvent.key();
        SocketChannel socketChannel = (SocketChannel) key.channel();
        Message message = null;
        String jsonString = "";

        jsonString = readJsonString(socketChannel, key);
        if (jsonString == null) {
            return;
        }

        message = parseMessage(jsonString);
        handleMessage(socketChannel.socket().getInetAddress(), message);
    }

    private static String readJsonString(SocketChannel socketChannel, SelectionKey key) {
        String jsonString;
        try(socketChannel) {
            jsonString = readChannel(socketChannel);
            DebugPrinter.debug(NETWORK, "received message: " + jsonString);
        } catch (IOException e) {
            DebugPrinter.debug(ERROR, "Fehler beim Lesen aus dem SocketChannel: " + e.getMessage());
            return null;
        }
        finally {
            key.cancel();
        }
        return jsonString;
    }

    private static String readChannel(SocketChannel socketChannel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        StringBuilder jsonBuilder = new StringBuilder();

        while (socketChannel != null && socketChannel.read(buffer) > 0) {
            buffer.flip();
            jsonBuilder.append(StandardCharsets.UTF_8.decode(buffer).toString());
            buffer.clear();


            if (jsonBuilder.length() > MESSAGE_SIZE) {
                throw new IOException("Message exceeded max message length: " + MESSAGE_SIZE);
            }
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
            DebugPrinter.debug(ERROR, "Fehler beim Parsing des JSON: " + e.getMessage());
            return null;
        }
    }

    public void handleMessage(InetAddress senderAddress, Message message) {
        if (message == null) {
          IEvent sendNotAckMessageEvent = createSendNotAckMessageEvent(senderAddress, NotAcknowledgeErrorCodes.INVALID_MESSAGE_FORMAT_ERROR.ordinal(), null);
          dispatcher.publish(sendNotAckMessageEvent);
          return;
        }

        long destinationAddress = message.getHeader().getDestinationIP();
        if (!isMessageForUs(destinationAddress)) {
            forwardMessage(message, destinationAddress);
            return;
        }

        // TODO check CRC only on Text Messages
        if (message.getHeader().getMsgType().equals(TEXT)) {
            if(!message.checkCRC()) {
                IEvent sendNotAckMessageEvent = createSendNotAckMessageEvent(senderAddress, NotAcknowledgeErrorCodes.CRC_INVALID_ERROR.ordinal(), message);
                dispatcher.publish(sendNotAckMessageEvent);
                return;
            }
        }

        MessageType messageType = message.getHeader().getMsgType();
        IEvent receivedMessageEvent = createReceivedMessageEvent(senderAddress, message);
        writeReceiveDebug(message);

        dispatcher.publish(receivedMessageEvent);
        if (messageType == TEXT) {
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

    private void writeReceiveDebug(Message message) {
        if (message.getHeader().getMsgType() == MessageType.TEXT) {
            DebugPrinter.debug(MESSAGE, "TextMessage received from " +
                    Objects.requireNonNull(InetAddressHelper.longToInetAddress(message.getHeader().getSenderIP())).getHostAddress() +
                    "; message: " + message.getPayload().toString());
        } else if (message.getHeader().getMsgType() == MessageType.ACKNOWLEDGE) {
            DebugPrinter.debug(ACKNOWLEDGE, "Acknowledge received from " +
                    Objects.requireNonNull(InetAddressHelper.longToInetAddress(message.getHeader().getSenderIP())).getHostAddress());
        } else if (message.getHeader().getMsgType() == MessageType.NOT_ACKNOWLEDGE) {
            DebugPrinter.debug(ACKNOWLEDGE, "NotAcknowledge received from " +
                    Objects.requireNonNull(InetAddressHelper.longToInetAddress(message.getHeader().getSenderIP())).getHostAddress());
        }
    }

    private void forwardMessage(Message message, long destinationAddress) {
        int ttl = message.getHeader().getTtl() - 1;
        if (ttl <= 0) {
            createSendNotAckMessageEvent(InetAddressHelper.longToInetAddress(destinationAddress), NotAcknowledgeErrorCodes.TTL_EXPIRED_ERROR.ordinal(), message);
            return;
        }
        message.getHeader().setTtl((short) ttl);
        IEvent messageForwardingEvent = createMessageForwardingEvent(message, destinationAddress);
        DebugPrinter.debug(FORWARDING,"received forwardingMessage: " + message.getPayload().toString());
        dispatcher.publish(messageForwardingEvent);
    }

    private IEvent createSendNotAckMessageEvent(InetAddress neighbour, int errorCode, Message message) {
        MessageType type = NOT_ACKNOWLEDGE;
        NotAcknowledgePayload notAcknowledgePayload = new NotAcknowledgePayload();
        notAcknowledgePayload.setErrorCode(errorCode);
        DebugPrinter.debug(ACKNOWLEDGE,"creating Nack with error code: " + notAcknowledgePayload.getErrorCode());
        InetAddress destinationAddress = neighbour;

        if(message != null) {
            destinationAddress = InetAddressHelper.longToInetAddress(message.getHeader().getSenderIP());
            if (message.getHeader().getMsgType() != MessageType.ROUTING_INFORMATION) {
                notAcknowledgePayload.setMessageId(message.getPayload().getMsgID());
            }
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
        DebugPrinter.debug(ACKNOWLEDGE,"creating AckMessage");
        return new RequestSendMessageEvent(ackMessage, destinationAddressInet);
    }
}