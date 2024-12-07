package fachwert;

import service.JsonSerializable;

public interface IMessageHeader extends JsonSerializable {
    int getHeaderSize();
}
