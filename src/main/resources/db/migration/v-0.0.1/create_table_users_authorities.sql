CREATE TABLE IF NOT EXISTS users_authorities (
    user_id BIGINT,
    authority_id BIGINT,
    PRIMARY KEY (user_id, authority_id),
    CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_authority_id FOREIGN KEY (authority_id) REFERENCES authorities(id)
);