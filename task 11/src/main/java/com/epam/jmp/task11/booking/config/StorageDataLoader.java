package com.epam.jmp.task11.booking.config;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.storage.InMemoryStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public final class StorageDataLoader implements BeanPostProcessor {
    private static final Logger LOGGER = LoggerFactory.getLogger(StorageDataLoader.class);
    private String seedFile;

    public void setSeedFile(String seedFile) {
        this.seedFile = seedFile;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof InMemoryStorage storage) {
            load(storage);
        }
        return bean;
    }

    private void load(InMemoryStorage storage) {
        Resource resource = new DefaultResourceLoader().getResource(seedFile);
        int records = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                try {
                    loadRecord(storage, line.split("\\|", -1));
                    records++;
                } catch (IllegalArgumentException exception) {
                    throw new BeanInitializationException(
                            "Invalid booking seed record at " + seedFile + ":" + lineNumber, exception);
                }
            }
        } catch (IOException exception) {
            throw new BeanInitializationException("Unable to read booking seed file: " + seedFile, exception);
        }
        LOGGER.info("Loaded {} seed records from {}", records, seedFile);
    }

    private static void loadRecord(InMemoryStorage storage, String[] fields) {
        switch (fields[0]) {
            case "user" -> {
                requireFieldCount(fields, 4);
                User user = new User(Long.parseLong(fields[1]), fields[2], fields[3]);
                storage.put("user", user.getId(), user);
            }
            case "event" -> {
                requireFieldCount(fields, 4);
                Event event = new Event(
                        Long.parseLong(fields[1]), fields[2], LocalDateTime.parse(fields[3]));
                storage.put("event", event.getId(), event);
            }
            case "ticket" -> {
                requireFieldCount(fields, 8);
                Ticket ticket = new Ticket(
                        Long.parseLong(fields[1]),
                        Long.parseLong(fields[2]),
                        Long.parseLong(fields[3]),
                        Ticket.Category.valueOf(fields[4]),
                        Integer.parseInt(fields[5]),
                        new BigDecimal(fields[6]),
                        Ticket.Status.valueOf(fields[7]));
                storage.put("ticket", ticket.getId(), ticket);
            }
            default -> throw new IllegalArgumentException("Unknown seed record type: " + fields[0]);
        }
    }

    private static void requireFieldCount(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(
                    "Expected " + expected + " columns but found " + fields.length);
        }
    }
}
