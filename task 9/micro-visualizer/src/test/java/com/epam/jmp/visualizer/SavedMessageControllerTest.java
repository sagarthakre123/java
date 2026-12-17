package com.epam.jmp.visualizer;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SavedMessageControllerTest {
    @Test
    void returnsSavedMessagesFromRepository() {
        SavedMessageRepository repository = mock(SavedMessageRepository.class);
        SavedMessage saved = org.mockito.Mockito.mock(SavedMessage.class);
        when(saved.getId()).thenReturn(1L);
        when(saved.getUser()).thenReturn("Ada");
        when(saved.getMessage()).thenReturn("Hello");
        when(saved.getCreatedAt()).thenReturn(Instant.EPOCH);
        when(repository.findAllByOrderByIdDesc()).thenReturn(List.of(saved));
        SavedMessageController controller = new SavedMessageController(repository, new SimpleMeterRegistry());

        List<SavedMessageResponse> response = controller.getSavedMessages();

        assertEquals(List.of(new SavedMessageResponse(1L, "Ada", "Hello", Instant.EPOCH)), response);
    }
}
