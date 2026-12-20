package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Member {
    private final int memberId;
    private final String name;
    private final String email;
    private final FinePolicy finePolicy;
    private final List<Loan> activeLoans = new ArrayList<>();
    private final List<Fine> fines = new ArrayList<>();

    public Member(int memberId, String name, String email) {
        this(memberId, name, email, new StandardFinePolicy());
    }

    public Member(int memberId, String name, String email, FinePolicy finePolicy) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.finePolicy = finePolicy;
    }

    public double unpaidTotal() {
        double sum = 0;
        for (Fine fine : fines) {
            if (!fine.isPaid()) {
                sum += fine.getAmount();
            }
        }
        return Math.round(sum * 100) / 100.0;
    }

    public boolean canBorrow() {
        return activeLoans.size() < LibraryRules.MAX_LOANS && unpaidTotal() == 0;
    }

    public void addLoan(Loan loan) { activeLoans.add(loan); }

    public void removeLoan(Loan loan) { activeLoans.remove(loan); }

    public void addFine(Fine fine) { fines.add(fine); }

    public int getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public FinePolicy getFinePolicy() { return finePolicy; }
    public List<Loan> getActiveLoans() { return Collections.unmodifiableList(activeLoans); }
    public List<Fine> getFines() { return Collections.unmodifiableList(fines); }

    @Override
    public String toString() {
        return "#" + memberId + " " + name + " <" + email + ">";
    }
}
