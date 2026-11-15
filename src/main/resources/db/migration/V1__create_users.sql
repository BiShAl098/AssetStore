CREATE TABLE users(
    id BIGSERIAL PRIMARY KEY ,
    username VARCHAR(50) NOT NULL UNIQUE ,
    email VARCHAR(255) NOT NULL UNIQUE ,
    passowrd_hash VARCHAR(255) NOT NULL ,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    bio TEXT,
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
)

