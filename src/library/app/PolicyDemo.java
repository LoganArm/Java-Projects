package library.app;

import java.time.LocalDate;

import library.model.Fine;
import library.model.FinePolicy;
import library.model.Loan;
import library.model.Member;
import library.model.StaffFinePolicy;
import library.model.StudentFinePolicy;
import library.service.Library;

public class PolicyDemo {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook("111", "Dune", "Frank Herbert", 3);

        Member[] members = {
            lib.registerMember("Ana", "ana@example.com"),
            lib.registerMember("Ben", "ben@example.com", new StudentFinePolicy()),
            lib.registerMember("Cy", "cy@example.com", new StaffFinePolicy())
        };

        LocalDate checkoutDate = LocalDate.of(2026, 1, 1);
        for (Member member : members) {
            Loan loan = lib.checkoutBook("111", member.getMemberId(), checkoutDate);
            LocalDate returned = loan.getDueDate().plusDays(10);

            FinePolicy policy = member.getFinePolicy();
            double fee = policy.calculateFine(10);

            lib.returnBook(loan.getLoanId(), returned);
            System.out.printf("%-4s %-9s policy, 10 days late: $%.2f%n",
                    member.getName(), policy.getName(), fee);
        }
    }
}
