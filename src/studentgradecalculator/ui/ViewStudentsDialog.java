package studentgradecalculator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import studentgradecalculator.model.Student;
import studentgradecalculator.service.GradeCalculator;
import studentgradecalculator.service.StudentManager;

/**
 * Modal dialog that displays all saved student records in a formatted JTable.
 */
public final class ViewStudentsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMN_NAMES = {
        "Roll No.", "Student Name",
        "Sub 1", "Sub 2", "Sub 3", "Sub 4", "Sub 5",
        "Total (/500)", "Average (%)", "Grade"
    };

    private final transient StudentManager studentManager;
    private final DefaultTableModel tableModel;
    private final JTable studentsTable;
    private final JLabel summaryLabel;

    public ViewStudentsDialog(Frame owner, StudentManager studentManager) {
        super(owner, "Saved Student Records", true);
        this.studentManager = studentManager;

        // Non-editable table model so table cells act as a clean read-only report
        this.tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.studentsTable = new JTable(tableModel);
        this.summaryLabel = new JLabel();

        initComponents();
        loadStudentData();

        setSize(860, 460);
        setMinimumSize(new Dimension(720, 360));
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(GradeStyle.BG_WINDOW);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Top summary banner
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(GradeStyle.BG_CARD);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GradeStyle.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel titleLabel = new JLabel("Saved Students Directory");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(GradeStyle.TEXT_PRIMARY);

        summaryLabel.setFont(GradeStyle.FONT_LABEL);
        summaryLabel.setForeground(GradeStyle.TEXT_MUTED);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(summaryLabel, BorderLayout.EAST);
        root.add(topPanel, BorderLayout.NORTH);

        // Configure JTable appearance and behavior
        configureTable();
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(GradeStyle.BORDER_SUBTLE));
        scrollPane.getViewport().setBackground(Color.WHITE);
        root.add(scrollPane, BorderLayout.CENTER);

        // Bottom action bar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomPanel.setOpaque(false);

        JButton deleteButton = createActionButton("Delete Selected", GradeStyle.BTN_DANGER);
        deleteButton.addActionListener(e -> handleDeleteSelected());

        JButton closeButton = createActionButton("Close", GradeStyle.BTN_NEUTRAL);
        closeButton.addActionListener(e -> dispose());

        bottomPanel.add(deleteButton);
        bottomPanel.add(closeButton);
        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void configureTable() {
        studentsTable.setFont(GradeStyle.FONT_LABEL);
        studentsTable.setRowHeight(28);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentsTable.setAutoCreateRowSorter(true);
        studentsTable.setFillsViewportHeight(true);
        studentsTable.setGridColor(new Color(230, 235, 242));
        studentsTable.setShowVerticalLines(false);

        JTableHeader header = studentsTable.getTableHeader();
        header.setFont(GradeStyle.FONT_BUTTON);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(GradeStyle.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 32));

        // Center-align numeric columns and style the Grade column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int col = 0; col < COLUMN_NAMES.length; col++) {
            if (col == 1) {
                // Left-align Student Name
                DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
                leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
                studentsTable.getColumnModel().getColumn(col).setCellRenderer(leftRenderer);
            } else if (col == 9) {
                studentsTable.getColumnModel().getColumn(col).setCellRenderer(new GradeCellRenderer());
            } else {
                studentsTable.getColumnModel().getColumn(col).setCellRenderer(centerRenderer);
            }
        }

        // Set sensible column widths
        int[] widths = {85, 165, 62, 62, 62, 62, 62, 90, 90, 68};
        for (int i = 0; i < widths.length; i++) {
            studentsTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void loadStudentData() {
        tableModel.setRowCount(0);
        List<Student> list = studentManager.getAllStudents();

        for (Student s : list) {
            double[] marks = s.getMarks();
            Object[] row = {
                s.getRollNumber(),
                s.getName(),
                GradeCalculator.formatNumber(marks[0]),
                GradeCalculator.formatNumber(marks[1]),
                GradeCalculator.formatNumber(marks[2]),
                GradeCalculator.formatNumber(marks[3]),
                GradeCalculator.formatNumber(marks[4]),
                GradeCalculator.formatNumber(s.getTotal()),
                String.format("%.2f", s.getAverage()),
                s.getGrade()
            };
            tableModel.addRow(row);
        }

        updateSummaryLabel();
    }

    private void updateSummaryLabel() {
        int count = studentManager.getStudentCount();
        if (count == 0) {
            summaryLabel.setText("Total Records: 0 (No students saved yet)");
        } else {
            summaryLabel.setText(String.format("Total Records: %d   |   Class Average: %.2f%%",
                    count, studentManager.getClassAverage()));
        }
    }

    private void handleDeleteSelected() {
        int selectedViewRow = studentsTable.getSelectedRow();
        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student row to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Convert view index to model index in case the user sorted the table
        int modelRow = studentsTable.convertRowIndexToModel(selectedViewRow);
        String rollNo = String.valueOf(tableModel.getValueAt(modelRow, 0));
        String name = String.valueOf(tableModel.getValueAt(modelRow, 1));

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete record for " + name + " (Roll No: " + rollNo + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            studentManager.removeStudent(modelRow);
            loadStudentData();
        }
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(GradeStyle.FONT_BUTTON);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(135, 34));
        return button;
    }

    /**
     * Custom cell renderer that highlights each student's letter grade.
     */
    private static class GradeCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(GradeStyle.FONT_BUTTON);

            if (!isSelected && value != null) {
                String grade = value.toString();
                c.setForeground(GradeStyle.getGradeForeground(grade));
                c.setBackground(GradeStyle.getGradeBackground(grade));
            }
            return c;
        }
    }
}
