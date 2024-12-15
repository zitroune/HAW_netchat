package fachwert.message;

import service.JsonSerializable;

public interface IPayload extends JsonSerializable {
    static Class<? extends IPayload> getPayloadClass(MessageType type) {
        return switch (type) {
            case TEXT -> TextPayload.class;
            case ROUTING_INFORMATION -> RoutingInformationPayload.class;
            case ACKNOWLEDGE -> AcknowledgePayload.class;
            case NOT_ACKNOWLEDGE -> NotAcknowledgePayload.class;
            case UNKNOWN -> null;
        };
    };

    long getMsgID();
}
