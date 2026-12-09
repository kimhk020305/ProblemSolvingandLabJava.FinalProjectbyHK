import javax.swing.*;
import java.awt.*;

public class QuoteDialog extends JDialog {
    private JTextField pageField;
    private JTextField tagField;
    private JTextArea sentenceArea;
    private JTextArea memoArea;
    private boolean confirmed = false;
    private int parsedPage = 1;

    public QuoteDialog(JFrame parent, String dialogTitle, Quote existingQuote) {
        super(parent, dialogTitle, true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 페이지
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("페이지 *"), gbc);
        pageField = new JTextField(10);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(pageField, gbc);

        // 태그
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("태그"), gbc);
        tagField = new JTextField(15);
        tagField.setToolTipText("예: 위로, 성장, 명언");
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(tagField, gbc);

        // 문장
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("문장 *"), gbc);
        sentenceArea = new JTextArea(5, 25);
        sentenceArea.setLineWrap(true);
        sentenceArea.setWrapStyleWord(true);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(sentenceArea), gbc);

        // 메모
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(new JLabel("내 생각"), gbc);
        memoArea = new JTextArea(3, 25);
        memoArea.setLineWrap(true);
        memoArea.setWrapStyleWord(true);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 0.6;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(memoArea), gbc);

        // 수정 모드일 때 기존 값 채우기
        if (existingQuote != null) {
            pageField.setText(String.valueOf(existingQuote.getPage()));
            tagField.setText(existingQuote.getTag());
            sentenceArea.setText(existingQuote.getSentence());
            memoArea.setText(existingQuote.getMemo());
        }

        // 하단 버튼
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("저장");
        JButton cancelBtn = new JButton("취소");

        okBtn.addActionListener(e -> {
            try {
                int p = Integer.parseInt(pageField.getText().trim());
                if (p <= 0) {
                    JOptionPane.showMessageDialog(this, "페이지는 1 이상의 숫자로 입력해 주세요.",
                            "입력 오류", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                parsedPage = p;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "페이지는 숫자로 입력해 주세요.",
                        "입력 오류", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (sentenceArea.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "인상 깊은 문장을 입력해 주세요.",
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
    public int getPageValue() { return parsedPage; }
    public String getTagText() { return tagField.getText().trim(); }
    public String getSentenceText() { return sentenceArea.getText().trim(); }
    public String getMemoText() { return memoArea.getText().trim(); }
}