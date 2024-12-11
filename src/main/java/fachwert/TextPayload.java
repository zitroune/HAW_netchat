package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TextPayload implements IEvent, IPayload {
    @JsonProperty("TEXT")
    private String text;

    @JsonProperty("MSG_ID")
    private Long messageId;

    /**
     * @return
     */
    @Override
    public long getMsgID() {
        return messageId;
    }
}
