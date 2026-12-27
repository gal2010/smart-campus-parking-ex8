package il.ac.braude.parking.server.domain.observer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * GoF Observer Pattern: thread-safe subject that manages listeners and publishes SpotEvents.
 */
public class SpotEventPublisher {

    private final List<SpotEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(SpotEventListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener must not be null"));
    }

    public void unsubscribe(SpotEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(SpotEvent event) {
        // Station 5 (TODO 6a): notify every subscriber. CopyOnWriteArrayList iterates over a snapshot,
        // so listeners may (un)subscribe concurrently without ConcurrentModificationException.
        Objects.requireNonNull(event, "event must not be null");
        for (SpotEventListener listener : listeners) {
            listener.onSpotEvent(event);
        }
    }

    public int getListenerCount() {
        return listeners.size();
    }
}
