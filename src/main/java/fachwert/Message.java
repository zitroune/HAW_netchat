package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;

import java.util.Arrays;

@Getter
@Setter
@EqualsAndHashCode
@ToString
abstract class Message implements IMessage {
    private static Long messageCount = 1L;
    private Long messageId;

    @JsonProperty("HEADER")
    private Header header;

    @JsonProperty("BODY")
    private String payloadAsJson;

    public Message() {

    }

    public Message(Header header, String payloadAsJson) {
        this.header = header;
        this.payloadAsJson = payloadAsJson;
        messageId = messageCount++;
    }

    public Message(byte[] byteStream) {
        if (byteStream.length < Header.HEADER_SIZE) {
            throw new IllegalArgumentException("byte stream to short");
        }

        this.header = new Header(Arrays.copyOfRange(byteStream, 0, Header.HEADER_SIZE));
        this.payloadAsJson = new String(Arrays.copyOfRange(byteStream, Header.HEADER_SIZE, byteStream.length));
    }

    public Long getID() {
        return messageId;
    }
}
