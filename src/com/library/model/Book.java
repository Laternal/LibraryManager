package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(int id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
        borrowed = false;
        borrowerName = "";
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("Book is already borrowed by " + borrowerName + ".");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        borrowerName = name.trim();
        borrowed = true;
    }

    @Override
    public void returnItem() {
        borrowerName = "";
        borrowed = false;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getDetails() {
        String status = "Available";
        if (borrowed) {
            status = "Borrowed by " + borrowerName;
        }
        return "Book: " + getTitle() + " by " + author + " (" + getYear() + "), " + genre + ", " + status;
    }
}
