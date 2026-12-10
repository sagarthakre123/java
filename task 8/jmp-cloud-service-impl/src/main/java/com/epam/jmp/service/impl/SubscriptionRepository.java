package com.epam.jmp.service.impl;

import com.epam.jmp.domain.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    @Query("select subscription from Subscription subscription join fetch subscription.user "
            + "where subscription.id = :id")
    Optional<Subscription> findWithUserById(@Param("id") Long id);

    @Query("select subscription from Subscription subscription join fetch subscription.user")
    List<Subscription> findAllWithUser();
}
