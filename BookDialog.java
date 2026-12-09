import javax.swing.*;
import java.awt.*;

public class BookDialog extends JDialog {
    private JTextField titleField;
    private JTextField authorField;
    private JComboBox<String> genreBox;
    private JSlider ratingSlider;
    private JLabel ratingValueLabel;
    private JTextArea reviewArea;
    private boolean confirmed = false;

    public BookDialog(JFrame parent, String dialogTitle, Book existingBook) {
        super(parent, dialogTitle, true);
        setSize(420, 380);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 제목
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("제목 *"), gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(titleField, gbc);

        // 저자
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("저자 *"), gbc);
        authorField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(authorField, gbc);

        // 장르
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("장르"), gbc);
        String[] genres = {"소설", "에세이", "자기계발", "인문", "과학", "역사", "시", "기타"};
        genreBox = new JComboBox<>(genres);
        genreBox.setEditable(true);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(genreBox, gbc);

        // 평점 (JSlider)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("평점"), gbc);
        JPanel ratingPanel = new JPanel(new BorderLayout(8, 0));
        ratingSlider = new JSlider(1, 5, 5);
        ratingSlider.setMajorTickSpacing(1);
        ratingSlider.setPaintTicks(true);
        ratingSlider.setPaintLabels(true);
        ratingSlider.setSnapToTicks(true);
        ratingValueLabel = new JLabel("★ 5점");
        ratingSlider.addChangeListener(e -> ratingValueLabel.setText("★ " + ratingSlider.getValue() + "점"));
        ratingPanel.add(ratingSlider, BorderLayout.CENTER);
        ratingPanel.add(ratingValueLabel, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(ratingPanel, gbc);

        // 한줄평
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("한줄평"), gbc);
        reviewArea = new JTextArea(4, 20);
        reviewArea.setLineWrap(true);
        reviewArea.setWrapStyleWord(true);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(reviewArea), gbc);

        // 수정 모드일 때 기존 값 채우기
        if (existingBook != null) {
            titleField.setText(existingBook.getTitle());
            authorField.setText(existingBook.getAuthor());
            genreBox.setSelectedItem(existingBook.getGenre());
            ratingSlider.setValue(existingBook.getRating());
            reviewArea.setText(existingBook.getReview());
        }

        // 하단 버튼
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("저장");
        JButton cancelBtn = new JButton("취소");

        okBtn.addActionListener(e -> {
            if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "책 제목과 저자는 필수 입력 항목입니다.",
                        "입력 오류", JOptionPane.WARNING_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() { return confirmed; }
    public String getTitleText() { return titleField.getText().trim(); }
    public String getAuthorText() { return authorField.getText().trim(); }
    public String getGenreText() {
        Object selected = genreBox.getSelectedItem();
        String g = (selected == null) ? "" : selected.toString().trim();
        return g.isEmpty() ? "기타" : g;
    }
    public int getRatingValue() { return ratingSlider.getValue(); }
    public String getReviewText() { return reviewArea.getText().trim(); }
}