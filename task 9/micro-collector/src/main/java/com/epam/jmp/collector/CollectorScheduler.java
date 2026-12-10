package com.epam.jmp.collector;

import io.micrometer.core.instrument.Counter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

@Component
public class CollectorScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(CollectorScheduler.class);

    private final RecipientClient recipientClient;
    private final SavedMessageRepository repository;
    private final Counter persistedCounter;

    public CollectorScheduler(RecipientClient recipientClient,
                              SavedMessageRepository repository,
                              io.micrometer.core.instrument.MeterRegistry meterRegistry) {
        this.recipientClient = recipientClient;
        this.repository = repository;
        this.persistedCounter = Counter.builder("notifications.persisted")
                .description("Notifications persisted by the collector")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelayString = "${app.collector.poll-interval-ms:10000}")
    @Transactional
    public void collectOne() {
        LOGGER.info("Collector scheduler polling the recipient.");
        try {
            recipientClient.getNextMessage().ifPresent(notification -> {
                repository.save(new SavedMessage(notification.user(), notification.message(),
                        notification.receivedAt()));
                persistedCounter.increment();
                LOGGER.info("Persisted one notification for user {}", notification.user());
            });
        } catch (RestClientException exception) {
            LOGGER.error("Could not retrieve a notification from the recipient.", exception);
        }
    }
}
