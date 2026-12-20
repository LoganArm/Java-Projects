package library.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Fine;
import library.model.FinePolicy;
import library.model.LibraryRules;
import library.model.Loan;
import library.model.Member;
import library.model.StandardFinePolicy;

public class Library {
    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final Map<Integer, Loan> loans = new LinkedHashMap<>();
    private final Map<Integer, Fine> fines = new LinkedHashMap<>();
    private int nextMemberId = 1;
    private int nextLoanId = 1;
    private int nextFineId = 1;

    public final Book addBook(String isbn, String title, String author, int copies) {
        final Book existing = books.get(isbn);
        if (existing != null) {
            if (copies < 1) {
                throw new IllegalArgumentException("copies must be at least 1");
            }
            existing.addCopies(copies);
            return existing;
        }
        final Book book = new Book(isbn, title, author, copies);
        books.put(isbn, book);
        return book;
    }

    public List<Book> searchBooks(String query) {
        final String q = query.toLowerCase();
        final List<Book> found = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase().contains(q)
                    || book.getAuthor().toLowerCase().contains(q)) {
                found.add(book);
            }
        }
        return found;
    }

    public final Member registerMember(String name, String email) {
        return registerMember(name, email, new StandardFinePolicy());
    }

    public final Member registerMember(String name, String email, FinePolicy policy) {
        final Member member = new Member(nextMemberId++, name, email, policy);
        members.put(member.getMemberId(), member);
        return member;
    }

    private Member findMember(int memberId) {
        final Member member = members.get(memberId);
        if (member == null) {
            throw new LibraryException("Unknown member: " + memberId);
        }
        return member;
    }

    public final Loan checkoutBook(String isbn, int memberId) {
        return checkoutBook(isbn, memberId, LocalDate.now());
    }

    public final Loan checkoutBook(String isbn, int memberId, LocalDate onDate) {
        final Member member = findMember(memberId);
        final Book book = books.get(isbn);
        if (book == null) {
            throw new LibraryException("Unknown book: " + isbn);
        }
        if (member.unpaidTotal() > 0) {
            throw new LibraryException("Member has unpaid fines");
        }
        if (member.getActiveLoans().size() >= LibraryRules.MAX_LOANS) {
            throw new LibraryException("Member has reached the loan limit");
        }
        if (!book.isAvailable()) {
            throw new LibraryException("No copies available");
        }
        final Loan loan = new Loan(nextLoanId++, book, member, onDate,
                onDate.plusDays(LibraryRules.LOAN_DAYS));
        book.takeCopy();
        member.addLoan(loan);
        loans.put(loan.getLoanId(), loan);
        return loan;
    }

    public final Optional<Fine> returnBook(int loanId) {
        return returnBook(loanId, LocalDate.now());
    }

    public final Optional<Fine> returnBook(int loanId, LocalDate onDate) {
        final Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new LibraryException("Unknown loan: " + loanId);
        }
        if (loan.isReturned()) {
            throw new LibraryException("Loan already returned");
        }
        loan.markReturned(onDate);
        loan.getBook().returnCopy();
        loan.getMember().removeLoan(loan);
        final int daysLate = loan.daysOverdue(onDate);
        if (daysLate == 0) {
            return Optional.empty();
        }

        final double amount = loan.getMember().getFinePolicy().calculateFine(daysLate);
        if (amount <= 0) {
            return Optional.empty();
        }
        final Fine fine = new Fine(nextFineId++, loan.getMember(), loan, amount);
        fines.put(fine.getFineId(), fine);
        loan.getMember().addFine(fine);
        return Optional.of(fine);
    }

    public final Fine payFine(int fineId) {
        final Fine fine = fines.get(fineId);
        if (fine == null) {
            throw new LibraryException("Unknown fine: " + fineId);
        }
        if (fine.isPaid()) {
            throw new LibraryException("Fine already paid");
        }
        fine.markPaid();
        return fine;
    }

    public Book getBook(String isbn) { return books.get(isbn); }
    public Member getMember(int memberId) { return members.get(memberId); }
    public Loan getLoan(int loanId) { return loans.get(loanId); }
    public Fine getFine(int fineId) { return fines.get(fineId); }
}
