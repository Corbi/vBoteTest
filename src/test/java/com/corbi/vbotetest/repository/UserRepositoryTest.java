package com.corbi.vbotetest.repository;

import com.corbi.vbotetest.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User savedUser;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername("queryuser");
        user.setPassword("passwordhash");
        user.setRole("USER");
        user.setBloqued(false);

        savedUser = entityManager.persistAndFlush(user);
    }

    @Test
    void findByUsername_Success() {
        Optional<User> found = userRepository.findByUsername("queryuser");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo(savedUser.getUsername());
    }

    @Test
    void findByUsername_NotFound() {

        Optional<User> found = userRepository.findByUsername("nonexistent");

        assertThat(found).isEmpty();
    }

    @Test
    void save_And_findById_Success() {
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setPassword("hash2");
        newUser.setRole("ADMIN");
        newUser.setBloqued(false);

        User persistedUser = userRepository.save(newUser);

        Optional<User> found = userRepository.findById(persistedUser.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("newuser");
    }

}