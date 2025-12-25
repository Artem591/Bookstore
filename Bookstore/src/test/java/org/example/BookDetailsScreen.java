package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class BookDetailsScreen {

    public static void show(Stage stage, Book book) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label(book.getTitle());
        Label author = new Label("Автор: " + book.getAuthor());
        Label publisher = new Label("Издательство: " + book.getPublisher());
        Label price = new Label("Цена: " + String.format("%.2f₽", book.getPrice()));
        Label genre = new Label("Жанр: " + book.getGenre());
        Label date = new Label("Дата публикации: " + book.getPublicationDate());
        Label pages = new Label("Страниц: " + book.getPages());
        Label isbnLabel = new Label("ISBN: " + book.getIsbn());


        if (book.getImageUrl() != null && !book.getImageUrl().isBlank()) {
            try {
                Image image;
                if (book.getImageUrl().startsWith("http")) {
                    image = new Image(book.getImageUrl(), 150, 200, true, true);
                } else {
                    image = new Image(BookDetailsScreen.class.getResourceAsStream("/" + book.getImageUrl()), 150, 200, true, true);
                }
                ImageView imageView = new ImageView(image);
                layout.getChildren().add(imageView);
            } catch (Exception e) {
                System.out.println("Ошибка загрузки изображения: " + e.getMessage());
            }
        }

        Label description = new Label("Описание:");
        Label descText = new Label(book.getDescription());
        descText.setWrapText(true);

        Button reviewButton = new Button("Оставить отзыв");
        reviewButton.setOnAction(e -> {
            Integer customerId = LoginSession.getCustomerId();
            if (customerId != null) {
                ReviewScreen.show(new Stage(), customerId, book);
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Ошибка входа");
                alert.setHeaderText(null);
                alert.setContentText("Для написания отзыва необходимо войти в аккаунт.");
                alert.showAndWait();
            }
        });


        Label reviewHeader = new Label("Отзывы:");
        List<String> reviews = DatabaseManager.getReviewsForBook(book.getId());
        VBox reviewBox = new VBox(5);
        if (reviews.isEmpty()) {
            reviewBox.getChildren().add(new Label("Пока нет отзывов."));
        } else {
            for (String review : reviews) {
                reviewBox.getChildren().add(new Label(review));
            }
        }

        Button close = new Button("Закрыть");
        close.setOnAction(e -> stage.close());

        layout.getChildren().addAll(title, author, publisher, price, genre, date, pages, isbnLabel,
                description, descText, reviewButton, reviewHeader, reviewBox, close);

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 500, 600);
        stage.setScene(scene);
        stage.setTitle("Информация о книге");
        stage.show();
    }
}