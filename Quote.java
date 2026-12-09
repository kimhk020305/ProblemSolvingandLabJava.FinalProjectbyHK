public class Quote {
    private int id;
    private int bookId;      // 어느 책의 문장인지 연결하는 외래키 역할
    private int page;
    private String sentence; // 인상 깊은 문장
    private String tag;      // 예: 위로, 성장, 명언
    private String memo;     // 내 생각

    public Quote(int id, int bookId, int page, String sentence, String tag, String memo) {
        this.id = id;
        this.bookId = bookId;
        this.page = page;
        this.sentence = sentence;
        this.tag = tag;
        this.memo = memo;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public String getSentence() { return sentence; }
    public void setSentence(String sentence) { this.sentence = sentence; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    @Override
    public String toString() {
        String preview = sentence.replace("\n", " ");
        if (preview.length() > 35) {
            preview = preview.substring(0, 35) + "...";
        }
        String tagText = (tag == null || tag.isEmpty()) ? "" : "[#" + tag + "] ";
        return "p." + page + "  " + tagText + "\"" + preview + "\"";
    }
}