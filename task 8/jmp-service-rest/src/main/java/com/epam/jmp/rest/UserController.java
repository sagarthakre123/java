package com.epam.jmp.rest;

import com.epam.jmp.domain.User;
import com.epam.jmp.dto.UserRequestDto;
import com.epam.jmp.dto.UserResponseDto;
import com.epam.jmp.service.api.UserService;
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
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Create and manage users")
public class UserController {
    private final UserService userService;
    private final ConversionService conversionService;

    public UserController(UserService userService, ConversionService conversionService) {
        this.userService = userService;
        this.conversionService = conversionService;
    }

    @PostMapping
    @Operation(summary = "Create a user; any request id is ignored")
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@RequestBody UserRequestDto request) {
        User user = toUser(request);
        user.setId(null);
        UserResponseDto response = toResponse(userService.create(user));
        URI location = linkTo(methodOn(UserController.class).getUser(response.getId())).toUri();
        return ResponseEntity.created(location).body(userModel(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing user")
    public EntityModel<UserResponseDto> updateUser(@PathVariable Long id,
                                                    @RequestBody UserRequestDto request) {
        if (request.getId() == null || !request.getId().equals(id)) {
            throw new IllegalArgumentException("The request id must match the user resource id.");
        }
        return userModel(toResponse(userService.update(toUser(request))));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a user and their subscriptions")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user by id")
    public EntityModel<UserResponseDto> getUser(@PathVariable Long id) {
        return userModel(toResponse(userService.get(id)));
    }

    @GetMapping
    @Operation(summary = "List users")
    public CollectionModel<EntityModel<UserResponseDto>> getAllUser() {
        List<EntityModel<UserResponseDto>> users = userService.getAll().stream()
                .map(this::toResponse)
                .map(this::userModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getAllUser()).withSelfRel());
    }

    private User toUser(UserRequestDto request) {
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

    private EntityModel<UserResponseDto> userModel(UserResponseDto response) {
        return EntityModel.of(response,
                linkTo(methodOn(UserController.class).getUser(response.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class).updateUser(response.getId(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(response.getId())).withRel("delete"),
                linkTo(methodOn(UserController.class).getAllUser()).withRel("users"));
    }
}
