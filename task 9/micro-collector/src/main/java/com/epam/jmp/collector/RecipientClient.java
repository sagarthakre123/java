package com.epam.jmp.collector;

import java.util.Optional;

public interface RecipientClient {
    Optional<NotificationMessage> getNextMessage();
}
