create schema if not exists poll_reactive_backend;

CREATE TABLE if NOT EXISTS poll_reactive_backend.users
(
    id UUID PRIMARY KEY,
    name TEXT,
    alias TEXT,
    password TEXT
);