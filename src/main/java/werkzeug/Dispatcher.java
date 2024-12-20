package werkzeug;

import fachwert.events.IEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;


public class Dispatcher {
    private final Sinks.Many<IEvent> sink;
    private final Flux<IEvent> flux;

    public Dispatcher() {
        // Multicast erlaubt mehrere Subscriber
        this.sink = Sinks.many().multicast().onBackpressureBuffer();
        this.flux = sink.asFlux();
    }



    public void publish(IEvent event) {
        Sinks.EmitResult result = sink.tryEmitNext(event);
        if (result.isFailure()) {
            System.err.println("Error emitting event: " + result.name() + " from " + event.getClass().getName());
        } else {
            System.out.println("emitting event: " + result.name() + " from " + event.getClass().getName());
        }
    }

    public Flux<IEvent> getEvents() {
        return flux;
    }

}