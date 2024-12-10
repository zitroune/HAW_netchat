package fachwert;

import entity.Route;

import java.net.InetAddress;
import java.util.List;

public record SendRoutingInformationEvent(String messageJson) implements IEvent {
}
