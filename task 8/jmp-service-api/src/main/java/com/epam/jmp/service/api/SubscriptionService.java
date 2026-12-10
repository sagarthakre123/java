package com.epam.jmp.service.api;

import com.epam.jmp.domain.Subscription;

import java.util.List;

public interface SubscriptionService {
    Subscription create(Subscription subscription);

    Subscription update(Subscription subscription);

    void delete(Long id);

    Subscription get(Long id);

    List<Subscription> getAll();
}
