package org.example;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class DatabaseManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/Books";
    private static final String USER = "postgres";
    private static final String PASS = "qwerty1963.";

    public static void initialize() throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Authors");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO Authors (name, country) VALUES " +
                        "('Ф. Достоевский', 'Россия')," +
                        "('Л. Толстой', 'Россия')," +
                        "('М. Булгаков', 'Россия')");
            }

            rs = stmt.executeQuery("SELECT COUNT(*) FROM Genres");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO Genres (name) VALUES " +
                        "('Роман'), ('Фантастика'), ('История')");
            }

            rs = stmt.executeQuery("SELECT COUNT(*) FROM Publishers");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO Publishers (name) VALUES " +
                        "('Эксмо'), ('АСТ'), ('Азбука')");
            }

            rs = stmt.executeQuery("SELECT COUNT(*) FROM Books");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("INSERT INTO Books " +
                        "(title, description, price, publication_date, author_id, publisher_id, genre_id, isbn, pages, image_url) VALUES " +
                        "('Преступление и наказание', 'Роман о нравственном выборе', 25.00, '1866-01-01', 1, 1, 1, '9781234567890', 672, " +
                        "'https://upload.wikimedia.org/wikipedia/commons/5/5f/Crimeandpunishmentcover.png')," +
                        "('Война и мир', 'Эпопея о 1812 году', 33.00, '1869-01-01', 2, 2, 3, '9781234567891', 1225, " +
                        "'https://upload.wikimedia.org/wikipedia/commons/1/15/War_and_Peace_cover.jpg')," +
                        "('Мастер и Маргарита', 'Мистика и философия', 40.00, '1967-01-01', 3, 3, 2, '9781234567892', 416, " +
                        "'https://upload.wikimedia.org/wikipedia/commons/e/ed/The_Master_and_Margarita_book_cover.jpg')");

            }
        }
    }

    public static boolean emailExists(String email) {
        String sql = "SELECT 1 FROM Customers WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Ошибка при проверке email: " + e.getMessage());
            return false;
        }
    }

    public static boolean registerUser(String username, String email, String passwordHash) {
        String sql = "INSERT INTO Customers (username, email, password_hash, registration_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, passwordHash);
            pstmt.setDate(4, Date.valueOf(LocalDate.now()));
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    public static boolean loginUser(String email, String passwordHash) {
        String sql = "SELECT * FROM Customers WHERE email = ? AND password_hash = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, passwordHash);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Ошибка входа: " + e.getMessage());
            return false;
        }
    }

    public static Integer getCustomerIdByEmail(String email) {
        String sql = "SELECT customer_id FROM Customers WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("customer_id");
        } catch (SQLException e) {
            System.err.println("Ошибка поиска ID пользователя: " + e.getMessage());
        }
        return null;
    }

    public static List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT b.book_id, b.title, b.description, b.price, b.publication_date, " +
                "a.name AS author_name, p.name AS publisher_name, g.name AS genre_name, " +
                "b.isbn, b.pages, b.image_url " +
                "FROM Books b " +
                "LEFT JOIN Authors a ON b.author_id = a.author_id " +
                "LEFT JOIN Publishers p ON b.publisher_id = p.publisher_id " +
                "LEFT JOIN Genres g ON b.genre_id = g.genre_id";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        String.valueOf(rs.getDate("publication_date")),
                        rs.getString("author_name"),
                        rs.getString("publisher_name"),
                        rs.getString("genre_name"),
                        rs.getString("isbn"),
                        rs.getInt("pages"),
                        rs.getString("image_url")
                );
                books.add(book);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка загрузки книг: " + e.getMessage());
        }
        return books;
    }

    public static Set<Integer> getPurchasedBookIds(int customerId) {
        Set<Integer> purchased = new HashSet<>();
        String sql = "SELECT DISTINCT book_id FROM Order_Details od " +
                "JOIN Orders o ON od.order_id = o.order_id " +
                "WHERE o.customer_id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                purchased.add(rs.getInt("book_id"));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения купленных книг: " + e.getMessage());
        }
        return purchased;
    }

    public static boolean placeOrder(int customerId, int bookId, double unitPrice) {
        String insertOrder = "INSERT INTO Orders (customer_id, order_date, total_amount) VALUES (?, ?, ?) RETURNING order_id";
        String insertDetail = "INSERT INTO Order_Details (order_id, book_id, unit_price) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrder);
                 PreparedStatement detailStmt = conn.prepareStatement(insertDetail)) {

                orderStmt.setInt(1, customerId);
                orderStmt.setDate(2, Date.valueOf(LocalDate.now()));
                orderStmt.setDouble(3, unitPrice);

                ResultSet rs = orderStmt.executeQuery();
                if (rs.next()) {
                    int orderId = rs.getInt(1);

                    detailStmt.setInt(1, orderId);
                    detailStmt.setInt(2, bookId);
                    detailStmt.setDouble(3, unitPrice);
                    detailStmt.executeUpdate();

                    conn.commit();
                    return true;
                }
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Ошибка заказа: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
        return false;
    }

    public static List<String> getPurchasedBookDetails(int customerId) {
        List<String> purchases = new ArrayList<>();
        String sql = "SELECT b.title, a.name AS author_name, b.price, o.order_date " +
                "FROM Order_Details od " +
                "JOIN Orders o ON od.order_id = o.order_id " +
                "JOIN Books b ON od.book_id = b.book_id " +
                "LEFT JOIN Authors a ON b.author_id = a.author_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String line = String.format("📚 %s — %s | %.2f$ | %s",
                        rs.getString("title"),
                        rs.getString("author_name"),
                        rs.getDouble("price"),
                        rs.getDate("order_date").toString()
                );
                purchases.add(line);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении заказов: " + e.getMessage());
        }
        return purchases;
    }
    public static List<String> getReviewsForBook(int bookId) {
        List<String> reviews = new ArrayList<>();
        String sql = "SELECT c.username, r.rating, r.comment, r.review_date " +
                "FROM Reviews r JOIN Customers c ON r.customer_id = c.customer_id " +
                "WHERE r.book_id = ? ORDER BY r.review_date DESC";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String line = String.format("⭐ %d — %s (%s)\n%s",
                        rs.getInt("rating"),
                        rs.getString("username"),
                        rs.getDate("review_date"),
                        rs.getString("comment"));
                reviews.add(line);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка загрузки отзывов: " + e.getMessage());
        }
        return reviews;
    }
    public static boolean saveReview(int customerId, int bookId, int rating, String comment, LocalDate date) {
        String sql = "INSERT INTO Reviews (customer_id, book_id, rating, comment, review_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            stmt.setInt(2, bookId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            stmt.setDate(5, Date.valueOf(date));
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения отзыва: " + e.getMessage());
            return false;
        }
    }

}
