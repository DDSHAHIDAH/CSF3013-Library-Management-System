
package tests;

import lms.models.Book;
import lms.services.BookService;
import lms.structures.BookBST;
import lms.structures.BookLinkedList;

/**
 * Performs automated tests for the Book Management module.
 *
 * Covers ISBN validation, book operations, Linked List,
 * BST, inventory consistency, and invalid input handling.
 *
 * Each test uses independent data to prevent interference.
 */
public class BookManagementTest {

    private static int passed = 0;
    private static int failed = 0;

    /**
     * Runs all test categories and displays the results.
     */
    public static void main(String[] args) {

        System.out.println("BOOK MANAGEMENT TESTS");
        System.out.println("-----------------------------");

        testBookValidation();
        testIsbn10Validation();
        testIsbn13Validation();
        testIsbnNormalization();
        testTextLengthValidation();

        testDuplicateIsbn();
        testBookNotFound();
        testEmptyStructures();
        testLinkedListDeletion();
        testBSTDeletion();
        testBorrowedBookRemoval();
        testInventoryConsistency();
        testBSTOrdering();
        testServiceIsbnValidation();

        System.out.println("\nTEST SUMMARY");
        System.out.println("-----------------------------");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total : " + (passed + failed));

        if (failed == 0) {
            System.out.println("All tests passed.");
        } else {
            System.out.println("Some tests failed.");
            System.exit(1);
        }
    }

    /**
     * Creates a checksum-valid ISBN-13 for testing.
     *
     * The sequence number is used to create different
     * ordering keys for Linked List and BST operations.
     *
     * These are synthetic test identifiers, not claims
     * that the ISBNs belong to published books.
     */
    private static String testIsbn(int sequence) {

        if (sequence < 0 || sequence > 999) {
            throw new IllegalArgumentException(
                "Test sequence must be between 0 and 999."
            );
        }

        String first12 = String.format(
            "978000000%03d", sequence
        );

        int sum = 0;

        for (int i = 0; i < first12.length(); i++) {

            int digit = first12.charAt(i) - '0';
            int weight = (i % 2 == 0) ? 1 : 3;

            sum += digit * weight;
        }

        int checkDigit = (10 - (sum % 10)) % 10;

        return first12 + checkDigit;
    }

    /**
     * Creates a Book using a checksum-valid test ISBN.
     */
    private static Book createBook(int sequence) {

        return new Book(
            testIsbn(sequence),
            "Test Book " + sequence,
            "Test Author",
            "Programming"
        );
    }

    /**
     * Displays whether a test condition passes or fails.
     */
    private static void check(
            String name, boolean condition) {

        if (condition) {

            passed++;
            System.out.println("[PASS] " + name);

        } else {

            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    /**
     * Checks whether invalid input throws an exception.
     *
     * Runnable allows different invalid operations
     * to be tested using the same helper method.
     */
    private static boolean rejects(Runnable operation) {

        try {

            operation.run();
            return false;

        } catch (IllegalArgumentException exception) {

            return true;
        }
    }

    /**
     * Tests null, empty, and whitespace book fields.
     */
    private static void testBookValidation() {

        check("Empty ISBN rejected",
            rejects(() -> new Book(
                "", "Java", "Author", "Programming"
            ))
        );

        check("Null title rejected",
            rejects(() -> new Book(
                testIsbn(100), null,
                "Author", "Programming"
            ))
        );

        check("Whitespace title rejected",
            rejects(() -> new Book(
                testIsbn(100), "   ",
                "Author", "Programming"
            ))
        );

        check("Empty author rejected",
            rejects(() -> new Book(
                testIsbn(100), "Java",
                "", "Programming"
            ))
        );

        check("Empty category rejected",
            rejects(() -> new Book(
                testIsbn(100), "Java",
                "Author", ""
            ))
        );

        check("Null ISBN rejected",
            rejects(() -> Book.validateIsbn(null))
        );
    }

    /**
     * Tests ISBN-10 format and checksum validation.
     */
    private static void testIsbn10Validation() {

        check("Valid ISBN-10 accepted",
            Book.validateIsbn("0132350882")
                .equals("0132350882")
        );

        check("ISBN-10 ending with X accepted",
            Book.validateIsbn("080442957X")
                .equals("080442957X")
        );

        check("Lowercase x normalized",
            Book.validateIsbn("080442957x")
                .equals("080442957X")
        );

        check("Invalid ISBN-10 checksum rejected",
            rejects(() ->
                Book.validateIsbn("0132350883")
            )
        );

        check("ISBN-10 with X in middle rejected",
            rejects(() ->
                Book.validateIsbn("01323X0882")
            )
        );

        check("Invalid ISBN-10 length rejected",
            rejects(() ->
                Book.validateIsbn("123456789")
            )
        );
    }

    /**
     * Tests ISBN-13 format, prefix, and checksum.
     */
    private static void testIsbn13Validation() {

        check("Valid ISBN-13 accepted",
            Book.validateIsbn("9780134685991")
                .equals("9780134685991")
        );

        check("Invalid ISBN-13 checksum rejected",
            rejects(() ->
                Book.validateIsbn("9780134685992")
            )
        );

        check("Invalid ISBN-13 prefix rejected",
            rejects(() ->
                Book.validateIsbn("1234567890128")
            )
        );

        check("ISBN with letters rejected",
            rejects(() ->
                Book.validateIsbn("978ABC4685991")
            )
        );

        check("Short ISBN rejected",
            rejects(() ->
                Book.validateIsbn("89878997")
            )
        );

        check("Long ISBN rejected",
            rejects(() ->
                Book.validateIsbn("978013468599112")
            )
        );
    }

    /**
     * Tests removal of spaces and hyphens from ISBN.
     */
    private static void testIsbnNormalization() {

        check("Hyphenated ISBN normalized",
            Book.validateIsbn("978-0-13-468599-1")
                .equals("9780134685991")
        );

        check("ISBN with spaces normalized",
            Book.validateIsbn("978 0 13 468599 1")
                .equals("9780134685991")
        );

        check("Leading and trailing spaces removed",
            Book.validateIsbn("  9780134685991  ")
                .equals("9780134685991")
        );

        Book book = new Book(
            "978-0-13-468599-1",
            "Effective Java",
            "Joshua Bloch",
            "Programming"
        );

        check("Book stores normalized ISBN",
            book.getIsbn().equals("9780134685991")
        );
    }

    /**
     * Tests maximum allowed lengths for text fields.
     */
    private static void testTextLengthValidation() {

        check("Title over 200 characters rejected",
            rejects(() -> new Book(
                testIsbn(100),
                "A".repeat(201),
                "Author",
                "Programming"
            ))
        );

        check("Author over 100 characters rejected",
            rejects(() -> new Book(
                testIsbn(100),
                "Test Book",
                "A".repeat(101),
                "Programming"
            ))
        );

        check("Category over 50 characters rejected",
            rejects(() -> new Book(
                testIsbn(100),
                "Test Book",
                "Author",
                "A".repeat(51)
            ))
        );

        check("Maximum title length accepted",
            new Book(
                testIsbn(100),
                "A".repeat(200),
                "Author",
                "Programming"
            ).getTitle().length() == 200
        );

        check("Unnecessary text spaces trimmed",
            new Book(
                testIsbn(100),
                "  Java Basics  ",
                "Author",
                "Programming"
            ).getTitle().equals("Java Basics")
        );
    }

    /**
     * Ensures duplicate ISBNs are not added to inventory.
     */
    private static void testDuplicateIsbn() {

        BookService service = new BookService();

        boolean first = service.addBook(createBook(100));

        boolean second = service.addBook(createBook(100));

        check("First insertion succeeds", first);

        check("Duplicate ISBN rejected", !second);

        check("Duplicate does not change size",
            service.getTotalBooks() == 1
        );

        BookService normalizedService = new BookService();

        normalizedService.addBook(new Book(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            "Programming"
        ));

        boolean duplicate = normalizedService.addBook(
            new Book(
                "978-0-13-468599-1",
                "Duplicate Book",
                "Test Author",
                "Programming"
            )
        );

        check("Normalized duplicate ISBN rejected",
            !duplicate
        );

        check("Normalized duplicate keeps one record",
            normalizedService.getTotalBooks() == 1
        );
    }

    /**
     * Tests searching and removing missing books.
     */
    private static void testBookNotFound() {

        BookService service = new BookService();

        check("Missing book search returns null",
            service.searchBook(testIsbn(999)) == null
        );

        check("Missing book removal rejected",
            !service.removeBook(testIsbn(999))
        );
    }

    /**
     * Tests operations on empty data structures.
     */
    private static void testEmptyStructures() {

        BookLinkedList list = new BookLinkedList();
        BookBST bst = new BookBST();

        String isbn = testIsbn(100);

        check("New Linked List is empty",
            list.isEmpty()
        );

        check("New BST is empty",
            bst.isEmpty()
        );

        check("Empty list has zero records",
            list.size() == 0
        );

        check("Empty BST has zero records",
            bst.size() == 0
        );

        check("Empty list search returns null",
            list.findByIsbn(isbn) == null
        );

        check("Empty BST search returns null",
            bst.search(isbn) == null
        );

        check("Empty list deletion rejected",
            !list.removeByIsbn(isbn)
        );

        check("Empty BST deletion rejected",
            !bst.delete(isbn)
        );

        check("Empty list converts to empty array",
            list.toArray().length == 0
        );
    }

    /**
     * Tests Linked List deletion at different positions.
     */
    private static void testLinkedListDeletion() {

        BookLinkedList list = new BookLinkedList();

        list.addLast(createBook(100));
        list.addLast(createBook(200));
        list.addLast(createBook(300));

        check("Remove first node",
            list.removeByIsbn(testIsbn(100))
        );

        check("First node removed correctly",
            list.findByIsbn(testIsbn(100)) == null
        );

        check("Remove last node",
            list.removeByIsbn(testIsbn(300))
        );

        check("Last node removed correctly",
            list.findByIsbn(testIsbn(300)) == null
        );

        check("Remove only remaining node",
            list.removeByIsbn(testIsbn(200))
        );

        check("List becomes empty",
            list.isEmpty() && list.size() == 0
        );

        list.addLast(createBook(400));

        check("Insert after removing all nodes",
            list.size() == 1
                && list.findByIsbn(testIsbn(400)) != null
        );
    }

    /**
     * Tests BST deletion for leaf, one-child,
     * two-child, and root nodes.
     */
    private static void testBSTDeletion() {

        BookBST bst = new BookBST();

        int[] values = {
            500, 300, 700, 200, 400, 600, 800
        };

        for (int value : values) {
            bst.insert(createBook(value));
        }

        check("Delete leaf node",
            bst.delete(testIsbn(200))
                && bst.search(testIsbn(200)) == null
        );

        check("Delete node with one child",
            bst.delete(testIsbn(300))
                && bst.search(testIsbn(300)) == null
                && bst.search(testIsbn(400)) != null
        );

        check("Delete node with two children",
            bst.delete(testIsbn(700))
                && bst.search(testIsbn(700)) == null
                && bst.search(testIsbn(600)) != null
                && bst.search(testIsbn(800)) != null
        );

        check("Delete root with two children",
            bst.delete(testIsbn(500))
                && bst.search(testIsbn(500)) == null
        );

        check("BST size updated correctly",
            bst.size() == 3
        );
    }

    /**
     * Ensures that borrowed books cannot be removed.
     */
    private static void testBorrowedBookRemoval() {

        BookService service = new BookService();

        Book book = createBook(100);

        service.addBook(book);
        book.setAvailable(false);

        boolean removed = service.removeBook(
            book.getIsbn()
        );

        check("Borrowed book removal rejected",
            !removed
        );

        check("Borrowed book remains in inventory",
            service.searchBook(book.getIsbn()) == book
        );

        check("Inventory remains consistent",
            service.isInventoryConsistent()
        );
    }

    /**
     * Verifies that Linked List and BST stay synchronized.
     */
    private static void testInventoryConsistency() {

        BookService service = new BookService();

        service.addBook(createBook(100));
        service.addBook(createBook(200));
        service.addBook(createBook(300));

        check("Consistent after insertion",
            service.isInventoryConsistent()
        );

        service.removeBook(testIsbn(200));

        check("Consistent after deletion",
            service.isInventoryConsistent()
        );

        check("Correct inventory size",
            service.getTotalBooks() == 2
        );
    }

    /**
     * Tests searching and ordering relationships in BST.
     */
    private static void testBSTOrdering() {

        BookBST bst = new BookBST();

        bst.insert(createBook(500));
        bst.insert(createBook(300));
        bst.insert(createBook(700));

        check("Smaller ISBN can be found",
            bst.search(testIsbn(300)) != null
        );

        check("Root ISBN can be found",
            bst.search(testIsbn(500)) != null
        );

        check("Larger ISBN can be found",
            bst.search(testIsbn(700)) != null
        );

        check("BST contains three nodes",
            bst.size() == 3
        );
    }

    /**
     * Tests ISBN validation and normalization in BookService.
     */
    private static void testServiceIsbnValidation() {

        BookService service = new BookService();

        Book book = new Book(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            "Programming"
        );

        service.addBook(book);

        check("Search accepts hyphenated ISBN",
            service.searchBook("978-0-13-468599-1")
                == book
        );

        check("Search accepts ISBN with spaces",
            service.searchBook("978 0 13 468599 1")
                == book
        );

        check("Invalid ISBN search returns null",
            service.searchBook("89878997") == null
        );

        check("Invalid ISBN removal rejected",
            !service.removeBook("89878997")
        );

        check("Remove using hyphenated ISBN",
            service.removeBook("978-0-13-468599-1")
        );

        check("Book removed from inventory",
            service.searchBook("9780134685991") == null
        );

        check("Inventory consistent after normalized deletion",
            service.isInventoryConsistent()
        );
    }
}
