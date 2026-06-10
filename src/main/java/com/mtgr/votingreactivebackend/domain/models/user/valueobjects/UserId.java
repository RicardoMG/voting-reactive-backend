package com.mtgr.votingreactivebackend.domain.models.user.valueobjects;

import java.util.UUID;

public record UserId(UUID uuid) {

    public UserId {
        if (uuid == null) {
            throw new IllegalArgumentException("Not valid UUID");
        }
    }

    public static UserId of(UUID uuid) {
        return new UserId(uuid);
    }

    public static UserId random() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId fromString(String uuidString) {
        if (uuidString == null || uuidString.isBlank()) {
            throw new IllegalArgumentException("UUID can't be empty");
        }
        return new UserId(UUID.fromString(uuidString));
    }
}
