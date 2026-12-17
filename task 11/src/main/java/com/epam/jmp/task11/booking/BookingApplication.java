package com.epam.jmp.task11.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public final class BookingApplication {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingApplication.class);

    private BookingApplication() {
    }

    public static void main(String[] args) {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("application-context.xml")) {
            LOGGER.info("Event booking application started with {} beans", context.getBeanDefinitionCount());
        }
    }
}
