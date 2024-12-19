package fachwert.events;

import fachwert.message.RoutingInformationPayload;

import java.net.InetAddress;

public record ReceiveRoutingInformationEvent(long neighborAddress, RoutingInformationPayload routePayload) implements IEvent {
}


