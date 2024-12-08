package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TextPayload implements IEvent, IPayload {
    @JsonProperty("TEXT")
    private String text;

    @JsonProperty("MSG_ID")
    private Long messageId;

}
