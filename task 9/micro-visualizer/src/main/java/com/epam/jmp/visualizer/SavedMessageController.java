package com.epam.jmp.visualizer;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SavedMessageController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SavedMessageController.class);

    private final SavedMessageRepository repository;
    private final Counter requestCounter;

    public SavedMessageController(SavedMessageRepository repository, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.requestCounter = Counter.builder("saved.messages.read")
                .description("Saved messages returned by the visualizer")
                .register(meterRegistry);
    }

    @GetMapping("/saved-messages")
    public List<SavedMessageResponse> getSavedMessages() {
        List<SavedMessageResponse> messages = repository.findAllByOrderByIdDesc().stream()
                .map(message -> new SavedMessageResponse(message.getId(), message.getUser(),
                        message.getMessage(), message.getCreatedAt()))
                .toList();
        requestCounter.increment();
        LOGGER.info("GET /saved-messages returned {} rows", messages.size());
        return messages;
    }
}
