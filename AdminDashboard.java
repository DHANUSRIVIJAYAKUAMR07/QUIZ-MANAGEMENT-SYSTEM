package quizmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class AdminDashboard extends JFrame {
    private int userId;
    private JPanel subjectsPanel;
    private ArrayList<Integer> subjectIds = new ArrayList<>();
    private ArrayList<String> subjectNames = new ArrayList<>();

    public AdminDashboard(int userId) {
        this.userId = userId;

        setTitle("Admin Dashboard - Quiz Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Background gradient panel
        JPanel gradientPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(58, 123, 213),
                        0, getHeight(), new Color(0, 210, 255)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new BorderLayout(15, 15));
        gradientPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel titleLabel = new JLabel("Admin Dashboard", JLabel.LEFT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        topBar.add(titleLabel, BorderLayout.WEST);

        JButton logoutButton = new JButton("Logout");
        styleMainButton(logoutButton);
        logoutButton.addActionListener(e -> logout());
        topBar.add(logoutButton, BorderLayout.EAST);

        gradientPanel.add(topBar, BorderLayout.NORTH);

        // Subjects card container
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(new Color(0, 70, 150), 2, true));

        subjectsPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        subjectsPanel.setBackground(Color.WHITE);
        subjectsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        loadSubjects();

        JScrollPane scrollPane = new JScrollPane(subjectsPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        gradientPanel.add(cardPanel, BorderLayout.CENTER);

        // Bottom bar
        JButton viewResultsButton = new JButton("View All Student Results");
        styleMainButton(viewResultsButton);
        viewResultsButton.addActionListener(e -> viewAllResults());
        gradientPanel.add(viewResultsButton, BorderLayout.SOUTH);

        add(gradientPanel);
        setVisible(true);
    }

    private void styleSubjectButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setForeground(new Color(0, 51, 102));
        button.setBackground(new Color(230, 245, 255));
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 70, 150), 2, true));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusable(false);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(204, 232, 255));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(230, 245, 255));
            }
        });
    }

    private void styleMainButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(new Color(0, 51, 102));
        button.setBackground(new Color(210, 235, 255));
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 70, 150), 2, true));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusable(false);
    }

    private void loadSubjects() {
        subjectsPanel.removeAll();
        subjectIds.clear();
        subjectNames.clear();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT * FROM subjects";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int subjectId = rs.getInt("subject_id");
                String subjectName = rs.getString("subject_name");

                subjectIds.add(subjectId);
                subjectNames.add(subjectName);

                JButton subjectButton = new JButton(subjectName);
                styleSubjectButton(subjectButton);

                final int index = subjectIds.size() - 1;
                subjectButton.addActionListener(e -> manageQuestions(subjectIds.get(index), subjectNames.get(index)));

                subjectsPanel.add(subjectButton);
            }

            subjectsPanel.revalidate();
            subjectsPanel.repaint();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void manageQuestions(int subjectId, String subjectName) {
        new QuestionsManagementForm(subjectId, subjectName);
    }

    private void viewAllResults() {
        new ResultsViewerForm();
    }

    private void logout() {
        this.dispose();
        new LoginForm();
    }
}
