package quizmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class ResultsViewerForm extends JFrame {
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> subjectFilter;

    public ResultsViewerForm() {
        setTitle("Student Results");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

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

        JLabel titleLabel = new JLabel("Student Quiz Results", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        gradientPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 120), 2, true));

        String[] columns = {"Student", "Subject", "Score", "Total Questions", "Percentage", "Date Taken"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultsTable.setRowHeight(28);

        JTableHeader header = resultsTable.getTableHeader();
        header.setOpaque(false);
        header.setBackground(new Color(0, 70, 150));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel filterPanel = new JPanel();
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel filterLabel = new JLabel("Filter by Subject: ");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterLabel.setForeground(new Color(0, 70, 150));

        subjectFilter = new JComboBox<>();
        subjectFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subjectFilter.addItem("All Subjects");
        loadSubjectsIntoComboBox();
        subjectFilter.addActionListener(e -> loadResults());

        filterPanel.add(filterLabel);
        filterPanel.add(subjectFilter);

        tablePanel.add(filterPanel, BorderLayout.SOUTH);
        gradientPanel.add(tablePanel, BorderLayout.CENTER);

        add(gradientPanel);
        loadResults();
        setVisible(true);
    }

    private void loadSubjectsIntoComboBox() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT subject_name FROM subjects";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                subjectFilter.addItem(rs.getString("subject_name"));
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadResults() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String selectedSubject = (String) subjectFilter.getSelectedItem();

            String query;
            PreparedStatement pstmt;

            if ("All Subjects".equals(selectedSubject)) {
                query = "SELECT u.username, s.subject_name, r.score, r.total_questions, " +
                        "r.date_taken FROM quiz_results r " +
                        "JOIN users u ON r.user_id = u.user_id " +
                        "JOIN subjects s ON r.subject_id = s.subject_id " +
                        "ORDER BY r.date_taken DESC";
                pstmt = conn.prepareStatement(query);
            } else {
                query = "SELECT u.username, s.subject_name, r.score, r.total_questions, " +
                        "r.date_taken FROM quiz_results r " +
                        "JOIN users u ON r.user_id = u.user_id " +
                        "JOIN subjects s ON r.subject_id = s.subject_id " +
                        "WHERE s.subject_name = ? ORDER BY r.date_taken DESC";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, selectedSubject);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String user = rs.getString("username");
                String subject = rs.getString("subject_name");
                int score = rs.getInt("score");
                int totalQ = rs.getInt("total_questions");
                Timestamp time = rs.getTimestamp("date_taken");
                double percentage = (double) score / totalQ * 100;

                tableModel.addRow(new Object[]{
                        user, subject, score, totalQ,
                        String.format("%.2f%%", percentage), time
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading results: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
