CREATE TABLE chats (
    id BIGSERIAL PRIMARY KEY,
    chat_id VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE chat_participants (
    chat_id_fk BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    PRIMARY KEY (chat_id_fk, username),
    CONSTRAINT fk_chat_participants_chat
        FOREIGN KEY (chat_id_fk)
        REFERENCES chats(id)
        ON DELETE CASCADE
);
