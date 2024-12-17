package werkzeug;

import fachwert.IEvent;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class Dispatcher {
    private final Sinks.Many<IEvent> sink;
    private final Flux<IEvent> flux;

    public Dispatcher() {
        // Multicast erlaubt mehrere Subscriber
        this.sink = Sinks.many().multicast().onBackpressureBuffer();
        this.flux = sink.asFlux();
        System.out.println("Dispatcher bean initialized");
    }

    public void publish(IEvent event) {
        sink.tryEmitNext(event);
    }

    public Flux<IEvent> getEvents() {
        return flux;
    }

}