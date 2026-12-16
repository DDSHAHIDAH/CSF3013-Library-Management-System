
package lms.structures;

import lms.models.Book;

/**
 * Implements a Binary Search Tree for library books.
 *
 * Books are organized by ISBN.
 * Supports insertion, searching, deletion, and
 * in-order traversal.
 *
 * Also provides a comparison counter for BST Search.
 */
public class BookBST {

    /**
     * Represents one node in the BST.
     */
    private static class Node {

        private Book book;
        private Node left;
        private Node right;

        private Node(Book book) {
            this.book = book;
        }
    }

    /**
     * Stores the result of a BST search.
     */
    public static class SearchResult {

        private final Book book;
        private final long comparisons;

        private SearchResult(
                Book book,
                long comparisons) {

            this.book = book;
            this.comparisons = comparisons;
        }

        /**
         * Returns the matching book, or null.
         */
        public Book getBook() {
            return book;
        }

        /**
         * Returns the number of nodes examined.
         */
        public long getComparisons() {
            return comparisons;
        }

        /**
         * Checks whether the book was found.
         */
        public boolean isFound() {
            return book != null;
        }
    }

    private Node root;
    private int size;

    /**
     * Creates an empty BST.
     */
    public BookBST() {
        root = null;
        size = 0;
    }

    /**
     * Inserts a book into the BST.
     *
     * Duplicate ISBN values are not allowed.
     *
     * @return true if the book was inserted.
     */
    public boolean insert(Book book) {

        if (book == null) {
            throw new IllegalArgumentException(
                "Book cannot be null."
            );
        }

        if (root == null) {

            root = new Node(book);
            size++;

            return true;
        }

        Node current = root;

        while (true) {

            int comparison = book.getIsbn().compareTo(
                current.book.getIsbn()
            );

            if (comparison == 0) {
                return false;
            }

            if (comparison < 0) {

                if (current.left == null) {

                    current.left = new Node(book);
                    size++;

                    return true;
                }

                current = current.left;

            } else {

                if (current.right == null) {

                    current.right = new Node(book);
                    size++;

                    return true;
                }

                current = current.right;
            }
        }
    }

    /**
     * Searches for a book by ISBN.
     *
     * Uses the same BST traversal as searchWithMetrics().
     *
     * Average Time: O(log n)
     * Worst Time: O(n)
     */
    public Book search(String isbn) {
        return searchWithMetrics(isbn).getBook();
    }

    /**
     * Searches for a book and counts ISBN comparisons.
     *
     * Each visited node counts as one comparison.
     *
     * Average Time: O(log n)
     * Worst Time: O(n)
     *
     * @param isbn ISBN to search for.
     * @return Search result with comparison count.
     */
    public SearchResult searchWithMetrics(String isbn) {

        String target = Book.validateIsbn(isbn);

        Node current = root;
        long comparisons = 0;

        while (current != null) {

            comparisons++;

            int comparison = target.compareTo(
                current.book.getIsbn()
            );

            if (comparison == 0) {

                return new SearchResult(
                    current.book,
                    comparisons
                );
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return new SearchResult(
            null,
            comparisons
        );
    }

    /**
     * Deletes a book from the BST using its ISBN.
     *
     * Handles nodes with zero, one, or two children.
     *
     * @return true if a book was deleted.
     */
    public boolean delete(String isbn) {

        String target = Book.validateIsbn(isbn);

        if (search(target) == null) {
            return false;
        }

        root = deleteNode(root, target);
        size--;

        return true;
    }

    /**
     * Removes a node while maintaining BST order.
     */
    private Node deleteNode(
            Node node,
            String isbn) {

        if (node == null) {
            return null;
        }

        int comparison = isbn.compareTo(
            node.book.getIsbn()
        );

        if (comparison < 0) {

            node.left = deleteNode(
                node.left,
                isbn
            );

        } else if (comparison > 0) {

            node.right = deleteNode(
                node.right,
                isbn
            );

        } else {

            // Case 1: No left child.
            if (node.left == null) {
                return node.right;
            }

            // Case 2: No right child.
            if (node.right == null) {
                return node.left;
            }

            // Case 3: Node has two children.
            // Find the smallest book in the right subtree.
            Node successor = findMinimum(node.right);

            node.book = successor.book;

            // Remove the successor from its old position.
            node.right = deleteNode(
                node.right,
                successor.book.getIsbn()
            );
        }

        return node;
    }

    /**
     * Finds the node with the smallest ISBN
     * in a given subtree.
     */
    private Node findMinimum(Node node) {

        Node current = node;

        while (current.left != null) {
            current = current.left;
        }

        return current;
    }

    /**
     * Displays books in ascending ISBN order.
     *
     * Uses in-order traversal: Left, Root, Right.
     *
     * Time Complexity: O(n)
     */
    public void displayInOrder() {

        if (isEmpty()) {

            System.out.println(
                "BST is empty. No books to display."
            );

            return;
        }

        System.out.println("\nBST IN-ORDER BOOK LIST");
        System.out.println("-----------------------------");

        inOrderTraversal(root);
    }

    /**
     * Recursively visits nodes in ascending ISBN order.
     */
    private void inOrderTraversal(Node node) {

        if (node == null) {
            return;
        }

        inOrderTraversal(node.left);

        System.out.println(node.book);
        System.out.println("-----------------------------");

        inOrderTraversal(node.right);
    }

    /**
     * Returns the number of books in the BST.
     */
    public int size() {
        return size;
    }

    /**
     * Checks whether the BST is empty.
     */
    public boolean isEmpty() {
        return size == 0;
    }
}
