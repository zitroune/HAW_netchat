package service;

import fachwert.events.IEvent;
import werkzeug.Dispatcher;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

public abstract class AService {
    private final Dispatcher dispatcher;
    private final BlockingQueue<IEvent> eventQueue = new LinkedBlockingQueue<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public AService(List<IEvent> events, Dispatcher dispatcher) {
        this.dispatcher = dispatcher;

        events.forEach(event -> dispatcher.getEvents().ofType(event.getClass()).subscribe(eventQueue::offer));
    }

    public void startListening() {
        executorService.submit(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Blockiert, bis ein Event verfügbar ist
                    IEvent event = eventQueue.take();
                    handleEvent(event);
                }
            } catch (InterruptedException e) {
                // Thread unterbrochen, beende die Verarbeitung
                Thread.currentThread().interrupt();
            }
        });
    }

    abstract void handleEvent(IEvent event);
}
