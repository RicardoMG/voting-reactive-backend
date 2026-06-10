create schema if not exists poll_reactive_backend;

CREATE TABLE if NOT EXISTS poll_reactive_backend.votes
(
    id UUID PRIMARY KEY,
    user_id UUID,
    voted_user_id UUID,
    originalidad NUMERIC(4,2),
    dificultad NUMERIC(4,2),
    valoracion_personal NUMERIC(4,2),
    created_at TIMESTAMP
);