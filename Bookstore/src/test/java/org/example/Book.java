package org.example;

public class Book {
    private int id;
    private String title;
    private String description;
    private double price;
    private String publicationDate;
    private String author;
    private String publisher;
    private String genre;
    private String isbn;
    private int pages;
    private String imageUrl;

    public Book(int id, String title, String description, double price,
                String publicationDate, String author, String publisher,
                String genre, String isbn, int pages, String imageUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.publicationDate = publicationDate;
        this.author = author;
        this.publisher = publisher;
        this.genre = genre;
        this.isbn = isbn;
        this.pages = pages;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getPublicationDate() { return publicationDate; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
    public String getGenre() { return genre; }
    public String getIsbn() { return isbn; }
    public int getPages() { return pages; }
    public String getImageUrl() { return imageUrl; }

    public String toDisplayString() {
        return String.format("%s\nАвтор: %s\nЦена: %.2f$", title, author, price);
    }
}
