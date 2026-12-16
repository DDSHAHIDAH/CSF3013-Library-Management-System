
package lms.services;

import lms.models.Book;
import lms.structures.BookLinkedList;
import lms.structures.BookBST;

/**
 * Manages book inventory operations in the Library Management System.
 *
 * Coordinates the Linked List and Binary Search Tree (BST)
 * to ensure both structures contain the same book records.
 *
 * Handles book insertion, deletion, searching, ISBN validation,
 * inventory retrieval, and consistency checking.
 */
public class BookService {

    private final BookLinkedList bookList;
    private final BookBST bookBST;

    /**
     * Creates a BookService with an empty Linked List and BST.
     *
     * Both structures are managed through this service
     * to maintain consistent book records.
     */
    public BookService() {
        bookList = new BookLinkedList();
        bookBST = new BookBST();
    }

    /**
     * Adds a new book to the inventory.
     *
     * The Book constructor has already validated and
     * normalized the ISBN before this method is called.
     *
     * Duplicate ISBN values are rejected. The same Book
     * object is inserted into both the BST and Linked List.
     *
     * @param book Book object to add.
     * @return true if successfully added, otherwise false.
     */
    public boolean addBook(Book book) {

        if (book == null) {
            System.out.println("Error: Book cannot be null.");
            return false;
        }

        String isbn = book.getIsbn();

        if (bookBST.search(isbn) != null) {
            System.out.println("Error: ISBN already exists.");
            return false;
        }

        boolean inserted = bookBST.insert(book);

        if (!inserted) {
            System.out.println("Error: Failed to add book.");
            return false;
        }

        try {
            bookList.addLast(book);

        } catch (RuntimeException exception) {

            // Restore the original BST state if insertion fails.
            bookBST.delete(isbn);

            throw exception;
        }

        System.out.println("Book added successfully.");
        return true;
    }

    /**
     * Removes an existing book using its ISBN.
     *
     * The ISBN is validated and normalized before searching.
     * Borrowed books cannot be removed from the inventory.
     *
     * Both the BST and Linked List are updated to keep
     * their records consistent.
     *
     * @param isbn ISBN of the book to remove.
     * @return true if successfully removed, otherwise false.
     */
    public boolean removeBook(String isbn) {

        String normalizedIsbn;

        try {
            normalizedIsbn = Book.validateIsbn(isbn);

        } catch (IllegalArgumentException exception) {
            System.out.println("Error: " + exception.getMessage());
            return false;
        }

        Book book = bookBST.search(normalizedIsbn);

        if (book == null) {
            System.out.println("Error: Book not found.");
            return false;
        }

        if (!book.isAvailable()) {
            System.out.println(
                "Error: Borrowed books cannot be removed."
            );
            return false;
        }

        boolean removedFromBST = bookBST.delete(normalizedIsbn);

        if (!removedFromBST) {
            System.out.println("Error: Failed to remove book.");
            return false;
        }

        boolean removedFromList = bookList.removeByIsbn(
            normalizedIsbn
        );

        if (!removedFromList) {

            // Restore the BST entry if Linked List deletion fails.
            bookBST.insert(book);

            System.out.println(
                "Error: Inventory synchronization failed."
            );

            return false;
        }

        System.out.println("Book removed successfully.");
        return true;
    }

    /**
     * Searches for a book using its ISBN.
     *
     * Accepts ISBN-10 or ISBN-13 with optional spaces
     * and hyphens.
     *
     * The ISBN is normalized before the BST search.
     * Invalid ISBN values return null without crashing.
     *
     * @param isbn ISBN to search for.
     * @return Matching Book, or null if not found or invalid.
     */
    public Book searchBook(String isbn) {

        try {
            String normalizedIsbn = Book.validateIsbn(isbn);

            return bookBST.search(normalizedIsbn);

        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public BookBST.SearchResult searchBookWithMetrics(String isbn) {

        String normalizedIsbn = Book.validateIsbn(isbn);

        return bookBST.searchWithMetrics(normalizedIsbn);
    }

    /**
     * Displays every book stored in the Linked List.
     *
     * Books are displayed in their insertion order.
     */
    public void displayBooks() {
        bookList.displayBooks();
    }

    /**
     * Displays books using BST in-order traversal.
     *
     * The traversal produces ascending ISBN order
     * based on String comparison.
     */
    public void displayBooksInOrder() {
        bookBST.displayInOrder();
    }

    /**
     * Returns all book references as an array.
     *
     * The Sorting and Binary Search modules will use
     * this array without changing Linked List node order.
     *
     * @return Array containing the current book records.
     */
    public Book[] getBooksArray() {
        return bookList.toArray();
    }

    /**
     * Returns the total number of books in the inventory.
     *
     * @return Number of book records.
     */
    public int getTotalBooks() {
        return bookList.size();
    }

    /**
     * Checks whether the inventory contains any books.
     *
     * @return true if no books are stored.
     */
    public boolean isEmpty() {
        return bookList.isEmpty();
    }

    /**
     * Verifies consistency between the Linked List and BST.
     *
     * First compares the number of records in both structures.
     * Then checks whether every Linked List book matches
     * the same object stored in the BST.
     *
     * @return true if both structures are consistent.
     */
    public boolean isInventoryConsistent() {

        if (bookList.size() != bookBST.size()) {
            return false;
        }

        Book[] books = bookList.toArray();

        for (Book book : books) {

            Book indexedBook = bookBST.search(
                book.getIsbn()
            );

            if (indexedBook != book) {
                return false;
            }
        }

        return true;
    }

    /**
     * Displays the number of book records in each structure.
     *
     * Also shows whether the Linked List and BST contain
     * consistent records.
     *
     * Useful for functional testing and project observation.
     */
    public void displayInventoryStatus() {

        System.out.println("\nInventory Status");

        System.out.println(
            "Linked List Books: " + bookList.size()
        );

        System.out.println(
            "BST Books        : " + bookBST.size()
        );

        if (isInventoryConsistent()) {

            System.out.println(
                "Consistency      : PASSED"
            );

        } else {

            System.out.println(
                "Consistency      : FAILED"
            );
        }
    }
}