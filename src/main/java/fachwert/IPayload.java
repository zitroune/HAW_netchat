package fachwert;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import service.JsonSerializable;

public interface IPayload extends JsonSerializable {
}
