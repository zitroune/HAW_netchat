package werkzeug;

import fachwert.events.DisconnectFromNetworkEvent;
import fachwert.events.DisconnectUserEvent;
import fachwert.events.ReceiveRoutingInformationEvent;

import java.net.InetAddress;
import java.util.concurrent.*;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static werkzeug.DebugPrinter.DebugCategory.ROUTING;

public class NeighbourWatchDog {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ConcurrentHashMap<InetAddress, ScheduledFuture<?>> neighborWatchdogs = new ConcurrentHashMap<>();
    private final long TIMEOUT = 5;
    private final Dispatcher dispatcher;

    public NeighbourWatchDog(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        dispatcher.getEvents()
                .ofType(ReceiveRoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationEvent);

        dispatcher.getEvents()
                .ofType(DisconnectFromNetworkEvent.class)
                .subscribe(this::handleDisconnectFromNetworkEvent);
    }

    private void handleDisconnectFromNetworkEvent(DisconnectFromNetworkEvent disconnectFromNetworkEvent) {
        stopWatchdog();
    }

    private void handleRoutingInformationEvent(ReceiveRoutingInformationEvent receiveRoutingInformationEvent) {
        neighborPingReceived(receiveRoutingInformationEvent.neighborAddress());
    }

    public void neighborPingReceived(InetAddress neighborAddress) {
        if (neighborWatchdogs.containsKey(neighborAddress)) {
            neighborWatchdogs.get(neighborAddress).cancel(false);
        }

        ScheduledFuture<?> task = scheduler.schedule(() -> {
            DebugPrinter.debug(ROUTING, "Watchdog triggered for neighbor: " + neighborAddress);
            sendNeighborLostEvent(neighborAddress);
        }, TIMEOUT, TimeUnit.SECONDS);

        neighborWatchdogs.put(neighborAddress, task);
    }

    private void sendNeighborLostEvent(InetAddress neighborAddress) {
        dispatcher.publish(new DisconnectUserEvent(neighborAddress));
    }

    public void stopWatchdog() {
        neighborWatchdogs.values().forEach(task -> task.cancel(false));
        neighborWatchdogs.clear();
       DebugPrinter.debug(ROUTING, "All Watchdogs were stopped.");
    }

}
