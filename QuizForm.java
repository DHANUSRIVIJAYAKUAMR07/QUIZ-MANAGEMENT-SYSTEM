package quizmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class QuizForm extends JFrame {
    private int userId;
    private int subjectId;
    private String subjectName;

    private ArrayList<Integer> questionIds = new ArrayList<>();
    private ArrayList<String> questionTexts = new ArrayList<>();
    private ArrayList<String> optionAs = new ArrayList<>();
    private ArrayList<String> optionBs = new ArrayList<>();
    private ArrayList<String> optionCs = new ArrayList<>();
    private ArrayList<String> optionDs = new ArrayList<>();
    private ArrayList<String> correctAnswers = new ArrayList<>();
    private ArrayList<String> userAnswers = new ArrayList<>();

    private int currentQuestion = 0;

    private JLabel questionLabel;
    private JRadioButton optionA, optionB, optionC, optionD;
    private ButtonGroup optionsGroup;
    private JButton nextButton, submitButton, backButton;

    public QuizForm(int userId, int subjectId, String subjectName) {
        this.userId = userId;
        this.subjectId = subjectId;
        this.subjectName = subjectName;

        setTitle("Quiz: " + subjectName);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(58, 123, 213),
                        0, getHeight(), new Color(0, 210, 255)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        questionLabel = new JLabel("Loading...");
        questionLabel.setHorizontalAlignment(SwingConstants.LEFT);
        questionLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        questionLabel.setForeground(new Color(0, 45, 98));
        cardPanel.add(questionLabel);

        cardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        optionsPanel.setOpaque(false);

        optionA = createStyledRadioButton();
        optionB = createStyledRadioButton();
        optionC = createStyledRadioButton();
        optionD = createStyledRadioButton();

        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionA);
        optionsGroup.add(optionB);
        optionsGroup.add(optionC);
        optionsGroup.add(optionD);

        optionsPanel.add(optionA);
        optionsPanel.add(optionB);
        optionsPanel.add(optionC);
        optionsPanel.add(optionD);

        cardPanel.add(optionsPanel);
        mainPanel.add(cardPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 20));
        buttonsPanel.setOpaque(false);

        backButton = styledButton("Back");
        nextButton = styledButton("Next");
        submitButton = styledButton("Submit");

        submitButton.setEnabled(false);

        backButton.addActionListener(e -> {
            dispose();
            new StudentDashboard(userId).setVisible(true);
        });

        nextButton.addActionListener(e -> {
            saveAnswer();
            currentQuestion++;
            if (currentQuestion < questionIds.size()) displayQuestion();
            if (currentQuestion == questionIds.size() - 1) {
                nextButton.setEnabled(false);
                submitButton.setEnabled(true);
            }
        });

        submitButton.addActionListener(e -> {
            saveAnswer();
            submitQuiz();
        });

        buttonsPanel.add(backButton);
        buttonsPanel.add(nextButton);
        buttonsPanel.add(submitButton);

        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
        add(mainPanel);

        loadQuestions();
        if (questionIds.size() > 0) {
            displayQuestion();
            if (questionIds.size() == 1) {
                nextButton.setEnabled(false);
                submitButton.setEnabled(true);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "No questions found!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
        }

        setVisible(true);
    }

    private JRadioButton createStyledRadioButton() {
        JRadioButton rb = new JRadioButton();
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        rb.setForeground(new Color(0, 45, 98));
        rb.setBackground(Color.WHITE);
        rb.setFocusPainted(false);
        rb.setOpaque(false);
        return rb;
    }

    private JButton styledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setForeground(new Color(0, 45, 98));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(13, 71, 161), 3));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(140, 42));
        return btn;
    }

    private void loadQuestions() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM questions WHERE subject_id = ?");
            stmt.setInt(1, subjectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                questionIds.add(rs.getInt("question_id"));
                questionTexts.add(rs.getString("question_text"));
                optionAs.add(rs.getString("option_a"));
                optionBs.add(rs.getString("option_b"));
                optionCs.add(rs.getString("option_c"));
                optionDs.add(rs.getString("option_d"));
                correctAnswers.add(rs.getString("correct_answer"));
                userAnswers.add(null);
            }
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayQuestion() {
        questionLabel.setText("<html><div style='width:750px;'>" +
                questionTexts.get(currentQuestion) + "</div></html>");

        optionA.setText("A. " + optionAs.get(currentQuestion));
        optionB.setText("B. " + optionBs.get(currentQuestion));
        optionC.setText("C. " + optionCs.get(currentQuestion));
        optionD.setText("D. " + optionDs.get(currentQuestion));

        optionsGroup.clearSelection();

        String saved = userAnswers.get(currentQuestion);
        if (saved != null) {
            switch (saved) {
                case "A" -> optionA.setSelected(true);
                case "B" -> optionB.setSelected(true);
                case "C" -> optionC.setSelected(true);
                case "D" -> optionD.setSelected(true);
            }
        }

        setTitle("Quiz: " + subjectName + " | Question " + (currentQuestion + 1) +
                " of " + questionIds.size());
    }

    private void saveAnswer() {
        if (optionA.isSelected()) userAnswers.set(currentQuestion, "A");
        else if (optionB.isSelected()) userAnswers.set(currentQuestion, "B");
        else if (optionC.isSelected()) userAnswers.set(currentQuestion, "C");
        else if (optionD.isSelected()) userAnswers.set(currentQuestion, "D");
    }

    private void submitQuiz() {
    saveAnswer();

    int score = 0;
    int totalQuestions = questionIds.size();

    for (int i = 0; i < totalQuestions; i++) {
        if (userAnswers.get(i) != null &&
            userAnswers.get(i).equals(correctAnswers.get(i))) {
            score++;
        }
    }

    double percent = (double) score / totalQuestions * 100;
    String status = percent >= 60 ? "PASSED ✅" : "FAILED ❌";

    // Store result into database
    try (Connection conn = DatabaseConnection.getConnection()) {
        String query = "INSERT INTO quiz_results (user_id, subject_id, score, total_questions, date_taken) " +
                       "VALUES (?, ?, ?, ?, NOW())";

        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, userId);
        pstmt.setInt(2, subjectId);
        pstmt.setInt(3, score);
        pstmt.setInt(4, totalQuestions);

        pstmt.executeUpdate();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error saving result: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    JOptionPane.showMessageDialog(this,
            "Score: " + score + "/" + totalQuestions +
                    "\nPercentage: " + String.format("%.2f", percent) + "%" +
                    "\nStatus: " + status,
            "Quiz Completed", JOptionPane.INFORMATION_MESSAGE);

    dispose();
    new ResultsViewerForm().setVisible(true);
}

}
