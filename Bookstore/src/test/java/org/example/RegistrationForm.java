package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class RegistrationForm extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Регистрация / Вход");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        Label modeLabel = new Label("Режим:");
        ToggleGroup modeGroup = new ToggleGroup();
        RadioButton registerRadio = new RadioButton("Регистрация");
        RadioButton loginRadio = new RadioButton("Вход");
        registerRadio.setToggleGroup(modeGroup);
        loginRadio.setToggleGroup(modeGroup);
        registerRadio.setSelected(true);

        Label userLabel = new Label("Имя пользователя:");
        TextField userInput = new TextField();
        userInput.setPromptText("Введите имя пользователя");

        Label emailLabel = new Label("Email:");
        TextField emailInput = new TextField();
        emailInput.setPromptText("Введите email");

        Label passLabel = new Label("Пароль:");
        PasswordField passInput = new PasswordField();
        passInput.setPromptText("Введите пароль");

        Button actionButton = new Button("Зарегистрироваться");
        Label messageLabel = new Label();

        grid.add(modeLabel, 0, 0);
        grid.add(registerRadio, 1, 0);
        grid.add(loginRadio, 2, 0);
        grid.add(userLabel, 0, 1);
        grid.add(userInput, 1, 1, 2, 1);
        grid.add(emailLabel, 0, 2);
        grid.add(emailInput, 1, 2, 2, 1);
        grid.add(passLabel, 0, 3);
        grid.add(passInput, 1, 3, 2, 1);
        grid.add(actionButton, 1, 4);
        grid.add(messageLabel, 1, 5, 2, 1);

        loginRadio.setOnAction(e -> {
            userInput.setVisible(false);
            userLabel.setVisible(false);
            actionButton.setText("Войти");
        });

        registerRadio.setOnAction(e -> {
            userInput.setVisible(true);
            userLabel.setVisible(true);
            actionButton.setText("Зарегистрироваться");
        });

        actionButton.setOnAction(e -> {
            String username = userInput.getText().trim();
            String email = emailInput.getText().trim();
            String password = passInput.getText();

            if (email.isEmpty() || password.isEmpty() || (registerRadio.isSelected() && username.isEmpty())) {
                messageLabel.setText("Заполните все поля!");
                return;
            }

            String passwordHash = hashPassword(password);

            try {
                if (registerRadio.isSelected()) {
                    if (DatabaseManager.emailExists(email)) {
                        messageLabel.setText("Email уже зарегистрирован");
                        return;
                    }

                    if (DatabaseManager.registerUser(username, email, passwordHash)) {
                        int id = DatabaseManager.getCustomerIdByEmail(email);
                        LoginSession.setCustomerId(id);
                        Stage currentStage = (Stage) messageLabel.getScene().getWindow();
                        BookstoreScreen.show(currentStage, email);
                    } else {
                        messageLabel.setText("Ошибка регистрации");
                    }
                } else {
                    if (DatabaseManager.loginUser(email, passwordHash)) {
                        int id = DatabaseManager.getCustomerIdByEmail(email);
                        LoginSession.setCustomerId(id);
                        Stage currentStage = (Stage) messageLabel.getScene().getWindow();
                        BookstoreScreen.show(currentStage, email);
                    } else {
                        messageLabel.setText("Неверный email или пароль");
                    }
                }
            } catch (Exception ex) {
                messageLabel.setText("Ошибка базы данных");
                ex.printStackTrace();
            }
        });

        Scene scene = new Scene(grid, 450, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хеширования пароля", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
