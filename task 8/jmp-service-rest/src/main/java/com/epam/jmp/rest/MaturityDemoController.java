package com.epam.jmp.rest;

import com.epam.jmp.domain.User;
import com.epam.jmp.domain.Subscription;
import com.epam.jmp.dto.SubscriptionRequestDto;
import com.epam.jmp.dto.SubscriptionResponseDto;
import com.epam.jmp.dto.UserRequestDto;
import com.epam.jmp.dto.UserResponseDto;
import com.epam.jmp.service.api.SubscriptionService;
import com.epam.jmp.service.api.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.convert.ConversionService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/maturity")
@Tag(name = "Richardson maturity examples")
public class MaturityDemoController {
    private final UserService userService;
    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public MaturityDemoController(UserService userService, SubscriptionService subscriptionService,
                                  ConversionService conversionService) {
        this.userService = userService;
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @PostMapping("/level0/createUser")
    @Operation(summary = "Level 0 RPC-style create action")
    public UserResponseDto level0CreateUser(@RequestBody UserRequestDto request) {
        User user = convert(request);
        user.setId(null);
        return toResponse(userService.create(user));
    }

    @PostMapping("/level0/getUser")
    @Operation(summary = "Level 0 RPC-style read action")
    public UserResponseDto level0GetUser(@RequestBody ResourceId request) {
        return toResponse(userService.get(request.id()));
    }

    @PostMapping("/level0/createSubscription")
    @Operation(summary = "Level 0 RPC-style subscription creation")
    public SubscriptionResponseDto level0CreateSubscription(@RequestBody SubscriptionRequestDto request) {
        Subscription subscription = convert(request);
        subscription.setId(null);
        return toResponse(subscriptionService.create(subscription));
    }

    @PostMapping("/level0/getSubscription")
    @Operation(summary = "Level 0 RPC-style subscription read")
    public SubscriptionResponseDto level0GetSubscription(@RequestBody ResourceId request) {
        return toResponse(subscriptionService.get(request.id()));
    }

    @PostMapping("/level1/users")
    @Operation(summary = "Level 1 resource URI with action-oriented POST")
    public UserResponseDto level1CreateUser(@RequestBody UserRequestDto request) {
        User user = convert(request);
        user.setId(null);
        return toResponse(userService.create(user));
    }

    @PostMapping("/level1/users/{id}/get")
    @Operation(summary = "Level 1 addressable user resource with action-style POST")
    public UserResponseDto level1GetUser(@PathVariable Long id) {
        return toResponse(userService.get(id));
    }

    @PostMapping("/level1/subscriptions")
    @Operation(summary = "Level 1 addressable subscription collection")
    public SubscriptionResponseDto level1CreateSubscription(@RequestBody SubscriptionRequestDto request) {
        Subscription subscription = convert(request);
        subscription.setId(null);
        return toResponse(subscriptionService.create(subscription));
    }

    @PostMapping("/level1/subscriptions/{id}/get")
    @Operation(summary = "Level 1 addressable subscription resource with action-style POST")
    public SubscriptionResponseDto level1GetSubscription(@PathVariable Long id) {
        return toResponse(subscriptionService.get(id));
    }

    private User convert(UserRequestDto request) {
        User converted = conversionService.convert(request, User.class);
        if (converted == null) {
            throw new IllegalStateException("No UserRequestDto converter is registered.");
        }
        return converted;
    }

    private UserResponseDto toResponse(User user) {
        UserResponseDto converted = conversionService.convert(user, UserResponseDto.class);
        if (converted == null) {
            throw new IllegalStateException("No User response converter is registered.");
        }
        return converted;
    }

    private Subscription convert(SubscriptionRequestDto request) {
        Subscription converted = conversionService.convert(request, Subscription.class);
        if (converted == null) {
            throw new IllegalStateException("No subscription request converter is registered.");
        }
        return converted;
    }

    private SubscriptionResponseDto toResponse(Subscription subscription) {
        SubscriptionResponseDto converted = conversionService.convert(subscription, SubscriptionResponseDto.class);
        if (converted == null) {
            throw new IllegalStateException("No subscription response converter is registered.");
        }
        return converted;
    }

    public record ResourceId(Long id) {
    }
}
