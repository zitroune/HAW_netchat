package fachwert.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fachwert.message.IPayload;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcknowledgePayload implements IPayload {
    @JsonProperty("MSG_ID")
    private Long messageId;

    @Override
    @JsonIgnore
    public Long getMsgID() {
        return messageId != null ? messageId : -1L; // Standardwert bei null
    }
}
