package com.mtgr.votingreactivebackend.domain.persistence;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

