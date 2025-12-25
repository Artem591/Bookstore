package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class OrderHistoryScreen {

    public static void show(Stage stage, int customerId) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("История заказов:");
        layout.getChildren().add(title);

        List<String> orderDetails = DatabaseManager.getPurchasedBookDetails(customerId);
        if (orderDetails.isEmpty()) {
            layout.getChildren().add(new Label("У вас пока нет покупок."));
        } else {
            for (String line : orderDetails) {
                layout.getChildren().add(new Label(line));
            }
        }

        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(e -> stage.close());
        layout.getChildren().add(closeButton);

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Мои заказы");
        stage.show();
    }
}