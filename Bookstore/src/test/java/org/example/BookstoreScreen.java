package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;
import java.util.stream.Collectors;

public class BookstoreScreen {

    public static void show(Stage stage, String email) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Добро пожаловать в книжный магазин!");
        layout.getChildren().add(welcomeLabel);

        Integer customerId = DatabaseManager.getCustomerIdByEmail(email);
        if (customerId == null) {
            layout.getChildren().add(new Label("Ошибка: пользователь не найден."));
            return;
        }

        List<Book> allBooks = DatabaseManager.getAllBooks();
        Set<Integer> purchasedBookIds = DatabaseManager.getPurchasedBookIds(customerId);


        TextField searchField = new TextField();
        searchField.setPromptText("Введите название книги");

        Set<String> genres = allBooks.stream()
                .map(Book::getGenre)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(TreeSet::new));
        ComboBox<String> genreBox = new ComboBox<>();
        genreBox.getItems().add("Все жанры");
        genreBox.getItems().addAll(genres);
        genreBox.getSelectionModel().selectFirst();

        Button refreshButton = new Button("Обновить");
        HBox filterRow = new HBox(10, searchField, genreBox, refreshButton);
        layout.getChildren().add(filterRow);

        VBox booksContainer = new VBox(10);
        layout.getChildren().add(booksContainer);

        Runnable updateBooks = () -> {
            booksContainer.getChildren().clear();
            String query = searchField.getText().toLowerCase();
            String selectedGenre = genreBox.getValue();

            List<Book> filtered = allBooks.stream()
                    .filter(book -> book.getTitle().toLowerCase().contains(query))
                    .filter(book -> selectedGenre.equals("Все жанры") || selectedGenre.equals(book.getGenre()))
                    .collect(Collectors.toList());

            for (Book book : filtered) {
                HBox bookRow = new HBox(10);
                bookRow.setPadding(new Insets(5));


                ImageView imageView = null;
                if (book.getImageUrl() != null && !book.getImageUrl().isBlank()) {
                    try {
                        Image img;
                        if (book.getImageUrl().startsWith("http")) {
                            img = new Image(book.getImageUrl(), 80, 100, true, true);
                        } else {
                            img = new Image(BookstoreScreen.class.getResourceAsStream("/" + book.getImageUrl()), 80, 100, true, true);
                        }
                        imageView = new ImageView(img);
                    } catch (Exception e) {
                        System.out.println("Ошибка загрузки миниатюры: " + e.getMessage());
                    }
                }

                Label bookLabel = new Label(book.toDisplayString());

                Button detailsButton = new Button("Подробнее");
                detailsButton.setOnAction(e -> BookDetailsScreen.show(new Stage(), book));

                Button buyButton = new Button("Купить");
                if (purchasedBookIds.contains(book.getId())) {
                    buyButton.setDisable(true);
                    buyButton.setText("Уже куплено");
                }

                buyButton.setOnAction(e -> {
                    boolean success = DatabaseManager.placeOrder(customerId, book.getId(), book.getPrice());
                    Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
                    alert.setTitle(success ? "Покупка" : "Ошибка");
                    alert.setHeaderText(null);
                    alert.setContentText(success ?
                            "Вы купили: " + book.getTitle() + " (" + book.getPrice() + "$)" :
                            "Не удалось оформить заказ");
                    alert.showAndWait();
                    if (success) {
                        buyButton.setDisable(true);
                        buyButton.setText("Уже куплено");
                    }
                });

                if (imageView != null) {
                    bookRow.getChildren().add(imageView);
                }
                bookRow.getChildren().addAll(bookLabel, detailsButton, buyButton);
                booksContainer.getChildren().add(bookRow);
            }
        };

        refreshButton.setOnAction(e -> updateBooks.run());
        searchField.setOnAction(e -> updateBooks.run());
        genreBox.setOnAction(e -> updateBooks.run());

        updateBooks.run();

        Button historyButton = new Button("Мои заказы");
        historyButton.setOnAction(e -> OrderHistoryScreen.show(new Stage(), customerId));
        layout.getChildren().add(historyButton);

        Button exitButton = new Button("Выйти");
        exitButton.setOnAction(e -> stage.close());
        layout.getChildren().add(exitButton);

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 700, 600);
        stage.setScene(scene);
        stage.setTitle("Магазин книг");
        stage.show();
    }
}