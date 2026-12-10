package com.epam.jmp.collector;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CollectorSchedulerTest {
    @Test
    void savesAtMostOneMessagePerPoll() {
        RecipientClient client = mock(RecipientClient.class);
        SavedMessageRepository repository = mock(SavedMessageRepository.class);
        NotificationMessage notification = new NotificationMessage("Ada", "Hello", Instant.now());
        when(client.getNextMessage()).thenReturn(Optional.of(notification));
        CollectorScheduler scheduler = new CollectorScheduler(client, repository, new SimpleMeterRegistry());

        scheduler.collectOne();

        verify(repository).save(org.mockito.ArgumentMatchers.argThat(saved ->
                saved.getUser().equals("Ada") && saved.getMessage().equals("Hello")));
    }

    @Test
    void leavesDatabaseUntouchedWhenRecipientHasNoMessage() {
        RecipientClient client = mock(RecipientClient.class);
        SavedMessageRepository repository = mock(SavedMessageRepository.class);
        when(client.getNextMessage()).thenReturn(Optional.empty());
        CollectorScheduler scheduler = new CollectorScheduler(client, repository, new SimpleMeterRegistry());

        scheduler.collectOne();

        org.mockito.Mockito.verifyNoInteractions(repository);
    }
}
