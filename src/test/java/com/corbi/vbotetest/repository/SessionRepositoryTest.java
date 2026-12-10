package com.corbi.vbotetest.repository;

import com.corbi.vbotetest.model.Session;
import com.corbi.vbotetest.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SessionRepositoryTest {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User setupUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("hashedpassword");
        return entityManager.persist(user);
    }

    private Session setupSession(User user, String token, boolean active, LocalDateTime expiry) {
        Session session = new Session();
        session.setUser(user);
        session.setToken(token);
        session.setActive(active);
        return entityManager.persist(session);
    }

    @Test
    void findByToken_ExistingActiveToken_ReturnsSession() {
        User user = setupUser();
        Session expectedSession = setupSession(user, "valid-token", true, LocalDateTime.now().plusHours(1));

        Optional<Session> foundSession = sessionRepository.findByToken("valid-token");

        assertThat(foundSession).isPresent();
        assertThat(foundSession.get().getToken()).isEqualTo(expectedSession.getToken());
    }

    @Test
    void findByToken_NonExistingToken_ReturnsEmptyOptional() {
        Optional<Session> foundSession = sessionRepository.findByToken("non-existent-token");

        assertThat(foundSession).isEmpty();
    }

    @Test
    void findAllByUser_IdAndActiveIsTrue_ReturnsEmptyList() {
        User user = setupUser();
        setupSession(user, "inactive-token", false, LocalDateTime.now().plusHours(1));

        List<Session> foundSession = sessionRepository.findAllByUser_IdAndActiveIsTrue(1L);

        assertThat(foundSession).isEmpty();
    }

}