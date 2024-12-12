package werkzeug;

import fachwert.*;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NeighbourWatchDog {
    private final Dispatcher dispatcher;


    public NeighbourWatchDog(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;


        dispatcher.getEvents()
                .ofType(ReceiveRoutingInformationEvent.class)
                .subscribe(this::handleRoutingInformationEvent);


    }

    private void handleRoutingInformationEvent(ReceiveRoutingInformationEvent receiveRoutingInformationEvent) {

    }
}
