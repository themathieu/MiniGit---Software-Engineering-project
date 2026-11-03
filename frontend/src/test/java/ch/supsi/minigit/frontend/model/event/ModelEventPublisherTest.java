package ch.supsi.minigit.frontend.model.event;

import ch.supsi.minigit.backend.application.OperationOutcome;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelEventPublisherTest {

    private static final RepositoryChangedEvent REPOSITORY_CREATED = new RepositoryChangedEvent(true, "main");

    @Test
    void aListenerReceivesTheEventsOfItsType() {
        ModelEventPublisher publisher = new ModelEventPublisher();
        List<RepositoryChangedEvent> received = new ArrayList<>();
        publisher.subscribe(RepositoryChangedEvent.class, received::add);

        publisher.publish(REPOSITORY_CREATED);

        assertEquals(List.of(REPOSITORY_CREATED), received);
    }

    @Test
    void aListenerDoesNotReceiveEventsOfAnotherType() {
        ModelEventPublisher publisher = new ModelEventPublisher();
        List<RepositoryChangedEvent> received = new ArrayList<>();
        publisher.subscribe(RepositoryChangedEvent.class, received::add);

        publisher.publish(new FilesChangedEvent(List.of("a.txt")));

        assertTrue(received.isEmpty());
    }

    @Test
    void allTheListenersOfATypeAreNotifiedInSubscriptionOrder() {
        ModelEventPublisher publisher = new ModelEventPublisher();
        List<String> calls = new ArrayList<>();
        publisher.subscribe(RepositoryChangedEvent.class, event -> calls.add("first"));
        publisher.subscribe(RepositoryChangedEvent.class, event -> calls.add("second"));

        publisher.publish(REPOSITORY_CREATED);

        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void publishingWithoutListenersDoesNothing() {
        ModelEventPublisher publisher = new ModelEventPublisher();

        assertDoesNotThrow(() -> publisher.publish(new OperationCompletedEvent(OperationOutcome.success("repository.created"))));
    }

    @Test
    void aListenerSubscribedWhilePublishingIsNotifiedFromTheNextEvent() {
        ModelEventPublisher publisher = new ModelEventPublisher();
        List<String> calls = new ArrayList<>();
        publisher.subscribe(RepositoryChangedEvent.class,
                event -> publisher.subscribe(RepositoryChangedEvent.class, later -> calls.add("late")));

        publisher.publish(REPOSITORY_CREATED);
        assertTrue(calls.isEmpty());

        publisher.publish(REPOSITORY_CREATED);
        assertEquals(List.of("late"), calls);
    }

    @Test
    void nullArgumentsAreRejected() {
        ModelEventPublisher publisher = new ModelEventPublisher();

        assertThrows(NullPointerException.class, () -> publisher.subscribe(null, event -> {}));
        assertThrows(NullPointerException.class, () -> publisher.subscribe(RepositoryChangedEvent.class, null));
        assertThrows(NullPointerException.class, () -> publisher.publish(null));
    }
}