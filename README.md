# Library Management System

Application Development Project (Java): tracks books, members, checkouts, and fines.

## Folder layout

The folders must match the package names, so keep this structure exactly.

```
src/
  library/
    app/         PolicyDemo.java
    exception/   LibraryException.java
    model/       Book.java  Fine.java  LibraryRules.java  Loan.java  Member.java
                 FinePolicy.java  StandardFinePolicy.java  StudentFinePolicy.java  StaffFinePolicy.java
    service/     Library.java
    test/        LibraryTests.java
```

| Package | Purpose |
| --- | --- |
| `library.model` | Data classes (`Book`, `Member`, `Loan`, `Fine`), the shared rule constants (`LibraryRules`), and the fine policies |
| `library.service` | `Library`, the one class that carries out every action and enforces the rules |
| `library.exception` | `LibraryException`, thrown when a rule is broken |
| `library.app` | `PolicyDemo`, a small program that shows polymorphism |
| `library.test` | `LibraryTests`, 29 unit tests (plain Java, no extra libraries) |

## Library rules

- A loan lasts 14 days.
- A late return costs $0.25 per day overdue for a standard member.
- A student pays half of that, and a staff member pays no late fees.
- A member can hold at most 5 books at once.
- A member with an unpaid fine cannot check out books.

## Interface and polymorphism

`FinePolicy` is an interface with one job: work out the late fee. Three classes implement it:

| Class | Fee for 10 days late |
| --- | --- |
| `StandardFinePolicy` | $2.50 |
| `StudentFinePolicy` | $1.25 |
| `StaffFinePolicy` | $0.00 |

Each `Member` holds a `FinePolicy`. When a late book is returned, `Library.returnBook` calls
`calculateFine(daysLate)` on the member's policy without knowing which class it is. Java picks the
right version at run time. Adding a new kind of member only needs a new class that implements
`FinePolicy`, with no change to `Library`.

## Compile and run

Requires Java 11 or newer. Run these from the folder that contains `src`.

Mac / Linux:

```
javac -d out $(find src -name "*.java")
java -cp out library.test.LibraryTests
java -cp out library.app.PolicyDemo
```

Windows (PowerShell):

```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out library.test.LibraryTests
java -cp out library.app.PolicyDemo
```

In VS Code, open the folder that contains `src` (File, Open Folder) and install the Extension Pack for Java.

## Example use

```java
import java.time.LocalDate;

import library.model.Fine;
import library.model.Loan;
import library.model.Member;
import library.model.StudentFinePolicy;
import library.service.Library;

public class Demo {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook("111", "Dune", "Frank Herbert", 2);
        Member ben = lib.registerMember("Ben", "ben@example.com", new StudentFinePolicy());

        Loan loan = lib.checkoutBook("111", ben.getMemberId(), LocalDate.of(2026, 1, 1));
        Fine fine = lib.returnBook(loan.getLoanId(), LocalDate.of(2026, 1, 25)).get(); // 10 days late
        System.out.println(fine.getAmount()); // 1.25 (student rate)
        lib.payFine(fine.getFineId());
    }
}
```

## Not built yet

- User interface (command-line menu)
- Permanent storage (file or database)
- User guide
