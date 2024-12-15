package fachwert;

import fachwert.message.RoutingInformationPayload;

public record ReceiveRoutingInformationEvent(RoutingInformationPayload routePayload) implements IEvent {
}


