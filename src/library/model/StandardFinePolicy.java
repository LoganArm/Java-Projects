package library.model;

public final class StandardFinePolicy implements FinePolicy {
    @Override
    public double calculateFine(int daysLate) {
        return FinePolicy.roundToCents(daysLate * LibraryRules.FINE_PER_DAY);
    }

    @Override
    public String getName() {
        return "Standard";
    }
}
