package werkzeug;

import fachwert.events.IEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static werkzeug.DebugPrinter.DebugCategory.ERROR;

public class Dispatcher {
    private final Sinks.Many<IEvent> sink;
    private final Flux<IEvent> flux;
    private final ExecutorService executorService;

    public Dispatcher() {
        // Begrenzter Backpressure-Puffer
        this.sink = Sinks.many().multicast().onBackpressureBuffer(1000);
        this.flux = sink.asFlux();
        this.executorService = Executors.newFixedThreadPool(10); // Asynchrones Event-Handling
    }

    public synchronized void publish(IEvent event) {
        Sinks.EmitResult result = sink.tryEmitNext(event);
        if (result.isFailure()) {
            DebugPrinter.debug(ERROR, "Error emitting event: " + result.name() + " from " + event.getClass().getName());
        }
//        else {
//            System.out.println("emitting event: " + result.name() + " from " + event.getClass().getName());
//        }
    }

    public Flux<IEvent> getEvents() {
        return flux;
    }

    public void handleEvents() {
        flux.subscribe(event -> executorService.submit(() -> processEvent(event)));
    }

    private void processEvent(IEvent event) {
        // Event-Verarbeitung
        System.out.println("Processing event: " + event.getClass().getSimpleName());
    }
}