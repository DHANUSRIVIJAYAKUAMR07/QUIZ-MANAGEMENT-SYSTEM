package quizmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class StudentResultsForm extends JFrame {
    private int userId;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    public StudentResultsForm(int userId) {
        this.userId = userId;

        setTitle("My Quiz Results");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 70, 150),
                        0, getHeight(), new Color(0, 120, 200)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new BorderLayout(20, 20));
        gradientPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("My Quiz Results", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);
        gradientPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 70, 150), 3),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        String[] columns = {"Subject", "Score", "Total Questions", "Percentage", "Result", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(32);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JTableHeader header = resultsTable.getTableHeader();
        header.setBackground(new Color(0, 70, 150));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));

        resultsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(230, 242, 255) : Color.WHITE);
                } else {
                    c.setBackground(new Color(170, 205, 240));
                }

                c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                c.setForeground(new Color(0, 51, 102));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        summaryLabel = new JLabel("Loading...", JLabel.LEFT);
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        summaryLabel.setForeground(new Color(0, 70, 150));

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        closeButton.setForeground(Color.WHITE);
        closeButton.setBackground(new Color(0, 70, 150));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        closeButton.addActionListener(e -> dispose());

        summaryPanel.add(summaryLabel, BorderLayout.WEST);
        summaryPanel.add(closeButton, BorderLayout.EAST);

        cardPanel.add(summaryPanel, BorderLayout.SOUTH);

        gradientPanel.add(cardPanel, BorderLayout.CENTER);
        add(gradientPanel);

        loadResults();
        setVisible(true);
    }

    private void loadResults() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT s.subject_name, r.score, r.total_questions, r.date_taken " +
                    "FROM quiz_results r " +
                    "JOIN subjects s ON r.subject_id = s.subject_id " +
                    "WHERE r.user_id = ? ORDER BY r.date_taken DESC";

            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            int total = 0;
            int passed = 0;
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            while (rs.next()) {
                String subject = rs.getString("subject_name");
                int score = rs.getInt("score");
                int tq = rs.getInt("total_questions");
                Timestamp time = rs.getTimestamp("date_taken");

                double perc = (double) score / tq * 100;
                String result = perc >= 60 ? "PASSED" : "FAILED";

                if (result.equals("PASSED")) passed++;

                tableModel.addRow(new Object[]{
                        subject, score, tq,
                        String.format("%.1f%%", perc),
                        result, df.format(time)
                });

                total++;
            }

            summaryLabel.setText(
                    total > 0 ?
                            "Total: " + total +
                                    " | Passed: " + passed +
                                    " | Failed: " + (total - passed) +
                                    " | Pass Rate: " + String.format("%.1f%%", (double) passed / total * 100)
                            :
                            "No quiz attempts recorded."
            );

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading results!", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
