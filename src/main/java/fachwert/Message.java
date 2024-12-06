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
public class Message implements IMessage {
    private static Long messageCount = 1L;
    private Long messageId;

    @JsonProperty("HEADER")
    private Header header;

    @JsonProperty("BODY")
    private String payload;

    public Message(Header header, String payload) {
        this.header = header;
        this.payload = payload;
        messageId = messageCount++;
    }

    public Message(byte[] byteStream) {
        if (byteStream.length < Header.HEADER_SIZE) {
            throw new IllegalArgumentException("byte stream to short");
        }

        this.header = new Header(Arrays.copyOfRange(byteStream, 0, Header.HEADER_SIZE));
        this.payload = new String(Arrays.copyOfRange(byteStream, Header.HEADER_SIZE, byteStream.length));
    }


    public String toJSONString() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize Message to JSON: " + e.getMessage());
            return null;
        }
    }

    public Long getID() {
        return messageId;
    }
}
