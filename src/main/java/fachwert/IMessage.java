package fachwert;

import service.JsonSerializable;

public interface IMessage extends JsonSerializable {
    Long getID();
    IPayload getPayload();
    IMessageHeader getHeader();
}
