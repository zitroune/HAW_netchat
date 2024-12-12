package fachwert;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextPayload implements IEvent, IPayload {
    @JsonProperty("MSG_ID")
    private Long messageId;

    @JsonProperty("TEXT")
    private String text;


    /**
     * @return
     */
    @JsonIgnore
    @Override
    public long getMsgID() {
        return messageId;
    }
}
