package com.corbi.vbotetest.service;

import com.corbi.vbotetest.dto.LoginRequest;
import com.corbi.vbotetest.exception.InvalidCredentialsException;
import com.corbi.vbotetest.exception.SessionNotFoundException;
import com.corbi.vbotetest.exception.UserBlockedException;
import com.corbi.vbotetest.model.Session;
import com.corbi.vbotetest.model.User;
import com.corbi.vbotetest.repository.SessionRepository;
import com.corbi.vbotetest.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SessionService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;


    public SessionService(UserRepository userRepository, SessionRepository sessionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Session login(LoginRequest request) {


        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        if (user.isBloqued()) {
            throw new UserBlockedException("El usuario " + user.getUsername() + " se encuentra bloqueado.");
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new InvalidCredentialsException();
        }

        Session newSession = new Session();
        newSession.setUser(user);
        newSession.setToken(UUID.randomUUID().toString());
        newSession.setActive(true);

        return sessionRepository.save(newSession);
    }


    public void logout(String token) {

        Session session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new SessionNotFoundException("Token de sesión inválido o no encontrado."));

        if (!session.isActive()) {
            throw new SessionNotFoundException("La sesión ya fue cerrada previamente.");
        }

        session.setActive(false);

        sessionRepository.save(session);
    }


    public void closeAllSessionsForUser(Long userId) {

        List<Session> activeSessions = sessionRepository.findAllByUser_IdAndActiveIsTrue(userId);

        if (!activeSessions.isEmpty()) {

            activeSessions.forEach(s -> s.setActive(false));

            sessionRepository.saveAll(activeSessions);
        }
    }

    public List<Session> getActiveSessionsByUserId(Long userId) {
        return sessionRepository.findAllByUser_IdAndActiveIsTrue(userId);
    }

    public Session findByToken(String token) {
        Session session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new SessionNotFoundException("Token inválido o expirado."));

        if (!session.isActive()) {
            throw new SessionNotFoundException("Sesión cerrada.");
        }

        return session;
    }

}
