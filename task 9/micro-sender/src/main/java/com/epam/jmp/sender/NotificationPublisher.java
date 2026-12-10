package com.epam.jmp.sender;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificationPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final String queueName;
    private final Counter publishedCounter;

    public NotificationPublisher(RabbitTemplate rabbitTemplate,
                                 ObjectMapper objectMapper,
                                 MeterRegistry meterRegistry,
                                 @Value("${app.queue.name:notifications}") String queueName) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.queueName = queueName;
        this.publishedCounter = Counter.builder("notifications.published")
                .description("Notifications published to RabbitMQ")
                .register(meterRegistry);
    }

    public void publish(NotificationRequest request) {
        try {
            rabbitTemplate.convertAndSend(queueName, objectMapper.writeValueAsString(request));
            publishedCounter.increment();
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not encode notification.", exception);
        }
    }
}
