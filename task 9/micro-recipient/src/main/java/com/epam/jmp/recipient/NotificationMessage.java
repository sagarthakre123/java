package com.epam.jmp.recipient;

import java.time.Instant;

public record NotificationMessage(String user, String message, Instant receivedAt) {
}
