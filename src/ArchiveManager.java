import java.util.*;

public class ArchiveManager {
    private ArrayList<Book> books;
    private ArrayList<Quote> quotes;
    private int nextBookId;
    private int nextQuoteId;
    private Random random;

    public ArchiveManager() {
        this.books = new ArrayList<>();
        this.quotes = new ArrayList<>();
        this.nextBookId = 1;
        this.nextQuoteId = 1;
        this.random = new Random();
    }

    public ArrayList<Book> getBooks() { return books; }
    public ArrayList<Quote> getQuotes() { return quotes; }

    public void loadData(ArrayList<Book> loadedBooks, ArrayList<Quote> loadedQuotes) {
        this.books = loadedBooks;
        this.quotes = loadedQuotes;

        int maxBookId = 0;
        for (Book b : books) {
            if (b.getId() > maxBookId) maxBookId = b.getId();
        }
        this.nextBookId = maxBookId + 1;

        int maxQuoteId = 0;
        for (Quote q : quotes) {
            if (q.getId() > maxQuoteId) maxQuoteId = q.getId();
        }
        this.nextQuoteId = maxQuoteId + 1;
    }


    public Book addBook(String title, String author, String genre, int rating, String review) {
        Book book = new Book(nextBookId++, title, author, genre, rating, review);
        books.add(book);
        return book;
    }

    public Book findBookById(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    public boolean updateBook(int id, String title, String author, String genre, int rating, String review) {
        Book b = findBookById(id);
        if (b == null) return false;
        b.setTitle(title);
        b.setAuthor(author);
        b.setGenre(genre);
        b.setRating(rating);
        b.setReview(review);
        return true;
    }

    public boolean deleteBook(int id) {
        Book b = findBookById(id);
        if (b == null) return false;
        books.remove(b);
        quotes.removeIf(q -> q.getBookId() == id);
        return true;
    }


    public Quote addQuote(int bookId, int page, String sentence, String tag, String memo) {
        Quote quote = new Quote(nextQuoteId++, bookId, page, sentence, tag, memo);
        quotes.add(quote);
        return quote;
    }

    public Quote findQuoteById(int id) {
        for (Quote q : quotes) {
            if (q.getId() == id) return q;
        }
        return null;
    }

    public boolean updateQuote(int id, int page, String sentence, String tag, String memo) {
        Quote q = findQuoteById(id);
        if (q == null) return false;
        q.setPage(page);
        q.setSentence(sentence);
        q.setTag(tag);
        q.setMemo(memo);
        return true;
    }

    public boolean deleteQuote(int id) {
        Quote q = findQuoteById(id);
        if (q == null) return false;
        quotes.remove(q);
        return true;
    }


    public ArrayList<Quote> getQuotesByBookId(int bookId) {
        ArrayList<Quote> result = new ArrayList<>();
        for (Quote q : quotes) {
            if (q.getBookId() == bookId) {
                result.add(q);
            }
        }
        result.sort(Comparator.comparingInt(Quote::getPage));
        return result;
    }

    public ArrayList<Quote> searchQuotes(String tag, String keyword) {
        ArrayList<Quote> result = new ArrayList<>();
        String lowerKey = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (Quote q : quotes) {
            boolean tagMatch = (tag == null || tag.equals("전체") || tag.isEmpty())
                    || q.getTag().equalsIgnoreCase(tag);
            boolean keyMatch = lowerKey.isEmpty()
                    || q.getSentence().toLowerCase().contains(lowerKey)
                    || q.getMemo().toLowerCase().contains(lowerKey);

            if (tagMatch && keyMatch) {
                result.add(q);
            }
        }
        result.sort(Comparator.comparingInt(Quote::getPage));
        return result;
    }

    public HashSet<String> getAllTags() {
        HashSet<String> tags = new HashSet<>();
        for (Quote q : quotes) {
            if (q.getTag() != null && !q.getTag().trim().isEmpty()) {
                tags.add(q.getTag().trim());
            }
        }
        return tags;
    }

    public Quote getRandomQuote() {
        if (quotes.isEmpty()) return null;
        return quotes.get(random.nextInt(quotes.size()));
    }

}