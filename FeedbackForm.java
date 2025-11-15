package quizmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FeedbackForm extends JFrame {

    private int userId;

    public FeedbackForm(int userId) {
        this.userId = userId;

        setTitle("Provide Feedback");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Gradient Background Panel
        JPanel gradientPanel = new JPanel() {
            @Override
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
        gradientPanel.setLayout(new BorderLayout(15, 15));
        gradientPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Card Panel
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(new Color(0, 70, 150), 2, true));

        JLabel titleLabel = new JLabel("We Value Your Feedback", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 70, 150));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        cardPanel.add(titleLabel);

        // Select Subject Section
        JPanel subjectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        subjectPanel.setBackground(Color.WHITE);

        JLabel subjectLabel = new JLabel("Select Subject:");
        subjectLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        subjectLabel.setForeground(new Color(0, 70, 150));

        JComboBox<String> subjectComboBox = new JComboBox<>();
        subjectComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subjectComboBox.setForeground(new Color(0, 51, 102));

        // Load subjects
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT subject_name FROM subjects");
            while (rs.next()) {
                subjectComboBox.addItem(rs.getString("subject_name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading subjects!");
        }

        subjectPanel.add(subjectLabel);
        subjectPanel.add(subjectComboBox);
        cardPanel.add(subjectPanel);

        // Feedback Text Area
        JLabel feedbackLabel = new JLabel("Your Feedback:");
        feedbackLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        feedbackLabel.setForeground(new Color(0, 70, 150));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedbackLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 5, 0));
        cardPanel.add(feedbackLabel);

        JTextArea feedbackArea = new JTextArea(7, 40);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        feedbackArea.setForeground(new Color(0, 51, 102));

        JScrollPane scrollPane = new JScrollPane(feedbackArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0, 70, 150)));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(480, 120));
        cardPanel.add(scrollPane);

        // Buttons
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
buttonPanel.setBackground(new Color(240, 248, 255)); // Light blue shade

JButton submitButton = new JButton("Submit Feedback");
JButton cancelButton = new JButton("Cancel");

submitButton.setFocusable(false);
cancelButton.setFocusable(false);

// Button style
Color btnBg = new Color(173, 216, 230); // Lighter Blue Button Background
Color btnText = new Color(0, 51, 102); // Dark Blue text
Color borderColor = new Color(0, 70, 150);

submitButton.setBackground(btnBg);
submitButton.setForeground(btnText);
submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
submitButton.setBorder(BorderFactory.createLineBorder(borderColor, 2, true));
submitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

cancelButton.setBackground(btnBg);
cancelButton.setForeground(btnText);
cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
cancelButton.setBorder(BorderFactory.createLineBorder(borderColor, 2, true));
cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Submit action
        submitButton.addActionListener(e -> {
            String subject = (String) subjectComboBox.getSelectedItem();
            String feedbackText = feedbackArea.getText().trim();
            if (feedbackText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please write feedback before submitting!");
            } else {
                submitFeedback(subject, feedbackText);
            }
        });

        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        cardPanel.add(buttonPanel);

        gradientPanel.add(cardPanel, BorderLayout.CENTER);
        add(gradientPanel);
        setVisible(true);
    }

    private void submitFeedback(String subject, String feedback) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO feedback (user_id, subject_id, feedback_text, date_submitted) VALUES (?, (SELECT subject_id FROM subjects WHERE subject_name=?), ?, NOW())");
            stmt.setInt(1, userId);
            stmt.setString(2, subject);
            stmt.setString(3, feedback);

            if (stmt.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Feedback submitted successfully!");
                dispose();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error submitting feedback!");
        }
    }
}
