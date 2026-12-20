package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class Loan {
    private final int loanId;
    private final Book book;
    private final Member member;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(int loanId, Book book, Member member, LocalDate checkoutDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.book = book;
        this.member = member;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public int daysOverdue(LocalDate onDate) {
        LocalDate end = (returnDate != null) ? returnDate : onDate;
        return (int) Math.max(ChronoUnit.DAYS.between(dueDate, end), 0);
    }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
    }

    public int getLoanId() { return loanId; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    @Override
    public String toString() {
        return "Loan " + loanId + ": " + book.getTitle() + " -> " + member.getName()
                + " (due " + dueDate + (isReturned() ? ", returned " + returnDate : "") + ")";
    }
}
