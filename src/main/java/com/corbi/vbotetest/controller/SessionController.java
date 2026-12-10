package com.corbi.vbotetest.controller;

import com.corbi.vbotetest.dto.LoginRequest;
import com.corbi.vbotetest.dto.SessionResponse;
import com.corbi.vbotetest.exception.SessionNotFoundException;
import com.corbi.vbotetest.model.Session;
import com.corbi.vbotetest.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions") // Base URL: /api/sessions
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse login(@Valid @RequestBody LoginRequest request) {

        Session session = sessionService.login(request);

        return SessionResponse.fromEntity(session);
    }


    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(name = "Authorization") String tokenHeader) {


        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
            String token = tokenHeader.substring(7);
            sessionService.logout(token);
        } else {
            throw new SessionNotFoundException("Header de Autorización inválido.");
        }
    }

    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public List<SessionResponse> getActiveSessionsForUser(@PathVariable Long userId) {

        List<Session> sessions = sessionService.getActiveSessionsByUserId(userId);

        return sessions.stream()
                .map(SessionResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @PostMapping("/user/{userId}/logout-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void closeAllSessionsForUser(@PathVariable Long userId) {
        sessionService.closeAllSessionsForUser(userId);
    }
}

