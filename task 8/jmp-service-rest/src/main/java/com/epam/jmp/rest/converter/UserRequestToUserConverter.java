package com.epam.jmp.rest.converter;

import com.epam.jmp.domain.User;
import com.epam.jmp.dto.UserRequestDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class UserRequestToUserConverter implements Converter<UserRequestDto, User> {
    @Override
    public User convert(UserRequestDto source) {
        if (source.getName() == null || source.getName().isBlank()
                || source.getSurname() == null || source.getSurname().isBlank()
                || source.getBirthday() == null || source.getBirthday().isBlank()) {
            throw new IllegalArgumentException("Name, surname, and ISO birthday are required.");
        }
        return new User(source.getId(), source.getName().trim(), source.getSurname().trim(),
                LocalDate.parse(source.getBirthday()));
    }
}
