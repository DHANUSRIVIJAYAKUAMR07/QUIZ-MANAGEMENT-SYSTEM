package quizmanagementsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class QuestionsManagementForm extends JFrame {
    private int subjectId;
    private String subjectName;
    private JTable questionsTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton;

    public QuestionsManagementForm(int subjectId, String subjectName) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;

        setTitle("Manage Questions - " + subjectName);
        setSize(970, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(33, 147, 176),
                        0, getHeight(), new Color(109, 213, 237)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Manage Questions for " + subjectName, JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 20, 10));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Question", "Option A", "Option B", "Option C", "Option D", "Correct Answer"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        questionsTable = new JTable(tableModel);
        questionsTable.setRowHeight(32);
        questionsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        questionsTable.setShowGrid(false);
        questionsTable.setIntercellSpacing(new Dimension(0, 0));

        questionsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        questionsTable.getTableHeader().setOpaque(false);
        questionsTable.getTableHeader().setBackground(new Color(0, 102, 153));
        questionsTable.getTableHeader().setForeground(Color.WHITE);
        questionsTable.getTableHeader().setPreferredSize(new Dimension(0, 35));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(236, 244, 248) : Color.WHITE);
                    c.setForeground(new Color(0, 51, 102));
                } else {
                    c.setBackground(new Color(0, 128, 192));
                    c.setForeground(Color.WHITE);
                }
                setHorizontalAlignment(LEFT);
                return c;
            }
        };

        for (int i = 0; i < questionsTable.getColumnCount(); i++) {
            questionsTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scrollPane = new JScrollPane(questionsTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        addButton = styledButton("Add New Question", new Color(0, 153, 76));
        editButton = styledButton("Edit Question", new Color(0, 102, 204));
        deleteButton = styledButton("Delete Question", new Color(204, 0, 0));

        addButton.addActionListener(e -> openQuestionDialog(false, -1));
        editButton.addActionListener(e -> {
            int sel = questionsTable.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Please select a question to edit.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int qId = (int) tableModel.getValueAt(sel, 0);
            openQuestionDialog(true, qId);
        });
        deleteButton.addActionListener(e -> {
            int sel = questionsTable.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Please select a question to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int qId = (int) tableModel.getValueAt(sel, 0);
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete the selected question?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                deleteQuestionById(qId);
            }
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        loadQuestions();
        setVisible(true);

        // Double-click to edit
        questionsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int sel = questionsTable.getSelectedRow();
                    if (sel != -1) {
                        int qId = (int) tableModel.getValueAt(sel, 0);
                        openQuestionDialog(true, qId);
                    }
                }
            }
        });
    }

    private JButton styledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(new Color(0, 0, 80));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(170, 42));
        btn.setFocusPainted(false);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(color.darker());
                btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }

            public void mouseExited(MouseEvent evt) {
                btn.setBackground(color);
                btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            }
        });

        return btn;
    }

    private void loadQuestions() {
        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT question_id, question_text, option_a, option_b, option_c, option_d, correct_answer FROM questions WHERE subject_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, subjectId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("question_id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_answer")
                };
                tableModel.addRow(row);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading questions: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openQuestionDialog(boolean isEdit, int questionId) {
        QuestionDialog dialog = new QuestionDialog(this, isEdit, questionId);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadQuestions();
        }
    }

    private void deleteQuestionById(int questionId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM questions WHERE question_id = ?");
            pstmt.setInt(1, questionId);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Question deleted successfully.");
                loadQuestions();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete question.", "Delete Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting question: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Modal dialog for Add / Edit
    private class QuestionDialog extends JDialog {
        private JTextField questionField;
        private JTextField aField, bField, cField, dField;
        private JComboBox<String> correctCombo;
        private boolean saved = false;
        private int editingQuestionId = -1;

        public QuestionDialog(Frame owner, boolean isEdit, int questionId) {
            super(owner, isEdit ? "Edit Question" : "Add New Question", true);
            setSize(650, 420);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout(10, 10));
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JLabel lbl = new JLabel(isEdit ? "Edit Question" : "Add New Question");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lbl);
            card.add(Box.createRigidArea(new Dimension(0, 10)));

            questionField = new JTextField();
            questionField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            addLabeledField(card, "Question:", questionField);

            aField = new JTextField();
            bField = new JTextField();
            cField = new JTextField();
            dField = new JTextField();

            addLabeledField(card, "Option A:", aField);
            addLabeledField(card, "Option B:", bField);
            addLabeledField(card, "Option C:", cField);
            addLabeledField(card, "Option D:", dField);

            correctCombo = new JComboBox<>(new String[]{"A", "B", "C", "D"});
            JPanel correctPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            correctPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            correctPanel.add(new JLabel("Correct Answer:"));
            correctPanel.add(correctCombo);
            card.add(correctPanel);
            card.add(Box.createRigidArea(new Dimension(0, 10)));

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveBtn = new JButton("Save");
            JButton cancelBtn = new JButton("Cancel");
            saveBtn.setPreferredSize(new Dimension(120, 36));
            cancelBtn.setPreferredSize(new Dimension(120, 36));

            saveBtn.addActionListener(ev -> {
                if (validateAndSave(isEdit)) {
                    saved = true;
                    dispose();
                }
            });

            cancelBtn.addActionListener(ev -> dispose());

            btns.add(saveBtn);
            btns.add(cancelBtn);

            add(card, BorderLayout.CENTER);
            add(btns, BorderLayout.SOUTH);

            if (isEdit) {
                this.editingQuestionId = questionId;
                loadQuestionForEdit(questionId);
            }
        }

        private void addLabeledField(JPanel parent, String label, JComponent field) {
            JPanel p = new JPanel(new BorderLayout(8, 8));
            p.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel l = new JLabel(label);
            l.setPreferredSize(new Dimension(120, 25));
            l.setFont(new Font("Segoe UI", Font.BOLD, 13));
            p.add(l, BorderLayout.WEST);
            p.add(field, BorderLayout.CENTER);
            parent.add(p);
            parent.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        private void loadQuestionForEdit(int questionId) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT question_text, option_a, option_b, option_c, option_d, correct_answer FROM questions WHERE question_id = ?");
                pstmt.setInt(1, questionId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    questionField.setText(rs.getString("question_text"));
                    aField.setText(rs.getString("option_a"));
                    bField.setText(rs.getString("option_b"));
                    cField.setText(rs.getString("option_c"));
                    dField.setText(rs.getString("option_d"));
                    String corr = rs.getString("correct_answer");
                    correctCombo.setSelectedItem(corr != null ? corr : "A");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading question: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        }

        private boolean validateAndSave(boolean isEdit) {
            String qText = questionField.getText().trim();
            String oa = aField.getText().trim();
            String ob = bField.getText().trim();
            String oc = cField.getText().trim();
            String od = dField.getText().trim();
            String correct = (String) correctCombo.getSelectedItem();

            if (qText.isEmpty() || oa.isEmpty() || ob.isEmpty() || oc.isEmpty() || od.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return false;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                if (isEdit) {
                    PreparedStatement pstmt = conn.prepareStatement(
                            "UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_answer=? WHERE question_id=?");
                    pstmt.setString(1, qText);
                    pstmt.setString(2, oa);
                    pstmt.setString(3, ob);
                    pstmt.setString(4, oc);
                    pstmt.setString(5, od);
                    pstmt.setString(6, correct);
                    pstmt.setInt(7, editingQuestionId);
                    int updated = pstmt.executeUpdate();
                    if (updated > 0) {
                        JOptionPane.showMessageDialog(this, "Question updated successfully.");
                        return true;
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update question.", "Update Failed", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                } else {
                    PreparedStatement pstmt = conn.prepareStatement(
                            "INSERT INTO questions (subject_id, question_text, option_a, option_b, option_c, option_d, correct_answer) VALUES (?, ?, ?, ?, ?, ?, ?)");
                    pstmt.setInt(1, subjectId);
                    pstmt.setString(2, qText);
                    pstmt.setString(3, oa);
                    pstmt.setString(4, ob);
                    pstmt.setString(5, oc);
                    pstmt.setString(6, od);
                    pstmt.setString(7, correct);
                    int inserted = pstmt.executeUpdate();
                    if (inserted > 0) {
                        JOptionPane.showMessageDialog(this, "Question added successfully.");
                        return true;
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to add question.", "Insert Failed", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }
}
