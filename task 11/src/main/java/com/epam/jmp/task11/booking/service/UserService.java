package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public final class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private UserDao userDao;

    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(User user) {
        if (userDao.findById(user.getId()).isPresent()) {
            throw new IllegalStateException("User " + user.getId() + " already exists");
        }
        LOGGER.info("Creating user id={}", user.getId());
        return userDao.save(user);
    }

    public Optional<User> getUserById(long id) {
        return userDao.findById(id);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public void deleteUser(long id) {
        if (!userDao.deleteById(id)) {
            throw new IllegalArgumentException("User " + id + " does not exist");
        }
        LOGGER.info("Deleted user id={}", id);
    }
}
