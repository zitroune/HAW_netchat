package fachwert.message;

import service.JsonSerializable;
public interface IMessage extends JsonSerializable {
    IPayload getPayload();
    IMessageHeader getHeader();
}
