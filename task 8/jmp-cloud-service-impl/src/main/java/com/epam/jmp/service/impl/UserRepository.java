package com.epam.jmp.service.impl;

import com.epam.jmp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
