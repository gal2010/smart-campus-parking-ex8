package il.ac.braude.parking.server.domain.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete GoF Observer: records formatted domain events for auditing or analytics.
 */
public class AuditSpotObserver implements SpotEventListener {

    private final List<String> entries = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void onSpotEvent(SpotEvent event) {
        // TODO 6b: Format and append: event.eventType() + ":" + event.spot().spotId() + ":" + event.actorId()
        throw new UnsupportedOperationException("TODO 6b: AuditSpotObserver.onSpotEvent() is not implemented yet");
    }

    public List<String> getEntries() {
        synchronized (entries) {
            return List.copyOf(entries);
        }
    }
}
