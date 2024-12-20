package fachwert.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fachwert.events.IEvent;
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
    public Long getMsgID() {
        return messageId != null ? messageId : -1L; // Standardwert bei null
    }
}
