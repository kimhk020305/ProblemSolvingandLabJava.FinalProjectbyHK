import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class MainFrame extends JFrame {
    private ArchiveManager manager;

    // 상단 검색바 컴포넌트
    private JComboBox<String> tagFilterBox;
    private JTextField searchField;
    private boolean isUpdatingTags = false;
    private boolean isSearchMode = false;

    // 왼쪽 책장 컴포넌트
    private DefaultListModel<Book> bookListModel;
    private JList<Book> bookList;

    // 오른쪽 책 정보 & 문장 목록 & 상세 컴포넌트
    private JLabel bookTitleLabel;
    private JLabel bookMetaLabel;
    private JTextArea bookReviewArea;
    private JLabel quoteHeaderLabel;
    private DefaultListModel<Quote> quoteListModel;
    private JList<Quote> quoteList;
    private JTextArea quoteDetailArea;

    public MainFrame() {
        manager = new ArchiveManager();
        loadInitialData();

        setTitle("책 리뷰 & 인상 깊은 문장 아카이브");
        setSize(960, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // 창 닫기(X) 시 자동 저장 후 종료
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveDataSilently();
                System.exit(0);
            }
        });

        createMenuBar();
        initUI();
        refreshAll();

        setVisible(true);
    }

    // ==================== 메뉴바 구성 ====================
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("파일");
        JMenuItem saveItem = new JMenuItem("저장");
        JMenuItem loadItem = new JMenuItem("불러오기");
        JMenuItem exitItem = new JMenuItem("종료");

        saveItem.addActionListener(e -> {
            try {
                FileManager.saveAll(manager.getBooks(), manager.getQuotes());
                JOptionPane.showMessageDialog(this, "데이터가 저장되었습니다.", "저장 완료", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "저장 중 오류 발생: " + ex.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadItem.addActionListener(e -> {
            loadInitialData();
            isSearchMode = false;
            refreshAll();
            JOptionPane.showMessageDialog(this, "파일에서 데이터를 불러왔습니다.", "불러오기 완료", JOptionPane.INFORMATION_MESSAGE);
        });

        exitItem.addActionListener(e -> {
            saveDataSilently();
            System.exit(0);
        });

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu toolMenu = new JMenu("도구");
        JMenuItem randomQuoteItem = new JMenuItem("오늘의 문장 추천");

        randomQuoteItem.addActionListener(e -> showRandomQuote());

        toolMenu.add(randomQuoteItem);

        menuBar.add(fileMenu);
        menuBar.add(toolMenu);
        setJMenuBar(menuBar);
    }

    // ==================== 메인 레이아웃 구성 ====================
    private void initUI() {
        Container c = getContentPane();
        c.setLayout(new BorderLayout(8, 8));

        // 1. 상단 검색바
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        topPanel.add(new JLabel("태그 필터:"));
        tagFilterBox = new JComboBox<>(new String[]{"전체"});
        tagFilterBox.setPreferredSize(new Dimension(120, 26));
        topPanel.add(tagFilterBox);

        topPanel.add(new JLabel("문장 검색:"));
        searchField = new JTextField(22);
        topPanel.add(searchField);

        JButton searchBtn = new JButton("검색");
        JButton resetBtn = new JButton("초기화");
        JButton todayBtn = new JButton("오늘의 문장");
        topPanel.add(searchBtn);
        topPanel.add(resetBtn);
        topPanel.add(todayBtn);

        searchBtn.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch()); // 엔터키 검색 지원
        tagFilterBox.addActionListener(e -> {
            if (!isUpdatingTags) performSearch();
        });
        resetBtn.addActionListener(e -> resetSearch());
        todayBtn.addActionListener(e -> showRandomQuote());

        c.add(topPanel, BorderLayout.NORTH);

        // 2. 왼쪽 패널: 내 책장
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 5));

        JLabel bookHeader = new JLabel("내 책장");
        bookHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        leftPanel.add(bookHeader, BorderLayout.NORTH);

        bookListModel = new DefaultListModel<>();
        bookList = new JList<>(bookListModel);
        bookList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isSearchMode = false;
                updateRightPanelForSelectedBook();
            }
        });
        leftPanel.add(new JScrollPane(bookList), BorderLayout.CENTER);

        JPanel bookBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        JButton addBookBtn = new JButton("책 추가");
        JButton editBookBtn = new JButton("수정");
        JButton delBookBtn = new JButton("삭제");

        addBookBtn.addActionListener(e -> handleAddBook());
        editBookBtn.addActionListener(e -> handleEditBook());
        delBookBtn.addActionListener(e -> handleDeleteBook());

        bookBtnPanel.add(addBookBtn);
        bookBtnPanel.add(editBookBtn);
        bookBtnPanel.add(delBookBtn);
        leftPanel.add(bookBtnPanel, BorderLayout.SOUTH);

        // 3. 오른쪽 패널: 책 정보 + 문장 목록 + 문장 상세
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 10));

        // 3-1. 선택한 책 정보
        JPanel bookInfoPanel = new JPanel(new BorderLayout(4, 4));
        bookInfoPanel.setBorder(BorderFactory.createTitledBorder("선택한 책 정보"));

        JPanel infoTop = new JPanel(new BorderLayout());
        bookTitleLabel = new JLabel("책을 선택하거나 새로 추가해 주세요.");
        bookTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        bookMetaLabel = new JLabel(" ");
        bookMetaLabel.setForeground(Color.DARK_GRAY);
        infoTop.add(bookTitleLabel, BorderLayout.NORTH);
        infoTop.add(bookMetaLabel, BorderLayout.SOUTH);

        bookReviewArea = new JTextArea(2, 30);
        bookReviewArea.setEditable(false);
        bookReviewArea.setLineWrap(true);
        bookReviewArea.setWrapStyleWord(true);
        bookReviewArea.setBackground(new Color(248, 248, 248));

        bookInfoPanel.add(infoTop, BorderLayout.NORTH);
        bookInfoPanel.add(new JScrollPane(bookReviewArea), BorderLayout.CENTER);
        rightPanel.add(bookInfoPanel, BorderLayout.NORTH);

        // 3-2. 인상 깊은 문장 목록
        JPanel quoteListPanel = new JPanel(new BorderLayout(4, 4));
        quoteHeaderLabel = new JLabel("인상 깊은 문장 목록");
        quoteHeaderLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        quoteListPanel.add(quoteHeaderLabel, BorderLayout.NORTH);

        quoteListModel = new DefaultListModel<>();
        quoteList = new JList<>(quoteListModel);
        quoteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        quoteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateQuoteDetail();
            }
        });
        quoteListPanel.add(new JScrollPane(quoteList), BorderLayout.CENTER);
        rightPanel.add(quoteListPanel, BorderLayout.CENTER);

        // 3-3. 문장 전문 & 메모 + 문장 CRUD 버튼
        JPanel quoteBottomPanel = new JPanel(new BorderLayout(4, 4));
        quoteBottomPanel.setBorder(BorderFactory.createTitledBorder("문장 전문 & 내 생각"));

        quoteDetailArea = new JTextArea(5, 30);
        quoteDetailArea.setEditable(false);
        quoteDetailArea.setLineWrap(true);
        quoteDetailArea.setWrapStyleWord(true);
        quoteDetailArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quoteBottomPanel.add(new JScrollPane(quoteDetailArea), BorderLayout.CENTER);

        JPanel quoteBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton addQuoteBtn = new JButton("문장 추가");
        JButton editQuoteBtn = new JButton("문장 수정");
        JButton delQuoteBtn = new JButton("문장 삭제");

        addQuoteBtn.addActionListener(e -> handleAddQuote());
        editQuoteBtn.addActionListener(e -> handleEditQuote());
        delQuoteBtn.addActionListener(e -> handleDeleteQuote());

        quoteBtnPanel.add(addQuoteBtn);
        quoteBtnPanel.add(editQuoteBtn);
        quoteBtnPanel.add(delQuoteBtn);
        quoteBottomPanel.add(quoteBtnPanel, BorderLayout.SOUTH);

        rightPanel.add(quoteBottomPanel, BorderLayout.SOUTH);

        // 좌우 분할
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(290);
        c.add(splitPane, BorderLayout.CENTER);
    }

    // ==================== 데이터 로드 & 저장 ====================
    private void loadInitialData() {
        ArrayList<Book> loadedBooks = FileManager.loadBooks();
        ArrayList<Quote> loadedQuotes = FileManager.loadQuotes();
        manager.loadData(loadedBooks, loadedQuotes);
    }

    private void saveDataSilently() {
        try {
            FileManager.saveAll(manager.getBooks(), manager.getQuotes());
        } catch (IOException ex) {
            System.err.println("자동 저장 실패: " + ex.getMessage());
        }
    }

    // ==================== 화면 갱신 로직 ====================
    private void refreshAll() {
        refreshBookList(-1);
        refreshTagFilterBox();
        updateRightPanelForSelectedBook();
    }

    private void refreshBookList(int selectBookId) {
        bookListModel.clear();
        int indexToSelect = -1;
        ArrayList<Book> books = manager.getBooks();
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            bookListModel.addElement(b);
            if (b.getId() == selectBookId) {
                indexToSelect = i;
            }
        }
        if (indexToSelect >= 0) {
            bookList.setSelectedIndex(indexToSelect);
        } else if (!books.isEmpty()) {
            bookList.setSelectedIndex(0);
        }
    }

    private void refreshTagFilterBox() {
        isUpdatingTags = true;
        String prevSelected = (String) tagFilterBox.getSelectedItem();
        tagFilterBox.removeAllItems();
        tagFilterBox.addItem("전체");

        ArrayList<String> sortedTags = new ArrayList<>(manager.getAllTags());
        Collections.sort(sortedTags);
        for (String t : sortedTags) {
            tagFilterBox.addItem(t);
        }
        if (prevSelected != null) {
            tagFilterBox.setSelectedItem(prevSelected);
        }
        isUpdatingTags = false;
    }

    private void updateRightPanelForSelectedBook() {
        Book selected = bookList.getSelectedValue();
        quoteListModel.clear();
        quoteDetailArea.setText("");

        if (selected == null) {
            bookTitleLabel.setText("책을 선택하거나 새로 추가해 주세요.");
            bookMetaLabel.setText(" ");
            bookReviewArea.setText("");
            quoteHeaderLabel.setText("인상 깊은 문장 목록");
            return;
        }

        bookTitleLabel.setText(selected.getTitle());
        bookMetaLabel.setText(selected.getAuthor() + "  |  " + selected.getGenre()
                + "  |  " + selected.getStarString() + " (" + selected.getRating() + "/5)");
        bookReviewArea.setText(selected.getReview().isEmpty() ? "(등록된 한줄평이 없습니다)" : selected.getReview());

        ArrayList<Quote> bookQuotes = manager.getQuotesByBookId(selected.getId());
        quoteHeaderLabel.setText("이 책의 인상 깊은 문장 (" + bookQuotes.size() + "개)");
        for (Quote q : bookQuotes) {
            quoteListModel.addElement(q);
        }
    }

    private void updateQuoteDetail() {
        Quote q = quoteList.getSelectedValue();
        if (q == null) {
            quoteDetailArea.setText("");
            return;
        }
        Book b = manager.findBookById(q.getBookId());
        String bookInfo = (b == null) ? "" : "[" + b.getTitle() + " - " + b.getAuthor() + "] ";
        String tagInfo = q.getTag().isEmpty() ? "" : "  #" + q.getTag();

        StringBuilder sb = new StringBuilder();
        sb.append(bookInfo).append("p.").append(q.getPage()).append(tagInfo).append("\n\n");
        sb.append("\"").append(q.getSentence()).append("\"\n\n");
        if (!q.getMemo().isEmpty()) {
            sb.append("내 생각: ").append(q.getMemo());
        }
        quoteDetailArea.setText(sb.toString());
        quoteDetailArea.setCaretPosition(0);
    }

    // ==================== 책 CRUD 핸들러 ====================
    private void handleAddBook() {
        BookDialog dialog = new BookDialog(this, "새 책 등록", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            Book added = manager.addBook(
                    dialog.getTitleText(),
                    dialog.getAuthorText(),
                    dialog.getGenreText(),
                    dialog.getRatingValue(),
                    dialog.getReviewText()
            );
            saveDataSilently();
            isSearchMode = false;
            refreshBookList(added.getId());
            updateRightPanelForSelectedBook();
        }
    }

    private void handleEditBook() {
        Book selected = bookList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "수정할 책을 먼저 선택해 주세요.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        BookDialog dialog = new BookDialog(this, "책 정보 수정", selected);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            manager.updateBook(
                    selected.getId(),
                    dialog.getTitleText(),
                    dialog.getAuthorText(),
                    dialog.getGenreText(),
                    dialog.getRatingValue(),
                    dialog.getReviewText()
            );
            saveDataSilently();
            refreshBookList(selected.getId());
            updateRightPanelForSelectedBook();
        }
    }

    private void handleDeleteBook() {
        Book selected = bookList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "삭제할 책을 먼저 선택해 주세요.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "'" + selected.getTitle() + "' 책과 해당 책에 저장된 모든 문장을 삭제할까요?",
                "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteBook(selected.getId());
            saveDataSilently();
            isSearchMode = false;
            refreshAll();
        }
    }

    // ==================== 문장 CRUD 핸들러 ====================
    private void handleAddQuote() {
        Book selectedBook = bookList.getSelectedValue();
        if (selectedBook == null) {
            JOptionPane.showMessageDialog(this, "문장을 추가할 책을 왼쪽 목록에서 먼저 선택해 주세요.",
                    "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        QuoteDialog dialog = new QuoteDialog(this, "인상 깊은 문장 추가", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            manager.addQuote(
                    selectedBook.getId(),
                    dialog.getPageValue(),
                    dialog.getSentenceText(),
                    dialog.getTagText(),
                    dialog.getMemoText()
            );
            saveDataSilently();
            refreshTagFilterBox();
            isSearchMode = false;
            updateRightPanelForSelectedBook();
        }
    }

    private void handleEditQuote() {
        Quote selectedQuote = quoteList.getSelectedValue();
        if (selectedQuote == null) {
            JOptionPane.showMessageDialog(this, "수정할 문장을 먼저 선택해 주세요.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        QuoteDialog dialog = new QuoteDialog(this, "문장 수정", selectedQuote);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            manager.updateQuote(
                    selectedQuote.getId(),
                    dialog.getPageValue(),
                    dialog.getSentenceText(),
                    dialog.getTagText(),
                    dialog.getMemoText()
            );
            saveDataSilently();
            refreshTagFilterBox();
            if (isSearchMode) {
                performSearch();
            } else {
                updateRightPanelForSelectedBook();
            }
        }
    }

    private void handleDeleteQuote() {
        Quote selectedQuote = quoteList.getSelectedValue();
        if (selectedQuote == null) {
            JOptionPane.showMessageDialog(this, "삭제할 문장을 먼저 선택해 주세요.", "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "선택한 문장을 삭제할까요?", "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteQuote(selectedQuote.getId());
            saveDataSilently();
            refreshTagFilterBox();
            if (isSearchMode) {
                performSearch();
            } else {
                updateRightPanelForSelectedBook();
            }
        }
    }

    // ==================== 검색 / 오늘의 문장 / 통계 ====================
    private void performSearch() {
        String tag = (String) tagFilterBox.getSelectedItem();
        String keyword = searchField.getText().trim();

        if ((tag == null || tag.equals("전체")) && keyword.isEmpty()) {
            isSearchMode = false;
            updateRightPanelForSelectedBook();
            return;
        }

        isSearchMode = true;
        ArrayList<Quote> results = manager.searchQuotes(tag, keyword);
        quoteListModel.clear();
        quoteDetailArea.setText("");
        quoteHeaderLabel.setText("전체 문장 검색 결과 (" + results.size() + "건)");
        for (Quote q : results) {
            quoteListModel.addElement(q);
        }
    }

    private void resetSearch() {
        isUpdatingTags = true;
        tagFilterBox.setSelectedItem("전체");
        isUpdatingTags = false;
        searchField.setText("");
        isSearchMode = false;
        updateRightPanelForSelectedBook();
    }

    private void showRandomQuote() {
        Quote q = manager.getRandomQuote();
        if (q == null) {
            JOptionPane.showMessageDialog(this, "저장된 문장이 아직 없습니다. 먼저 책과 문장을 등록해 보세요!",
                    "오늘의 문장", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Book b = manager.findBookById(q.getBookId());
        String source = (b == null) ? "" : "\n\n— " + b.getTitle() + " (" + b.getAuthor() + "), p." + q.getPage();
        String memo = q.getMemo().isEmpty() ? "" : "\n\n[내 생각] " + q.getMemo();

        JOptionPane.showMessageDialog(this,
                "\"" + q.getSentence() + "\"" + source + memo,
                "오늘의 문장 추천", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}