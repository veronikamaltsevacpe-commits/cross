package com.chat.client.controller;

import com.chat.client.service.AuthService;
import com.chat.common.dto.AuthRequest;
import com.chat.common.dto.AuthResponse;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Label statusLabel;

    private static final String API_BASE_URL = "http://localhost:8081";

    private final AuthService authService =
            new AuthService(API_BASE_URL);

    @FXML
    public void initialize() {
        loginButton.setOnAction(event -> handleLogin());
        registerButton.setOnAction(event -> handleRegister());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (!validateInput(username, password)) {
            return;
        }

        try {
            AuthRequest request = new AuthRequest();
            request.setUsername(username);
            request.setPassword(password);

            AuthResponse response = authService.login(request);

            log.info("Login successful: {}", username);
            openChatWindow(response);

        } catch (Exception e) {
            log.error("Login failed", e);
            statusLabel.setText("Невірний логін або пароль");
        }
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (!validateInput(username, password)) {
            return;
        }

        try {
            AuthRequest request = new AuthRequest();
            request.setUsername(username);
            request.setPassword(password);

            AuthResponse response = authService.register(request);

            log.info("Registration successful: {}", username);
            openChatWindow(response);

        } catch (Exception e) {
            log.error("Registration failed", e);
            statusLabel.setText("Не вдалося зареєструватися");
        }
    }

    private boolean validateInput(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Заповніть всі поля");
            return false;
        }

        if (username.length() < 3 || password.length() < 4) {
            statusLabel.setText("Занадто короткі дані");
            return false;
        }

        return true;
    }

    private void openChatWindow(AuthResponse authResponse) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("/chat.fxml"));

            Scene scene = new Scene(loader.load(), 800, 600);

            ChatController controller = loader.getController();
            controller.initialize(authResponse);

            Stage stage =
                    (Stage) loginButton.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Chat — " + authResponse.getUsername());

        } catch (Exception e) {
            log.error("Failed to open chat window", e);
            statusLabel.setText("Помилка відкриття чату");
        }
    }
}
