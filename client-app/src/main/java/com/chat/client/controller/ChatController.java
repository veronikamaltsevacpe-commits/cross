package com.chat.client.controller;

import com.chat.client.service.WebSocketService;
import com.chat.common.dto.AuthResponse;
import com.chat.common.dto.MessageDto;
import com.chat.common.dto.MessageType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;

@Slf4j
public class ChatController {

    @FXML
    private VBox messageContainer;

    @FXML
    private TextField recipientField;

    @FXML
    private TextArea messageField;

    @FXML
    private Button sendButton;

    @FXML
    private Label statusLabel;

    private WebSocketService webSocketService;
    private AuthResponse authResponse;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public void initialize(AuthResponse authResponse) {
        this.authResponse = authResponse;
        statusLabel.setText("Підключення...");

        String wsUrl = "ws://localhost:8082/ws";

        webSocketService = new WebSocketService(wsUrl);
        webSocketService.connect(
                authResponse.getToken(),
                this::handleIncomingMessage
        );

        sendButton.setOnAction(event -> sendMessage());

        messageField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && event.isControlDown()) {
                sendMessage();
                event.consume();
            }
        });

        statusLabel.setText("Підключено як: " + authResponse.getUsername());
    }

    private void sendMessage() {
        String recipient = recipientField.getText().trim();
        String content = messageField.getText().trim();

        if (recipient.isEmpty() || content.isEmpty()) {
            return;
        }

        MessageDto message = MessageDto.builder()
                .recipient(recipient)
                .content(content)
                .type(MessageType.TEXT)
                .build();

        webSocketService.sendPrivateMessage(message);

        Platform.runLater(() -> {
            displayMessage(message, true);
            messageField.clear();
        });
    }

    private void handleIncomingMessage(MessageDto message) {
        Platform.runLater(() -> displayMessage(message, false));
    }

    private void displayMessage(MessageDto message, boolean isSent) {
        String time = message.getCreatedAt() != null
                ? message.getCreatedAt().format(formatter)
                : "--:--";

        String sender = isSent ? "Ви" : message.getSender();
        String style = isSent
                ? "-fx-background-color: #dcf8c6;"
                : "-fx-background-color: #ffffff;";

        Label messageLabel = new Label(
                String.format("[%s] %s: %s", time, sender, message.getContent())
        );

        messageLabel.setStyle(style + " -fx-padding: 10; -fx-border-radius: 5;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(600);

        messageContainer.getChildren().add(messageLabel);
    }
}
