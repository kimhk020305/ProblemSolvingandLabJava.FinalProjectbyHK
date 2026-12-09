import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class FileManager {
    private static final String BOOKS_FILE = "books.txt";
    private static final String QUOTES_FILE = "quotes.txt";

    // 구분자(|)와 줄바꿈이 데이터에 섞여도 깨지지 않도록 인코딩/디코딩
    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private static String unescape(String text) {
        if (text == null) return "";
        return text.replace("\\n", "\n")
                .replace("\\p", "|")
                .replace("\\\\", "\\");
    }

    // 전체 데이터 저장
    public static void saveAll(ArrayList<Book> books, ArrayList<Quote> quotes) throws IOException {
        saveBooks(books);
        saveQuotes(quotes);
    }

    private static void saveBooks(ArrayList<Book> books) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(BOOKS_FILE), StandardCharsets.UTF_8))) {
            for (Book b : books) {
                String line = b.getId() + "|"
                        + escape(b.getTitle()) + "|"
                        + escape(b.getAuthor()) + "|"
                        + escape(b.getGenre()) + "|"
                        + b.getRating() + "|"
                        + escape(b.getReview());
                bw.write(line);
                bw.newLine();
            }
        }
    }

    private static void saveQuotes(ArrayList<Quote> quotes) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(QUOTES_FILE), StandardCharsets.UTF_8))) {
            for (Quote q : quotes) {
                String line = q.getId() + "|"
                        + q.getBookId() + "|"
                        + q.getPage() + "|"
                        + escape(q.getSentence()) + "|"
                        + escape(q.getTag()) + "|"
                        + escape(q.getMemo());
                bw.write(line);
                bw.newLine();
            }
        }
    }

    // 책 목록 불러오기
    public static ArrayList<Book> loadBooks() {
        ArrayList<Book> list = new ArrayList<>();
        File file = new File(BOOKS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length == 6) {
                    int id = Integer.parseInt(parts[0].trim());
                    String title = unescape(parts[1]);
                    String author = unescape(parts[2]);
                    String genre = unescape(parts[3]);
                    int rating = Integer.parseInt(parts[4].trim());
                    String review = unescape(parts[5]);
                    list.add(new Book(id, title, author, genre, rating, review));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("책 데이터 불러오기 오류: " + e.getMessage());
        }
        return list;
    }

    // 문장 목록 불러오기
    public static ArrayList<Quote> loadQuotes() {
        ArrayList<Quote> list = new ArrayList<>();
        File file = new File(QUOTES_FILE);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length == 6) {
                    int id = Integer.parseInt(parts[0].trim());
                    int bookId = Integer.parseInt(parts[1].trim());
                    int page = Integer.parseInt(parts[2].trim());
                    String sentence = unescape(parts[3]);
                    String tag = unescape(parts[4]);
                    String memo = unescape(parts[5]);
                    list.add(new Quote(id, bookId, page, sentence, tag, memo));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("문장 데이터 불러오기 오류: " + e.getMessage());
        }
        return list;
    }
}