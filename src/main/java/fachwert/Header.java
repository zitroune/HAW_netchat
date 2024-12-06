package fachwert;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import service.Serializer;

import java.util.Arrays;

@EqualsAndHashCode
public class Header implements IMessageHeader {
    @JsonIgnore
    public static final int HEADER_SIZE = 20;

    private final int MESSAGE_TYPE_START_INDEX = 0;
    private final int MESSAGE_TYPE_END_INDEX = 1;
    private final int TTL_START_INDEX = 1;
    private final int TTL_END_INDEX = 2;
    private final int SIZE_START_INDEX = 2;
    private final int SIZE_END_INDEX = 4;
    private final int SENDER_IP_START_INDEX = 4;
    private final int SENDER_IP_END_INDEX = 8;
    private final int DESTINATION_IP_START_INDEX = 8;
    private final int DESTINATION_IP_END_INDEX = 12;
    private final int SENDER_PORT_START_INDEX = 12;
    private final int SENDER_PORT_END_INDEX = 14;
    private final int DESTINATION_PORT_START_INDEX = 14;
    private final int DESTINATION_PORT_END_INDEX = 16;
    private final int CHECKSUM_START_INDEX = 16;
    private final int CHECKSUM_END_INDEX = 20;

    @Getter
    @Setter
    @JsonProperty("MSG_TYPE")
    private MessageType msgType;

    @Getter
    @Setter
    @JsonProperty("TTL")
    private short ttl;

    @Getter
    @Setter
    @JsonProperty("SIZE")
    private int size;

    @Getter
    @Setter
    @JsonProperty("SENDER_IP")
    private long senderIP;

    @Getter
    @Setter
    @JsonProperty("DESTINATION_IP")
    private long destinationIP;

    @Getter
    @Setter
    @JsonProperty("SENDER_PORT")
    private int senderPort;

    @Getter
    @Setter
    @JsonProperty("DESTINATION_PORT")
    private int destinationPort;

    @Getter
    @Setter
    @JsonProperty("CHECKSUM")
    private long checksum;//TODO Calculate checksum


    public Header(byte[] headerBytes) {
        if(!checkHeaderSize(headerBytes)) {
            throw new IllegalArgumentException("Invalid header size");
        }

        this.msgType = MessageType.fromByte(Serializer.bytesToByte(Arrays.copyOfRange(headerBytes, MESSAGE_TYPE_START_INDEX, MESSAGE_TYPE_END_INDEX)));
        this.ttl = Serializer.bytesToByte(Arrays.copyOfRange(headerBytes, TTL_START_INDEX, TTL_END_INDEX));
        this.size = Serializer.bytesToShort(Arrays.copyOfRange(headerBytes, SIZE_START_INDEX, SIZE_END_INDEX));
        this.senderIP = Serializer.intBytesToLong(Arrays.copyOfRange(headerBytes, SENDER_IP_START_INDEX, SENDER_IP_END_INDEX));
        this.destinationIP = Serializer.intBytesToLong(Arrays.copyOfRange(headerBytes, DESTINATION_IP_START_INDEX, DESTINATION_IP_END_INDEX));
        this.senderPort = Serializer.bytesToShort(Arrays.copyOfRange(headerBytes, SENDER_PORT_START_INDEX, SENDER_PORT_END_INDEX));
        this.destinationPort = Serializer.bytesToShort(Arrays.copyOfRange(headerBytes, DESTINATION_PORT_START_INDEX, DESTINATION_PORT_END_INDEX));
        this.checksum = Serializer.bytesToInt(Arrays.copyOfRange(headerBytes, CHECKSUM_START_INDEX, CHECKSUM_END_INDEX));
    }

    public Header(MessageType msgType, short ttl, int size, long senderIP, long destinationIP, int senderPort, int destinationPort, long checksum) {
        this.msgType = msgType;
        this.ttl = ttl;
        this.size = size;
        this.senderIP = senderIP;
        this.destinationIP = destinationIP;
        this.senderPort = senderPort;
        this.destinationPort = destinationPort;
        this.checksum = checksum;
    }

    private boolean checkHeaderSize(byte[] headerBytes) {
        return headerBytes.length == HEADER_SIZE;
    }

    @JsonIgnore
    public int getHeaderSize() {
        return HEADER_SIZE;
    }

    /**
     * Returns Message Header as JSON-String
     */
    @Override
    public String toJSONString() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize header to JSON: " + e.getMessage());
            return null;
        }
    }
}
