package com.mtgr.votingreactivebackend.domain.models.user.valueobjects;

public record UserName(String name) {

    public UserName {
        if (name == null) {
            throw new IllegalArgumentException("Not valid user name");
        }
    }

    public static UserName of(String name) {
        return new UserName(name);
    }
}
