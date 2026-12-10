package com.epam.jmp.service.impl;

import com.epam.jmp.domain.Subscription;
import com.epam.jmp.domain.User;
import com.epam.jmp.service.api.SubscriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository, UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Subscription create(Subscription subscription) {
        User user = findUser(subscription.getUser());
        subscription.setId(null);
        subscription.setUser(user);
        subscription.setStartDate(LocalDate.now());
        return subscriptionRepository.save(subscription);
    }

    @Override
    public Subscription update(Subscription subscription) {
        if (subscription.getId() == null || !subscriptionRepository.existsById(subscription.getId())) {
            throw new ResourceNotFoundException("Subscription", subscription.getId());
        }
        Subscription existing = get(subscription.getId());
        existing.setUser(findUser(subscription.getUser()));
        return subscriptionRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        subscriptionRepository.delete(get(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Subscription get(Long id) {
        return subscriptionRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Subscription> getAll() {
        return subscriptionRepository.findAllWithUser();
    }

    private User findUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("A valid userId is required.");
        }
        return userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", user.getId()));
    }
}
