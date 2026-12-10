package com.epam.jmp.sender;

import jakarta.validation.constraints.NotBlank;

public record NotificationRequest(
        @NotBlank String user,
        @NotBlank String message) {
}
