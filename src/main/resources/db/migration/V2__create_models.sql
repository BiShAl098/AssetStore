CREATE TABLE models (
                        id            BIGSERIAL PRIMARY KEY,
                        owner_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        title         VARCHAR(100) NOT NULL,
                        description   TEXT,
                        visibility    VARCHAR(10)  NOT NULL DEFAULT 'PRIVATE',
                        file_key      VARCHAR(255) NOT NULL,
                        thumbnail_key VARCHAR(255),
                        created_at    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_models_owner ON models(owner_id);
CREATE INDEX idx_models_visibility ON models(visibility);