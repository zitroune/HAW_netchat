package fachwert.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fachwert.state.MsgState;
import lombok.*;
import werkzeug.InetAddressHelper;
import werkzeug.IpProvider;

import java.net.InetAddress;

import static fachwert.state.MsgState.UNUSED;

@Getter
@Setter
@EqualsAndHashCode
@ToString
public class Message implements IMessage {
    private static Long messageCount = 1L;

    @JsonIgnore
    private Long messageId;

    @JsonIgnore
    private MsgState msgState = UNUSED;

    @JsonProperty("HEADER")
    private Header header;

    @JsonProperty("BODY")
    private IPayload payload;

    @JsonCreator
    public Message() {
        messageId = messageCount++;
    }

    public Message(Header header, IPayload payload) {
        this.header = header;
        this.payload = payload;
        messageId = messageCount++;
    }

    @JsonIgnore
    public Long getID() {
        return messageId;
    }

    @JsonIgnore
    public MsgState getMsgState() {
        return msgState;
    }

    public static Message deserializeJson(String json) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(json);
        Header header = mapper.treeToValue(rootNode.get("HEADER"), Header.class);
        IPayload payload = switch (header.getMsgType()) {
            case MessageType.TEXT -> mapper.treeToValue(rootNode.get("BODY"), TextPayload.class);
            case MessageType.ROUTING_INFORMATION -> mapper.treeToValue(rootNode.get("BODY"), RoutingInformationPayload.class);
            case MessageType.ACKNOWLEDGE -> mapper.treeToValue(rootNode.get("BODY"), AcknowledgePayload.class);
            case MessageType.NOT_ACKNOWLEDGE -> mapper.treeToValue(rootNode.get("BODY"), NotAcknowledgePayload.class);
            default -> null;
        };
        return new Message(header, payload);
    }

    public static Message build(InetAddress destination, MessageType messageType, IPayload payload) {
        Header header;
        long destinationIP = InetAddressHelper.InetAddressToLong(destination);
        long ownIP = IpProvider.getIpAddress();

        header = new Header(messageType, (short) 16, 16, ownIP, destinationIP, 0);
        //long crc = ChecksumHelper.computeChecksum("ROUTING_INFORMATION");
        // TODO Checksum makes no fucking sense bro.

        return new Message(header, payload);
    }
}
