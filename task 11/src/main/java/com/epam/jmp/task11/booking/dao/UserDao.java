package com.epam.jmp.task11.booking.dao;

import com.epam.jmp.task11.booking.domain.User;

public final class UserDao extends AbstractMapDao<User> {
    @Override
    protected String namespace() {
        return "user";
    }

    @Override
    protected Class<User> entityType() {
        return User.class;
    }

    @Override
    protected long idOf(User user) {
        return user.getId();
    }
}
