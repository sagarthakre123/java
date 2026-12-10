package com.epam.jmp.rest;

import com.epam.jmp.domain.Subscription;
import com.epam.jmp.dto.SubscriptionRequestDto;
import com.epam.jmp.dto.SubscriptionResponseDto;
import com.epam.jmp.service.api.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.convert.ConversionService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/subscriptions")
@Tag(name = "Subscriptions", description = "Create and manage user subscriptions")
public class ServiceController {
    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public ServiceController(SubscriptionService subscriptionService, ConversionService conversionService) {
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @PostMapping
    @Operation(summary = "Create a subscription; any request id is ignored")
    public ResponseEntity<EntityModel<SubscriptionResponseDto>> createSubscription(
            @RequestBody SubscriptionRequestDto request) {
        Subscription subscription = toSubscription(request);
        subscription.setId(null);
        SubscriptionResponseDto response = toResponse(subscriptionService.create(subscription));
        URI location = linkTo(methodOn(ServiceController.class).getSubscription(response.getId())).toUri();
        return ResponseEntity.created(location).body(subscriptionModel(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing subscription")
    public EntityModel<SubscriptionResponseDto> updateSubscription(
            @PathVariable Long id, @RequestBody SubscriptionRequestDto request) {
        if (request.getId() == null || !request.getId().equals(id)) {
            throw new IllegalArgumentException("The request id must match the subscription resource id.");
        }
        return subscriptionModel(toResponse(subscriptionService.update(toSubscription(request))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a subscription")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a subscription by id")
    public EntityModel<SubscriptionResponseDto> getSubscription(@PathVariable Long id) {
        return subscriptionModel(toResponse(subscriptionService.get(id)));
    }

    @GetMapping
    @Operation(summary = "List subscriptions")
    public CollectionModel<EntityModel<SubscriptionResponseDto>> getAllSubscription() {
        List<EntityModel<SubscriptionResponseDto>> subscriptions = subscriptionService.getAll().stream()
                .map(this::toResponse)
                .map(this::subscriptionModel)
                .toList();
        return CollectionModel.of(subscriptions,
                linkTo(methodOn(ServiceController.class).getAllSubscription()).withSelfRel());
    }

    private Subscription toSubscription(SubscriptionRequestDto request) {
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

    private EntityModel<SubscriptionResponseDto> subscriptionModel(SubscriptionResponseDto response) {
        return EntityModel.of(response,
                linkTo(methodOn(ServiceController.class).getSubscription(response.getId())).withSelfRel(),
                linkTo(methodOn(ServiceController.class)
                        .updateSubscription(response.getId(), null)).withRel("update"),
                linkTo(methodOn(ServiceController.class)
                        .deleteSubscription(response.getId())).withRel("delete"),
                linkTo(methodOn(UserController.class).getUser(response.getUserId())).withRel("user"));
    }
}
