CREATE TABLE comments (
                          id         BIGSERIAL PRIMARY KEY,
                          model_id   BIGINT        NOT NULL REFERENCES models(id) ON DELETE CASCADE,
                          author_id  BIGINT        NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
                          content    VARCHAR(1000) NOT NULL,
                          created_at TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_comments_model_created ON comments(model_id, created_at);