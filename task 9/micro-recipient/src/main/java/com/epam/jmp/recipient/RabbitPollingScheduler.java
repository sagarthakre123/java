package com.epam.jmp.recipient;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RabbitPollingScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitPollingScheduler.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final InboxRepository inboxRepository;
    private final String queueName;
    private final AtomicLong messagesReceived = new AtomicLong();

    public RabbitPollingScheduler(RabbitTemplate rabbitTemplate,
                                  ObjectMapper objectMapper,
                                  InboxRepository inboxRepository,
                                  MeterRegistry meterRegistry,
                                  @Value("${app.queue.name:notifications}") String queueName) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.inboxRepository = inboxRepository;
        this.queueName = queueName;
        Gauge.builder("notifications.recipient.received", messagesReceived, AtomicLong::doubleValue)
                .description("Total notifications transferred from RabbitMQ")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelayString = "${app.scheduler.poll-interval-ms:2000}")
    public void pollQueue() {
        Object payload = rabbitTemplate.receiveAndConvert(queueName);
        if (payload == null) {
            LOGGER.debug("RabbitMQ poll completed; queue {} is empty.", queueName);
            return;
        }
        if (!(payload instanceof String json)) {
            LOGGER.error("Discarding notification with unexpected RabbitMQ payload type {}.",
                    payload.getClass().getName());
            return;
        }
        try {
            NotificationRequest notification = objectMapper.readValue(json, NotificationRequest.class);
            inboxRepository.add(notification.user(), notification.message());
            messagesReceived.incrementAndGet();
            LOGGER.info("Stored one RabbitMQ notification for user {}", notification.user());
        } catch (IOException exception) {
            LOGGER.error("Could not decode RabbitMQ notification.", exception);
        }
    }

    private record NotificationRequest(String user, String message) {
    }
}
