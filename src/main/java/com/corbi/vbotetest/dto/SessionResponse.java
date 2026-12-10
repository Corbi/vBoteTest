package com.corbi.vbotetest.dto;

import com.corbi.vbotetest.model.Session;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionResponse {

    private String token;
    private String username;

    public static SessionResponse fromEntity(Session session) {
        SessionResponse response = new SessionResponse();
        response.setToken(session.getToken());
        response.setUsername(session.getUser().getUsername());
        return response;
    }

}
