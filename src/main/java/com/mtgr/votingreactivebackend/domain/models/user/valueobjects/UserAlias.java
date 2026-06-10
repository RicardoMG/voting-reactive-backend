package com.mtgr.votingreactivebackend.domain.models.user.valueobjects;

public record UserAlias(String alias) {

    public UserAlias {
        if (alias == null) {
            throw new IllegalArgumentException("Not valid alias");
        }
    }

    public static UserAlias of(String alias) {
        return new UserAlias(alias);
    }
}
