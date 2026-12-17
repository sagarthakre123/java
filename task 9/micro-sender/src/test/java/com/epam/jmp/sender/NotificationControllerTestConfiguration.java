package com.epam.jmp.sender;

import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@TestConfiguration
@Import(ValidationAutoConfiguration.class)
class NotificationControllerTestConfiguration {
}
