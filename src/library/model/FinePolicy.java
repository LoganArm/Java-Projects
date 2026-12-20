package library.model;

public interface FinePolicy {
    double calculateFine(int daysLate);

    String getName();

    static double roundToCents(double dollars) {
        return Math.round(dollars * 100) / 100.0;
    }
}
