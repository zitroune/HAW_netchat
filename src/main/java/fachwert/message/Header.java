package fachwert.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Header implements IMessageHeader {
    @JsonProperty("MSG_TYPE")
    private MessageType msgType;

    @JsonProperty("TTL")
    private short ttl;

    @JsonProperty("SIZE")
    private int size;

    @JsonProperty("SENDER_IP")
    private long senderIP;

    @JsonProperty("DESTINATION_IP")
    private long destinationIP;

    @JsonProperty("CHECKSUM")
    private long checksum;//TODO Calculate checksum

    public Header(){
        this(MessageType.UNKNOWN, (short) 0, 0, 0L, 0L, 0L);
    }

    public Header(MessageType msgType, short ttl, int size, long senderIP, long destinationIP, long checksum) {
        this.msgType = msgType;
        this.ttl = ttl;
        this.size = size;
        this.senderIP = senderIP;
        this.destinationIP = destinationIP;
        this.checksum = checksum;
    }
}
