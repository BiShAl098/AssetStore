CREATE TABLE likes
(

    id        BIGSERIAL PRIMARY KEY,
    user_id   BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    model_id  BIGINT    NOT NULL REFERENCES models (id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL default now(),
    CONSTRAINT uq_likes_user_model UNIQUE (user_id, model_id)
);

CREATE INDEX idx_likes_model ON likes(model_id);


