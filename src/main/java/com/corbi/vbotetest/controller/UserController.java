package com.corbi.vbotetest.controller;

import com.corbi.vbotetest.dto.CreateUserRequest;
import com.corbi.vbotetest.dto.UpdateUserRequest;
import com.corbi.vbotetest.dto.UserResponse;
import com.corbi.vbotetest.model.User;
import com.corbi.vbotetest.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {

        User user = userService.createUser(request);

        return UserResponse.fromEntity(user);
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {

        User user = userService.getUserById(id);

        return UserResponse.fromEntity(user);
    }

    @GetMapping
    public List<UserResponse> getAllUsers(
            @RequestParam(value = "blocked", required = false) Optional<Boolean> isBlocked,
            @RequestParam(value = "role", required = false) Optional<String> role
    ) {
        List<User> users = userService.getAllUsers(isBlocked, role);

        return users.stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id,
                                   @Valid @RequestBody UpdateUserRequest request) {
        User updatedUser = userService.updateUser(id, request);
        return UserResponse.fromEntity(updatedUser);
    }

    @PatchMapping("/{id}/block")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse blockUser(@PathVariable("id") Long userId) {

        User user = userService.blockUser(userId);

        return UserResponse.fromEntity(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
