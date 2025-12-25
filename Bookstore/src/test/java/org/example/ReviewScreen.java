package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ReviewScreen {

    public static void show(Stage stage, int customerId, Book book) {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));

        Label title = new Label("Оставьте отзыв на: " + book.getTitle());

        Label ratingLabel = new Label("Оценка (1-5):");
        Spinner<Integer> ratingSpinner = new Spinner<>(1, 5, 5);

        Label commentLabel = new Label("Комментарий:");
        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Введите ваш отзыв здесь...");
        commentArea.setWrapText(true);

        Button submit = new Button("Отправить отзыв");
        submit.setOnAction(e -> {
            int rating = ratingSpinner.getValue();
            String comment = commentArea.getText().trim();

            boolean success = DatabaseManager.saveReview(customerId, book.getId(), rating, comment, LocalDate.now());

            Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(success ? "Отзыв сохранён" : "Ошибка");
            alert.setContentText(success ? "Спасибо за отзыв!" : "Ошибка при сохранении отзыва.");
            alert.showAndWait();

            if (success) stage.close();
        });

        layout.getChildren().addAll(title, ratingLabel, ratingSpinner, commentLabel, commentArea, submit);

        Scene scene = new Scene(layout, 400, 300);
        stage.setScene(scene);
        stage.setTitle("Оставить отзыв");
        stage.show();
    }
}
