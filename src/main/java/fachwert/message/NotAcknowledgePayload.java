package fachwert.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fachwert.message.IPayload;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NotAcknowledgePayload implements IPayload {

    @JsonProperty("MSG_ID")
    private Long messageId;

    @JsonProperty("ERROR_CODE")
    private Integer errorCode;

    /**
     * @return
     */
    @Override
    @JsonIgnore
    public Long getMsgID() {
        return messageId != null ? messageId : -1L; // Standardwert bei null
    }

    @JsonIgnore
    public Integer getErrorCode() {
        return errorCode; // Standardwert bei null
    }
}
