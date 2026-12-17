package com.epam.jmp.recipient;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {
    @Bean
    Queue notificationsQueue(@Value("${app.queue.name:notifications}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }
}
