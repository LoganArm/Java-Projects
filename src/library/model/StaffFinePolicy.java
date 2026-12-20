package library.model;

public final class StaffFinePolicy implements FinePolicy {
    @Override
    public double calculateFine(int daysLate) {
        return 0.0;
    }

    @Override
    public String getName() {
        return "Staff";
    }
}
