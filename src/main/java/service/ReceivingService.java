package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.*;
import werkzeug.Dispatcher;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.io.DataInput;
import java.io.IOException;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

public class ReceivingService implements IReceivingService {
    private static final int BUFFER_SIZE = 1024;

    private final Dispatcher dispatcher;
    public ReceivingService(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(ReadableSelectedKeyEvent.class)
                .subscribe(this::handleReadableSelectedKeyEvent);
    }

    private void handleReadableSelectedKeyEvent(ReadableSelectedKeyEvent readableSelectedKeyEvent) {
        SelectionKey key = readableSelectedKeyEvent.key();
        SocketChannel socketChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        StringBuilder jsonBuilder = new StringBuilder();
        Message message = null;

        try {
            while (socketChannel.read(buffer) > 0) {
                buffer.flip();
                while (buffer.hasRemaining()) {
                    jsonBuilder.append((char) buffer.get());
                }
                buffer.clear();
            }

            String jsonString = jsonBuilder.toString();
            message = parseMessage(jsonString);
        } catch (IOException e) {
            System.err.println("Fehler beim Lesen aus dem SocketChannel: " + e.getMessage());
            //TODO Channel dann schliessen weil Kommunikation nicht gegeben?
            return;
        }
        System.out.println("received message: " + message.toJSONString());
        handleMessage(message);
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

    @Override
    public void handleMessage(Message message) {
        if (message == null) {
            //TODO send Notack Message
        }

        // TODO 1. Determine Destination for Message
        // TODO 2. Dispatch Message accordingly
        long destinationAddress = message.getHeader().getDestinationIP();
        if (destinationAddress == IpProvider.getIpAddress()) {
            // Nachricht ist für uns
            switch (message.getHeader().getMsgType()) {
                case TEXT -> dispatcher.publish(new ReceiveTextEvent(message));
                case ACKNOWLEDGE -> dispatcher.publish(new ReceiveAcknowledgeEvent(message));
                case NOT_ACKNOWLEDGE -> dispatcher.publish(new ReceiveNotAcknowledgeEvent(message));
                case ROUTING_INFORMATION -> dispatcher.publish(new RoutingInformationEvent((RoutingInformationPayload) message.getPayload()));
            }
            //TODO send ACK Message
        } else {
            try {
                dispatcher.publish(new MessageForwardingEvent(InetAddressHelper.longToInetAddress(destinationAddress), message));
            } catch (UnknownHostException e) {
                System.err.println("destination Address: " + destinationAddress + " is invalid: " + e.getMessage());
            }
        }
    }
}
