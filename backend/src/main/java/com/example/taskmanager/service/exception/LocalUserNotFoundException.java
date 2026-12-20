package com.example.taskmanager.service.exception;

import java.util.UUID;

public class LocalUserNotFoundException extends RuntimeException {

    public LocalUserNotFoundException(UUID localUserId) {
        super("Local user " + localUserId + " was not found. "
                + "Run backend/scripts/seed-local-user.sql to create it.");
    }
}
