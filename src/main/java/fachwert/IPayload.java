package fachwert;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import service.JsonSerializable;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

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
