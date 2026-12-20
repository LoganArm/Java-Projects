package library.model;

public final class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private int copiesTotal;
    private int copiesAvailable;

    public Book(String isbn, String title, String author, int copies) {
        if (copies < 1) {
            throw new IllegalArgumentException("copies must be at least 1");
        }
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.copiesTotal = copies;
        this.copiesAvailable = copies;
    }

    public boolean isAvailable() {
        return copiesAvailable > 0;
    }

    public void addCopies(int count) {
        copiesTotal += count;
        copiesAvailable += count;
    }

    public void takeCopy() {
        copiesAvailable--;
    }

    public void returnCopy() {
        copiesAvailable++;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getCopiesTotal() { return copiesTotal; }
    public int getCopiesAvailable() { return copiesAvailable; }

    @Override
    public String toString() {
        return title + " by " + author + " (ISBN " + isbn + ", "
                + copiesAvailable + "/" + copiesTotal + " available)";
    }
}
