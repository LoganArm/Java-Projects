package library.model;

public final class StudentFinePolicy implements FinePolicy {
    @Override
    public double calculateFine(int daysLate) {
        return FinePolicy.roundToCents(daysLate * LibraryRules.FINE_PER_DAY / 2);
    }

    @Override
    public String getName() {
        return "Student";
    }
}
