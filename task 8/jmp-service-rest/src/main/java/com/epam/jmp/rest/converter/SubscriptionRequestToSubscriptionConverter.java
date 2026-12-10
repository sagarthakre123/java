package com.epam.jmp.rest.converter;

import com.epam.jmp.domain.Subscription;
import com.epam.jmp.domain.User;
import com.epam.jmp.dto.SubscriptionRequestDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionRequestToSubscriptionConverter
        implements Converter<SubscriptionRequestDto, Subscription> {
    @Override
    public Subscription convert(SubscriptionRequestDto source) {
        if (source.getUserId() == null) {
            throw new IllegalArgumentException("userId is required.");
        }
        return new Subscription(source.getId(), new User(source.getUserId(), null, null, null), null);
    }
}
