package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NotAcknowledgeEvent implements IEvent, IPayload {
    @JsonProperty("MSG_ID")
    private Long messageId;

    @JsonProperty("ERROR_CODE")
    private Integer errorCode;
}