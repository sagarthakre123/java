package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.UserAccountDao;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.domain.UserAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

public class UserAccountService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserAccountService.class);
    private UserAccountDao userAccountDao;

    public void setUserAccountDao(UserAccountDao userAccountDao) {
        this.userAccountDao = userAccountDao;
    }

    @Transactional
    public UserAccount createAccount(User user) {
        UserAccount account = new UserAccount(user, BigDecimal.ZERO);
        LOGGER.info("Creating prepaid account userId={}", user.getId());
        return userAccountDao.save(account);
    }

    @Transactional(readOnly = true)
    public Optional<UserAccount> getAccountByUserId(long userId) {
        return userAccountDao.findById(userId);
    }

    @Transactional
    public UserAccount refillAccount(long userId, BigDecimal amount) {
        UserAccount account = requireAccountForUpdate(userId);
        account.refill(amount);
        UserAccount saved = userAccountDao.save(account);
        LOGGER.info("Refilled account userId={} amount={} balance={}",
                userId, amount, saved.getBalance());
        return saved;
    }

    @Transactional
    public UserAccount withdraw(long userId, BigDecimal amount) {
        UserAccount account = requireAccountForUpdate(userId);
        account.withdraw(amount);
        UserAccount saved = userAccountDao.save(account);
        LOGGER.info("Charged account userId={} amount={} balance={}",
                userId, amount, saved.getBalance());
        return saved;
    }

    @Transactional
    public void deleteAccount(long userId) {
        if (!userAccountDao.existsById(userId)) {
            throw new IllegalArgumentException("Account for user " + userId + " does not exist");
        }
        userAccountDao.deleteById(userId);
    }

    private UserAccount requireAccountForUpdate(long userId) {
        return userAccountDao.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account for user " + userId + " does not exist"));
    }
}
