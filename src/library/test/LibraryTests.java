package library.test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Fine;
import library.model.FinePolicy;
import library.model.LibraryRules;
import library.model.Loan;
import library.model.Member;
import library.model.StaffFinePolicy;
import library.model.StandardFinePolicy;
import library.model.StudentFinePolicy;
import library.service.Library;

public class LibraryTests {
    private static final LocalDate DAY1 = LocalDate.of(2026, 1, 1);

    private static Library lib;
    private static Member ana;

    private static int passed = 0;
    private static int failed = 0;

    private static void setUp() {
        lib = new Library();
        lib.addBook("111", "Dune", "Frank Herbert", 2);
        lib.addBook("222", "Emma", "Jane Austen", 1);
        ana = lib.registerMember("Ana", "ana@example.com");
    }

    static void addBookSetsAvailableCopies() {
        assertEquals(2, lib.getBook("111").getCopiesAvailable());
    }

    static void addDuplicateIsbnAddsCopies() {
        lib.addBook("111", "Dune", "Frank Herbert", 3);
        assertEquals(5, lib.getBook("111").getCopiesTotal());
        assertEquals(5, lib.getBook("111").getCopiesAvailable());
    }

    static void zeroCopiesRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> lib.addBook("333", "Bad", "Nobody", 0));
    }

    static void searchByTitleIgnoresCase() {
        List<Book> found = lib.searchBooks("dUnE");
        assertEquals(1, found.size());
        assertEquals("111", found.get(0).getIsbn());
    }

    static void searchByAuthor() {
        List<Book> found = lib.searchBooks("austen");
        assertEquals(1, found.size());
        assertEquals("222", found.get(0).getIsbn());
    }

    static void searchWithNoMatchReturnsEmptyList() {
        assertTrue(lib.searchBooks("zebra").isEmpty());
    }

    static void memberIdsAreSequential() {
        Member ben = lib.registerMember("Ben", "ben@example.com");
        assertEquals(1, ana.getMemberId());
        assertEquals(2, ben.getMemberId());
    }

    static void unknownMemberCannotCheckout() {
        assertThrows(LibraryException.class, () -> lib.checkoutBook("111", 99, DAY1));
    }

    static void checkoutReducesCopiesAndSetsDueDate() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        assertEquals(1, lib.getBook("111").getCopiesAvailable());
        assertEquals(DAY1.plusDays(LibraryRules.LOAN_DAYS), loan.getDueDate());
    }

    static void unknownBookCannotBeCheckedOut() {
        assertThrows(LibraryException.class, () -> lib.checkoutBook("999", 1, DAY1));
    }

    static void checkoutFailsWhenNoCopiesLeft() {
        lib.checkoutBook("222", 1, DAY1);
        Member ben = lib.registerMember("Ben", "ben@example.com");
        assertThrows(LibraryException.class,
                () -> lib.checkoutBook("222", ben.getMemberId(), DAY1));
    }

    static void loanLimitEnforced() {
        fillLoanLimit();
        assertThrows(LibraryException.class, () -> lib.checkoutBook("111", 1, DAY1));
    }

    static void returnFreesLoanSlot() {
        Loan first = fillLoanLimit();
        lib.returnBook(first.getLoanId(), DAY1.plusDays(1));
        lib.checkoutBook("111", 1, DAY1.plusDays(1));
        assertEquals(LibraryRules.MAX_LOANS, ana.getActiveLoans().size());
    }

    private static Loan fillLoanLimit() {
        Loan first = null;
        for (int i = 0; i < LibraryRules.MAX_LOANS; i++) {
            lib.addBook("B" + i, "Title " + i, "Author", 1);
            Loan loan = lib.checkoutBook("B" + i, 1, DAY1);
            if (first == null) {
                first = loan;
            }
        }
        return first;
    }

    static void onTimeReturnHasNoFine() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        Optional<Fine> fine = lib.returnBook(loan.getLoanId(), DAY1.plusDays(10));
        assertTrue(fine.isEmpty());
        assertEquals(2, lib.getBook("111").getCopiesAvailable());
        assertTrue(ana.getActiveLoans().isEmpty());
    }

    static void returnOnDueDateHasNoFine() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        assertTrue(lib.returnBook(loan.getLoanId(), loan.getDueDate()).isEmpty());
    }

    static void returnOneDayLateCostsOneQuarter() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        Fine fine = lib.returnBook(loan.getLoanId(), loan.getDueDate().plusDays(1)).get();
        assertEquals(0.25, fine.getAmount());
    }

    static void lateReturnCreatesFine() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        Fine fine = lib.returnBook(loan.getLoanId(), LocalDate.of(2026, 1, 25)).get();
        assertEquals(10 * LibraryRules.FINE_PER_DAY, fine.getAmount());
        assertEquals(2.50, ana.unpaidTotal());
    }

    static void doubleReturnRejected() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        lib.returnBook(loan.getLoanId(), DAY1);
        assertThrows(LibraryException.class, () -> lib.returnBook(loan.getLoanId(), DAY1));
    }

    static void unknownLoanReturnRejected() {
        assertThrows(LibraryException.class, () -> lib.returnBook(99, DAY1));
    }

    static void unpaidFineBlocksCheckout() {
        makeAnaOweFine();
        assertThrows(LibraryException.class,
                () -> lib.checkoutBook("222", 1, LocalDate.of(2026, 1, 26)));
    }

    static void payingFineRestoresBorrowing() {
        Fine fine = makeAnaOweFine();
        lib.payFine(fine.getFineId());
        assertEquals(0.0, ana.unpaidTotal());
        assertTrue(ana.canBorrow());
        assertTrue(lib.checkoutBook("222", 1, LocalDate.of(2026, 1, 26)) != null);
    }

    static void payingFineTwiceRejected() {
        Fine fine = makeAnaOweFine();
        lib.payFine(fine.getFineId());
        assertThrows(LibraryException.class, () -> lib.payFine(fine.getFineId()));
    }

    static void unknownFinePaymentRejected() {
        assertThrows(LibraryException.class, () -> lib.payFine(99));
    }

    private static Fine makeAnaOweFine() {
        Loan loan = lib.checkoutBook("111", 1, DAY1);
        return lib.returnBook(loan.getLoanId(), LocalDate.of(2026, 1, 25)).get();
    }

    static void policiesChargeDifferentFinesThroughOneInterface() {
        FinePolicy[] policies = {
            new StandardFinePolicy(), new StudentFinePolicy(), new StaffFinePolicy()
        };
        double[] expected = { 2.50, 1.25, 0.0 };
        for (int i = 0; i < policies.length; i++) {
            assertEquals(expected[i], policies[i].calculateFine(10));
        }
    }

    static void policyNamesIdentifyEachPolicy() {
        assertEquals("Standard", new StandardFinePolicy().getName());
        assertEquals("Student", new StudentFinePolicy().getName());
        assertEquals("Staff", new StaffFinePolicy().getName());
    }

    static void roundToCentsRoundsHalfCentsUp() {
        assertEquals(0.13, FinePolicy.roundToCents(0.125));
    }

    static void memberWithoutPolicyUsesStandardPolicy() {
        assertEquals("Standard", ana.getFinePolicy().getName());
    }

    static void studentMemberPaysHalfTheFine() {
        Member ben = lib.registerMember("Ben", "ben@example.com", new StudentFinePolicy());
        Loan loan = lib.checkoutBook("111", ben.getMemberId(), DAY1);
        Fine fine = lib.returnBook(loan.getLoanId(), LocalDate.of(2026, 1, 25)).get();
        assertEquals(1.25, fine.getAmount());
    }

    static void staffMemberIsNeverFined() {
        Member cy = lib.registerMember("Cy", "cy@example.com", new StaffFinePolicy());
        Loan loan = lib.checkoutBook("111", cy.getMemberId(), DAY1);
        assertTrue(lib.returnBook(loan.getLoanId(), LocalDate.of(2026, 1, 25)).isEmpty());
        assertEquals(0.0, cy.unpaidTotal());
        assertTrue(cy.canBorrow());
    }

    private static void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("expected true");
        }
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(double expected, double actual) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static void run(String name, Runnable test) {
        setUp();
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + t.getMessage());
        }
    }

    public static void main(String[] args) {
        run("addBookSetsAvailableCopies", LibraryTests::addBookSetsAvailableCopies);
        run("addDuplicateIsbnAddsCopies", LibraryTests::addDuplicateIsbnAddsCopies);
        run("zeroCopiesRejected", LibraryTests::zeroCopiesRejected);
        run("searchByTitleIgnoresCase", LibraryTests::searchByTitleIgnoresCase);
        run("searchByAuthor", LibraryTests::searchByAuthor);
        run("searchWithNoMatchReturnsEmptyList", LibraryTests::searchWithNoMatchReturnsEmptyList);
        run("memberIdsAreSequential", LibraryTests::memberIdsAreSequential);
        run("unknownMemberCannotCheckout", LibraryTests::unknownMemberCannotCheckout);
        run("checkoutReducesCopiesAndSetsDueDate", LibraryTests::checkoutReducesCopiesAndSetsDueDate);
        run("unknownBookCannotBeCheckedOut", LibraryTests::unknownBookCannotBeCheckedOut);
        run("checkoutFailsWhenNoCopiesLeft", LibraryTests::checkoutFailsWhenNoCopiesLeft);
        run("loanLimitEnforced", LibraryTests::loanLimitEnforced);
        run("returnFreesLoanSlot", LibraryTests::returnFreesLoanSlot);
        run("onTimeReturnHasNoFine", LibraryTests::onTimeReturnHasNoFine);
        run("returnOnDueDateHasNoFine", LibraryTests::returnOnDueDateHasNoFine);
        run("returnOneDayLateCostsOneQuarter", LibraryTests::returnOneDayLateCostsOneQuarter);
        run("lateReturnCreatesFine", LibraryTests::lateReturnCreatesFine);
        run("doubleReturnRejected", LibraryTests::doubleReturnRejected);
        run("unknownLoanReturnRejected", LibraryTests::unknownLoanReturnRejected);
        run("unpaidFineBlocksCheckout", LibraryTests::unpaidFineBlocksCheckout);
        run("payingFineRestoresBorrowing", LibraryTests::payingFineRestoresBorrowing);
        run("payingFineTwiceRejected", LibraryTests::payingFineTwiceRejected);
        run("unknownFinePaymentRejected", LibraryTests::unknownFinePaymentRejected);
        run("policiesChargeDifferentFinesThroughOneInterface", LibraryTests::policiesChargeDifferentFinesThroughOneInterface);
        run("policyNamesIdentifyEachPolicy", LibraryTests::policyNamesIdentifyEachPolicy);
        run("roundToCentsRoundsHalfCentsUp", LibraryTests::roundToCentsRoundsHalfCentsUp);
        run("memberWithoutPolicyUsesStandardPolicy", LibraryTests::memberWithoutPolicyUsesStandardPolicy);
        run("studentMemberPaysHalfTheFine", LibraryTests::studentMemberPaysHalfTheFine);
        run("staffMemberIsNeverFined", LibraryTests::staffMemberIsNeverFined);

        System.out.println();
        System.out.println("Ran " + (passed + failed) + " tests: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
