package com.epam.jmp.rest.converter;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConversionConfiguration implements WebMvcConfigurer {
    private final UserRequestToUserConverter userRequestConverter;
    private final UserToUserResponseConverter userResponseConverter;
    private final SubscriptionRequestToSubscriptionConverter subscriptionRequestConverter;
    private final SubscriptionToSubscriptionResponseConverter subscriptionResponseConverter;

    public WebConversionConfiguration(UserRequestToUserConverter userRequestConverter,
                                      UserToUserResponseConverter userResponseConverter,
                                      SubscriptionRequestToSubscriptionConverter subscriptionRequestConverter,
                                      SubscriptionToSubscriptionResponseConverter subscriptionResponseConverter) {
        this.userRequestConverter = userRequestConverter;
        this.userResponseConverter = userResponseConverter;
        this.subscriptionRequestConverter = subscriptionRequestConverter;
        this.subscriptionResponseConverter = subscriptionResponseConverter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(userRequestConverter);
        registry.addConverter(userResponseConverter);
        registry.addConverter(subscriptionRequestConverter);
        registry.addConverter(subscriptionResponseConverter);
    }
}
