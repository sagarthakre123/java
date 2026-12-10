package com.epam.jmp.recipient;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MessageController.class);

    private final InboxRepository inboxRepository;
    private final Counter readCounter;

    public MessageController(InboxRepository inboxRepository, MeterRegistry meterRegistry) {
        this.inboxRepository = inboxRepository;
        this.readCounter = Counter.builder("notifications.recipient.read")
                .description("Notifications returned by the recipient endpoint")
                .register(meterRegistry);
    }

    @GetMapping("/message")
    public ResponseEntity<NotificationMessage> getMessage() {
        var message = inboxRepository.takeOne();
        LOGGER.info("GET /message completed; message available: {}", message.isPresent());
        if (message.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        readCounter.increment();
        return ResponseEntity.ok(message.get());
    }
}
