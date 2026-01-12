CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,

    chat_id BIGINT NOT NULL,

    sender VARCHAR(255) NOT NULL,
    recipient VARCHAR(255) NOT NULL,

    content VARCHAR(4000) NOT NULL,

    type VARCHAR(255) NOT NULL,

    created_at TIMESTAMP NOT NULL,

    is_read BOOLEAN NOT NULL,

    CONSTRAINT fk_messages_chat
        FOREIGN KEY (chat_id)
        REFERENCES chats(id)
        ON DELETE CASCADE
);
