package com.epam.jmp.recipient;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessageControllerTest {
    @Test
    void returnsAndConsumesOneInboxMessage() {
        InboxRepository repository = mock(InboxRepository.class);
        NotificationMessage notification = new NotificationMessage("Ada", "Hello", Instant.EPOCH);
        when(repository.takeOne()).thenReturn(Optional.of(notification));
        MessageController controller = new MessageController(repository, new SimpleMeterRegistry());

        var response = controller.getMessage();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(notification, response.getBody());
    }

    @Test
    void returnsNoContentWhenInboxIsEmpty() {
        InboxRepository repository = mock(InboxRepository.class);
        when(repository.takeOne()).thenReturn(Optional.empty());
        MessageController controller = new MessageController(repository, new SimpleMeterRegistry());

        assertEquals(204, controller.getMessage().getStatusCode().value());
    }
}
