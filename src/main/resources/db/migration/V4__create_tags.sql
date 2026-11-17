CREATE TABLE tags(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE model_tags(
    model_id BIGINT NOT NULL REFERENCES models(id) ON DELETE CASCADE,
    tag_id BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE ,
    PRIMARY KEY (model_id, tag_id)
);

CREATE INDEX idx_model_tags_tag ON model_tags(tag_id);
