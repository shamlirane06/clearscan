package com.clearscan.backend.dto;

public class SessionDto {
    private String sessionId;
    private boolean isNew;
    private String message;

    public SessionDto() {}

    public static SessionDto created(String sessionId) {
        SessionDto dto = new SessionDto();
        dto.sessionId = sessionId;
        dto.isNew = true;
        dto.message = "Anonymous session established.";
        return dto;
    }

    public static SessionDto resumed(String sessionId) {
        SessionDto dto = new SessionDto();
        dto.sessionId = sessionId;
        dto.isNew = false;
        dto.message = "Existing session resumed.";
        return dto;
    }

    public String getSessionId() { return sessionId; }
    public boolean isNew() { return isNew; }
    public String getMessage() { return message; }
}
