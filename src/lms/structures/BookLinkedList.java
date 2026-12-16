
package lms.structures;

import lms.models.Book;

/**
 * Stores book records using a custom Singly Linked List.
 *
 * Each node contains a Book object and a reference
 * to the next node in the list.
 *
 * This class supports insertion, deletion, searching,
 * traversal, and conversion to an array.
 *
 * The Linked List acts as the main book inventory.
 */
public class BookLinkedList {

    /**
     * Represents one node in the Linked List.
     *
     * A node stores a Book object and points
     * to the next node in the list.
     */
    private static class Node {

        Book book;
        Node next;

        Node(Book book) {
            this.book = book;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * Creates an empty Linked List.
     *
     * Initially, both head and tail are null
     * because no book records exist.
     */
    public BookLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Adds a new book to the end of the Linked List.
     *
     * The tail reference allows insertion without
     * traversing the entire list.
     *
     * Time Complexity: O(1).
     *
     * @param book Book object to insert.
     */
    public void addLast(Book book) {

        if (book == null) {
            throw new IllegalArgumentException(
                "Book cannot be null."
            );
        }

        Node newNode = new Node(book);

        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    /**
     * Searches for a book using its ISBN.
     *
     * Starts at the head and checks each node
     * until a matching ISBN is found.
     *
     * Time Complexity: O(n).
     *
     * @param isbn ISBN to search for.
     * @return Matching Book or null if not found.
     */
    public Book findByIsbn(String isbn) {

        if (isbn == null || isbn.trim().isEmpty()) {
            return null;
        }

        String target = isbn.trim();
        Node current = head;

        while (current != null) {

            if (current.book.getIsbn().equals(target)) {
                return current.book;
            }

            current = current.next;
        }

        return null;
    }

    /**
     * Removes a book from the Linked List by ISBN.
     *
     * Handles removal from the beginning, middle,
     * and end of the list while updating head,
     * tail, and size when necessary.
     *
     * Time Complexity: O(n).
     *
     * @param isbn ISBN of the book to remove.
     * @return true if removed, otherwise false.
     */
    public boolean removeByIsbn(String isbn) {

        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }

        String target = isbn.trim();

        if (isEmpty()) {
            return false;
        }

        if (head.book.getIsbn().equals(target)) {

            head = head.next;
            size--;

            if (head == null) {
                tail = null;
            }

            return true;
        }

        Node previous = head;
        Node current = head.next;

        while (current != null) {

            if (current.book.getIsbn().equals(target)) {

                previous.next = current.next;

                if (current == tail) {
                    tail = previous;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }

    /**
     * Displays every book stored in the Linked List.
     *
     * Traverses from head to tail and prints
     * each Book using its toString() method.
     *
     * Time Complexity: O(n).
     */
    public void displayBooks() {

        if (isEmpty()) {
            System.out.println("No books available.");
            return;
        }

        Node current = head;
        int number = 1;

        System.out.println("\nBook Inventory");
        System.out.println("--------------");

        while (current != null) {

            System.out.println("\nBook #" + number);
            System.out.println(current.book);

            current = current.next;
            number++;
        }

        System.out.println("\nTotal Books: " + size);
    }

    /**
     * Converts the Linked List into a Book array.
     *
     * The Sorting module will use the returned
     * array for Bubble Sort and Merge Sort.
     *
     * Changing the array order does not change
     * the original Linked List node order.
     *
     * Time Complexity: O(n).
     *
     * @return Array containing all Book references.
     */
    public Book[] toArray() {

        Book[] books = new Book[size];

        Node current = head;
        int index = 0;

        while (current != null) {

            books[index] = current.book;

            current = current.next;
            index++;
        }

        return books;
    }

    /**
     * Checks whether the Linked List is empty.
     *
     * Time Complexity: O(1).
     *
     * @return true if empty, otherwise false.
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the total number of stored books.
     *
     * Time Complexity: O(1).
     *
     * @return Number of books.
     */
    public int size() {
        return size;
    }
}