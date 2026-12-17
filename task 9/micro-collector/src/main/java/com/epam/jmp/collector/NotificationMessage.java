package com.epam.jmp.collector;

import java.time.Instant;

public record NotificationMessage(String user, String message, Instant receivedAt) {
}
