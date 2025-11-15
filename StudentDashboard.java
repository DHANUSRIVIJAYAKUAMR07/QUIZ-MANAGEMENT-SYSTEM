package quizmanagementsystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    private int userId;
    private String studentName = "Student";

    public StudentDashboard(int userId) {
        this.userId = userId;

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT username FROM users WHERE user_id = ?");
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                studentName = rs.getString("username");
            }
        } catch (SQLException e) {
            System.out.println("Error loading student name: " + e.getMessage());
        }

        setTitle("Student Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(58, 123, 213),
                        0, getHeight(), new Color(0, 210, 255));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + studentName);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setForeground(new Color(0, 0, 139));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(new EmptyBorder(10, 0, 20, 0));

        JLabel titleLabel = new JLabel("Available Subjects");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        titlePanel.add(titleLabel);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(titlePanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel subjectsPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        subjectsPanel.setBackground(new Color(255, 255, 255, 160));
        subjectsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(subjectsPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);

        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM subjects");

            while (rs.next()) {
                int subjectId = rs.getInt("subject_id");
                String subjectName = rs.getString("subject_name");

                JPanel subjectPanel = new JPanel(new BorderLayout());
                subjectPanel.setBackground(new Color(255, 255, 255));
                subjectPanel.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 139), 2));

                JLabel subjectLabel = new JLabel(subjectName, JLabel.CENTER);
                subjectLabel.setFont(new Font("Arial", Font.BOLD, 16));
                subjectLabel.setForeground(new Color(0, 0, 139));

                JButton takeQuizButton = new JButton("Take Quiz");
                takeQuizButton.setBackground(new Color(220, 235, 255));
                takeQuizButton.setForeground(new Color(0, 0, 139));
                takeQuizButton.setFont(new Font("Arial", Font.BOLD, 14));

                final int sId = subjectId;
                final String sName = subjectName;

                takeQuizButton.addActionListener(e -> {
                    int choice = JOptionPane.showConfirmDialog(
                            this,
                            "Start quiz for " + sName + "?",
                            "Confirm",
                            JOptionPane.YES_NO_OPTION);
                    if (choice == JOptionPane.YES_OPTION) {
                        new QuizForm(userId, sId, sName);
                    }
                });

                subjectPanel.add(subjectLabel, BorderLayout.CENTER);
                subjectPanel.add(takeQuizButton, BorderLayout.SOUTH);

                try {
                    PreparedStatement pstmt = conn.prepareStatement(
                            "SELECT COUNT(*) FROM quiz_results WHERE user_id = ? AND subject_id = ?");
                    pstmt.setInt(1, userId);
                    pstmt.setInt(2, subjectId);
                    ResultSet resultSet = pstmt.executeQuery();

                    if (resultSet.next() && resultSet.getInt(1) > 0) {
                        JLabel attemptedLabel = new JLabel("✔ Attempted", JLabel.RIGHT);
                        attemptedLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                        attemptedLabel.setForeground(new Color(0, 0, 139));
                       JPanel labelPanel = new JPanel(new BorderLayout());
                       subjectPanel.add(attemptedLabel, BorderLayout.NORTH);

labelPanel.setOpaque(false);
labelPanel.add(attemptedLabel, BorderLayout.NORTH);
labelPanel.add(subjectLabel, BorderLayout.CENTER);

subjectPanel.add(labelPanel, BorderLayout.CENTER);
subjectPanel.add(takeQuizButton, BorderLayout.SOUTH);

                    }
                } catch (SQLException ex) {
                    System.out.println("Error checking attempts: " + ex.getMessage());
                }

                subjectsPanel.add(subjectPanel);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + e.getMessage());
        }

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setOpaque(true);
        bottomPanel.setBackground(new Color(255, 255, 255, 200));

        Color buttonColor = new Color(0, 0, 139);

        JButton viewResultsButton = new JButton("View My Results");
        viewResultsButton.setBackground(new Color(220, 235, 255));
        viewResultsButton.setForeground(buttonColor);
        viewResultsButton.setFont(new Font("Arial", Font.BOLD, 14));
        viewResultsButton.addActionListener(e -> new StudentResultsForm(userId));

        JButton feedbackButton = new JButton("Provide Feedback");
        feedbackButton.setBackground(new Color(220, 235, 255));
        feedbackButton.setForeground(buttonColor);
        feedbackButton.setFont(new Font("Arial", Font.BOLD, 14));
        feedbackButton.addActionListener(e -> new FeedbackForm(userId));

        bottomPanel.add(viewResultsButton);
        bottomPanel.add(feedbackButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }
}
