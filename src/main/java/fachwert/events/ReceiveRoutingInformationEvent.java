package fachwert.events;

import fachwert.message.RoutingInformationPayload;

import java.net.InetAddress;

public record ReceiveRoutingInformationEvent(InetAddress neighborAddress, RoutingInformationPayload routePayload) implements IEvent {
}


