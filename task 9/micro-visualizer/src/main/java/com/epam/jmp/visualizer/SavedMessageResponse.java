package com.epam.jmp.visualizer;

import java.time.Instant;

public record SavedMessageResponse(Long id, String user, String message, Instant createdAt) {
}
