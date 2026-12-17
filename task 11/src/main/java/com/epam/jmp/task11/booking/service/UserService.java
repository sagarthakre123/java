package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private UserDao userDao;
    private UserAccountService userAccountService;

    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    public void setUserAccountService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @Transactional
    public User createUser(User user) {
        if (userDao.existsById(user.getId())) {
            throw new IllegalStateException("User " + user.getId() + " already exists");
        }
        LOGGER.info("Creating user id={}", user.getId());
        User saved = userDao.save(user);
        userAccountService.createAccount(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(long id) {
        return userDao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    @Transactional
    public void deleteUser(long id) {
        if (!userDao.existsById(id)) {
            throw new IllegalArgumentException("User " + id + " does not exist");
        }
        userAccountService.deleteAccount(id);
        userDao.deleteById(id);
        LOGGER.info("Deleted user id={}", id);
    }
}
