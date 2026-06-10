package com.mtgr.votingreactivebackend.domain.models.user.valueobjects;

public record UserPassword(String password) {

    public UserPassword {
        if (password == null) {
            throw new IllegalArgumentException("Not valid password");
        }
    }

    public static UserPassword of(String password) {
        return new UserPassword(password);
    }
}
