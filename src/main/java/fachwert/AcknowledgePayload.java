package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AcknowledgePayload implements IPayload {
    @JsonProperty("MSG_ID")
    private Long messageId;
}
