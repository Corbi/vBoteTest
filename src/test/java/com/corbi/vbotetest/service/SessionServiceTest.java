package com.corbi.vbotetest.service;

import com.corbi.vbotetest.dto.LoginRequest;
import com.corbi.vbotetest.exception.InvalidCredentialsException;
import com.corbi.vbotetest.exception.SessionNotFoundException;
import com.corbi.vbotetest.exception.UserBlockedException;
import com.corbi.vbotetest.model.Session;
import com.corbi.vbotetest.model.User;
import com.corbi.vbotetest.repository.SessionRepository;
import com.corbi.vbotetest.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SessionService sessionService;

    private User activeUser;
    private LoginRequest loginRequest;
    private Session activeSession;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setUsername("activeuser");
        activeUser.setPassword("hashedPwd");
        activeUser.setBloqued(false);

        loginRequest = new LoginRequest();
        loginRequest.setPassword("hashedPwd");
        loginRequest.setUsername("activeuser");

        activeSession = new Session();
        activeSession.setToken("valid-token");
        activeSession.setUser(activeUser);
        activeSession.setActive(true);
    }


    @Test
    void login_Success() {
        when(userRepository.findByUsername("activeuser")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches(anyString(), eq(activeUser.getPassword()))).thenReturn(true);
        when(sessionRepository.save(any(Session.class))).thenReturn(activeSession);

        Session newSession = sessionService.login(loginRequest);

        assertNotNull(newSession);
        assertTrue(newSession.isActive());
        verify(sessionRepository, times(1)).save(any(Session.class));
    }

    @Test
    void login_InvalidUsername_ThrowsException() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () ->
                sessionService.login(loginRequest)
        );
    }

    @Test
    void login_IncorrectPassword_ThrowsException() {
        when(userRepository.findByUsername("activeuser")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches(anyString(), eq(activeUser.getPassword()))).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () ->
                sessionService.login(loginRequest)
        );
    }

    @Test
    void login_UserBlocked_ThrowsException() {
        activeUser.setBloqued(true);
        when(userRepository.findByUsername("activeuser")).thenReturn(Optional.of(activeUser));

        assertThrows(UserBlockedException.class, () ->
                sessionService.login(loginRequest)
        );
    }


    @Test
    void logout_Success() {
        when(sessionRepository.findByToken("valid-token")).thenReturn(Optional.of(activeSession));

        sessionService.logout("valid-token");

        assertFalse(activeSession.isActive());
        verify(sessionRepository, times(1)).save(activeSession);
    }

    @Test
    void logout_TokenNotFound_ThrowsException() {
        when(sessionRepository.findByToken(anyString())).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () ->
                sessionService.logout("invalid-token")
        );
    }

    @Test
    void logout_SessionAlreadyClosed_ThrowsException() {
        activeSession.setActive(false);
        when(sessionRepository.findByToken("valid-token")).thenReturn(Optional.of(activeSession));

        assertThrows(SessionNotFoundException.class, () ->
                sessionService.logout("valid-token")
        );
    }


    @Test
    void closeAllSessionsForUser_Success() {
        Session session2 = new Session();
        session2.setToken("token2");
        session2.setUser(activeUser);
        session2.setActive(true);

        List<Session> activeSessions = List.of(activeSession, session2);

        when(sessionRepository.findAllByUser_IdAndActiveIsTrue(1L)).thenReturn(activeSessions);
        when(sessionRepository.saveAll(any())).thenReturn(activeSessions);

        sessionService.closeAllSessionsForUser(1L);

        assertFalse(activeSession.isActive());
        assertFalse(session2.isActive());
        verify(sessionRepository, times(1)).saveAll(activeSessions);
    }

    @Test
    void findByToken_Success() {
        when(sessionRepository.findByToken("valid-token")).thenReturn(Optional.of(activeSession));

        Session foundSession = sessionService.findByToken("valid-token");

        assertNotNull(foundSession);
        assertTrue(foundSession.isActive());
    }

    @Test
    void findByToken_SessionClosed_ThrowsException() {
        activeSession.setActive(false);
        when(sessionRepository.findByToken("closed-token")).thenReturn(Optional.of(activeSession));

        assertThrows(SessionNotFoundException.class, () ->
                sessionService.findByToken("closed-token")
        );
    }
}