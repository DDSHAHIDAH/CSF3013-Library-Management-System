
package lms.models;

/**
 * Represents a book in the Library Management System.
 *
 * Stores the ISBN, title, author, category, and availability.
 * Book records are shared by the Linked List, BST, and
 * Borrowing and Recommendation modules.
 *
 * ISBN values are validated and stored in a standard format
 * without spaces or hyphens.
 */
public class Book {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_AUTHOR_LENGTH = 100;
    private static final int MAX_CATEGORY_LENGTH = 50;

    private final String isbn;
    private final String title;
    private final String author;
    private final String category;
    private boolean available;

    /**
     * Creates a new book after validating its information.
     *
     * The ISBN must be a valid ISBN-10 or ISBN-13.
     * New books are available for borrowing by default.
     *
     * @throws IllegalArgumentException if any field is invalid.
     */
    public Book(String isbn, String title,
                String author, String category) {

        this.isbn = validateIsbn(isbn);

        this.title = requireText(
            title, "Title", MAX_TITLE_LENGTH
        );

        this.author = requireText(
            author, "Author", MAX_AUTHOR_LENGTH
        );

        this.category = requireText(
            category, "Category", MAX_CATEGORY_LENGTH
        );

        this.available = true;
    }

    /**
     * Validates a text field and checks its maximum length.
     *
     * Removes unnecessary spaces at the beginning and end
     * before storing the value.
     */
    private static String requireText(
            String value, String fieldName, int maxLength) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be empty."
            );
        }

        String cleaned = value.trim();

        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + maxLength + " characters."
            );
        }

        return cleaned;
    }

    /**
     * Validates and normalizes an ISBN.
     *
     * Accepts ISBN values containing digits, spaces,
     * and hyphens. ISBN-10 may end with the letter X.
     *
     * The normalized ISBN is checked using the
     * appropriate checksum algorithm.
     *
     * @return Valid ISBN without spaces or hyphens.
     */
    public static String validateIsbn(String value) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "ISBN cannot be empty."
            );
        }

        String input = value.trim();

        if (!input.matches("[0-9Xx\\s-]+")) {
            throw new IllegalArgumentException(
                "ISBN contains invalid characters."
            );
        }

        String normalized = input
            .replaceAll("[\\s-]", "")
            .toUpperCase();

        if (normalized.length() == 10) {

            if (!isValidIsbn10(normalized)) {
                throw new IllegalArgumentException(
                    "Invalid ISBN-10 or checksum."
                );
            }

        } else if (normalized.length() == 13) {

            if (!isValidIsbn13(normalized)) {
                throw new IllegalArgumentException(
                    "Invalid ISBN-13 or checksum."
                );
            }

        } else {

            throw new IllegalArgumentException(
                "ISBN must contain 10 or 13 characters."
            );
        }

        return normalized;
    }

    /**
     * Verifies the ISBN-10 checksum.
     *
     * Each digit is multiplied by a descending weight
     * from 10 to 1. The final sum must be divisible by 11.
     *
     * The letter X represents the value 10 and is
     * only allowed as the final ISBN-10 character.
     */
    private static boolean isValidIsbn10(String isbn) {

        if (!isbn.matches("[0-9]{9}[0-9X]")) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 10; i++) {

            char character = isbn.charAt(i);

            int digit = character == 'X'
                ? 10
                : character - '0';

            sum += digit * (10 - i);
        }

        return sum % 11 == 0;
    }

    /**
     * Verifies the ISBN-13 checksum.
     *
     * Digits are multiplied alternately by 1 and 3.
     * A valid ISBN-13 produces a sum divisible by 10.
     */
    private static boolean isValidIsbn13(String isbn) {

        if (!isbn.matches("[0-9]{13}")) {
            return false;
        }

        // ISBN-13 must use the 978 or 979 prefix.
        if (!isbn.startsWith("978")
                && !isbn.startsWith("979")) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 13; i++) {

            int digit = isbn.charAt(i) - '0';

            int weight = (i % 2 == 0) ? 1 : 3;

            sum += digit * weight;
        }

        return sum % 10 == 0;
    }

    /**
     * Returns the normalized ISBN.
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * Returns the book title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the author's name.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Returns the book category.
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns true when the book is available.
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Updates the availability of the book.
     *
     * false indicates a borrowed book.
     * true indicates an available book.
     *
     * Borrowing and returning operations will be
     * validated by the Borrowing Service.
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Returns formatted book information for the console.
     */
    @Override
    public String toString() {

        String status = available ? "Available" : "Borrowed";

        return "ISBN     : " + isbn
                + "\nTitle    : " + title
                + "\nAuthor   : " + author
                + "\nCategory : " + category
                + "\nStatus   : " + status;
    }
}