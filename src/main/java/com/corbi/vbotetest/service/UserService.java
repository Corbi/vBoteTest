package com.corbi.vbotetest.service;

import com.corbi.vbotetest.dto.CreateUserRequest;
import com.corbi.vbotetest.dto.UpdateUserRequest;
import com.corbi.vbotetest.exception.UserNotFoundException;
import com.corbi.vbotetest.exception.UsernameAlreadyExistsException;
import com.corbi.vbotetest.model.User;
import com.corbi.vbotetest.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.corbi.vbotetest.repository.specifications.UserSpecifications.hasRole;
import static com.corbi.vbotetest.repository.specifications.UserSpecifications.isBlocked;

@Transactional
@Service
public class UserService {

    private final UserRepository userRepository;
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, SessionService sessionService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sessionService = sessionService;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(CreateUserRequest userDto) {

        if (userRepository.findByUsername(userDto.getUsername()).isPresent()) {
            throw new UsernameAlreadyExistsException("El usuario con nombre de usuario " + userDto.getUsername()+ " ya existe.");
        }

        String encodedPassword = passwordEncoder.encode(userDto.getPassword());

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(encodedPassword);
        user.setRole(userDto.getRole());
        user.setBloqued(false);

        return userRepository.save(user);
    }

    public User updateUser(Long userId, UpdateUserRequest userDto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario con ID " + userId + " no encontrado"));


        String encodedPassword = passwordEncoder.encode(userDto.getPassword());

        user.setUsername(userDto.getUsername());
        user.setPassword(encodedPassword);
        user.setRole(userDto.getRole());

        return userRepository.save(user);
    }

    public User blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario con ID " + userId + " no encontrado"));
        user.setBloqued(true);

        sessionService.closeAllSessionsForUser(userId);

        return userRepository.save(user);
    }


    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario con ID " + userId + " no encontrado"));
    }

    public List<User> getAllUsers(Optional<Boolean> isBlocked, Optional<String> role) {

        Specification<User> spec = Specification.where(
                (root, query, criteriaBuilder) -> criteriaBuilder.isTrue(criteriaBuilder.literal(true))
        );

        if (isBlocked.isPresent()) {
            spec = spec.and(isBlocked(isBlocked.get()));
        }

        if (role.isPresent()) {
            spec = spec.and(hasRole(role.get()));
        }

        return userRepository.findAll(spec);
    }

    public void deleteUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("Usuario con ID " + userId + " no encontrado para eliminación.");
        }

        userRepository.deleteById(userId);
    }
}
