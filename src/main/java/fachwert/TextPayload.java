package fachwert;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TextPayload implements IPayload {
    @JsonProperty("MSG_ID")
    private Long messageId;

    @JsonProperty("TEXT")
    private String text;
}
