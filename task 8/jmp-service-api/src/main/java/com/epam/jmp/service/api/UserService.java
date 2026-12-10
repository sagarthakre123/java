package com.epam.jmp.service.api;

import com.epam.jmp.domain.User;

import java.util.List;

public interface UserService {
    User create(User user);

    User update(User user);

    void delete(Long id);

    User get(Long id);

    List<User> getAll();
}
