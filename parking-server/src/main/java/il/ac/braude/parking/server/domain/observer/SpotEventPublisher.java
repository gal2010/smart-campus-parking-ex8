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
        // TODO 6a: Notify every registered SpotEventListener with the given event.
        // Note: CopyOnWriteArrayList allows safe concurrent iteration during notifications.
        throw new UnsupportedOperationException("TODO 6a: SpotEventPublisher.publish() is not implemented yet");
    }

    public int getListenerCount() {
        return listeners.size();
    }
}
