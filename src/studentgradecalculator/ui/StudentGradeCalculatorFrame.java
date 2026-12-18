package studentgradecalculator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import studentgradecalculator.model.Student;
import studentgradecalculator.service.GradeCalculator;
import studentgradecalculator.service.GradeCalculator.ValidationException;
import studentgradecalculator.service.StudentManager;

/**
 * Main Swing JFrame for the Student Grade Calculator application.
 * Accepts student identity and 5 subject marks, computes total/average/grade,
 * and allows saving to an ArrayList and viewing records in a JTable.
 */
public final class StudentGradeCalculatorFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient GradeCalculator gradeCalculator;
    private final transient StudentManager studentManager;

    // Input fields
    private JTextField nameField;
    private JTextField rollNumberField;
    private JTextField[] subjectFields;

    // Result display labels
    private JLabel totalValueLabel;
    private JLabel averageValueLabel;
    private JLabel gradeValueLabel;
    private JLabel statusValueLabel;

    // Footer status label
    private JLabel savedCountLabel;

    // Buttons
    private JButton calculateButton;
    private JButton clearButton;
    private JButton saveButton;
    private JButton viewButton;
    private JButton exitButton;

    public StudentGradeCalculatorFrame() {
        this.gradeCalculator = new GradeCalculator();
        this.studentManager = new StudentManager();

        initWindow();
        initComponents();
        resetResultDisplay();
        updateSavedCountLabel();
    }

    private void initWindow() {
        setTitle("Student Grade Calculator");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
        setMinimumSize(new Dimension(640, 620));
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout(0, 12));
        rootPanel.setBackground(GradeStyle.BG_WINDOW);

        // Top Header Banner
        rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // Center Content (Form + Results + Action Buttons)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(GradeStyle.BG_WINDOW);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(4, 18, 8, 18));

        contentPanel.add(createInputCard());
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(createResultCard());
        contentPanel.add(Box.createVerticalStrut(14));
        contentPanel.add(createButtonBar());

        rootPanel.add(contentPanel, BorderLayout.CENTER);

        // Bottom Footer Bar
        rootPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        setContentPane(rootPanel);
        getRootPane().setDefaultButton(calculateButton);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GradeStyle.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Student Grade Calculator");
        title.setFont(GradeStyle.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Enter student details and marks in 5 subjects (0 - 100) to calculate total, average, and grade");
        subtitle.setFont(GradeStyle.FONT_SUBTITLE);
        subtitle.setForeground(new Color(203, 213, 225));

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        textGroup.setOpaque(false);
        textGroup.add(title);
        textGroup.add(subtitle);

        header.add(textGroup, BorderLayout.WEST);
        return header;
    }

    private JPanel createInputCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(GradeStyle.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GradeStyle.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Section: Student Details
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        JLabel studentSection = new JLabel("Student Information");
        studentSection.setFont(GradeStyle.FONT_SECTION);
        studentSection.setForeground(GradeStyle.BG_HEADER);
        card.add(studentSection, gbc);

        gbc.gridwidth = 1;

        // Student Name
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        card.add(createFieldLabel("Student Name:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        nameField = createInputField("Enter student's full name");
        card.add(nameField, gbc);

        // Roll Number
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        card.add(createFieldLabel("Roll Number:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.4;
        rollNumberField = createInputField("e.g. 101");
        card.add(rollNumberField, gbc);

        // Section: Subject Marks
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(14, 6, 6, 6);
        JLabel marksSection = new JLabel("Subject Marks (Out of 100 each)");
        marksSection.setFont(GradeStyle.FONT_SECTION);
        marksSection.setForeground(GradeStyle.BG_HEADER);
        card.add(marksSection, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 6, 6, 6);

        subjectFields = new JTextField[GradeCalculator.SUBJECT_COUNT];
        for (int i = 0; i < GradeCalculator.SUBJECT_COUNT; i++) {
            int row = 3 + (i / 2);
            int colPair = (i % 2) * 2;

            gbc.gridy = row;
            gbc.gridx = colPair;
            gbc.weightx = 0.0;
            card.add(createFieldLabel("Subject " + (i + 1) + " Marks:"), gbc);

            gbc.gridx = colPair + 1;
            gbc.weightx = 0.5;
            subjectFields[i] = createInputField("0 - 100");
            card.add(subjectFields[i], gbc);
        }

        return card;
    }

    private JPanel createResultCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(GradeStyle.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GradeStyle.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(12, 16, 14, 16)
        ));

        JLabel title = new JLabel("Calculated Result");
        title.setFont(GradeStyle.FONT_SECTION);
        title.setForeground(GradeStyle.BG_HEADER);
        card.add(title, BorderLayout.NORTH);

        JPanel metricsGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        metricsGrid.setOpaque(false);

        totalValueLabel = createMetricValueLabel();
        averageValueLabel = createMetricValueLabel();
        gradeValueLabel = createMetricValueLabel();
        statusValueLabel = createMetricValueLabel();

        metricsGrid.add(createMetricTile("Total Marks ( / 500 )", totalValueLabel));
        metricsGrid.add(createMetricTile("Average ( / 100 )", averageValueLabel));
        metricsGrid.add(createMetricTile("Grade", gradeValueLabel));
        metricsGrid.add(createMetricTile("Status", statusValueLabel));

        card.add(metricsGrid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMetricTile(String caption, JLabel valueLabel) {
        JPanel tile = new JPanel(new BorderLayout(0, 4));
        tile.setBackground(GradeStyle.BG_RESULT_CARD);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GradeStyle.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel captionLabel = new JLabel(caption, SwingConstants.CENTER);
        captionLabel.setFont(GradeStyle.FONT_SUBTITLE);
        captionLabel.setForeground(GradeStyle.TEXT_MUTED);

        tile.add(captionLabel, BorderLayout.NORTH);
        tile.add(valueLabel, BorderLayout.CENTER);
        return tile;
    }

    private JPanel createButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        bar.setOpaque(false);

        calculateButton = createButton("Calculate", GradeStyle.BTN_PRIMARY);
        calculateButton.addActionListener(e -> handleCalculate());

        clearButton = createButton("Clear", GradeStyle.BTN_NEUTRAL);
        clearButton.addActionListener(e -> handleClear());

        saveButton = createButton("Save Student", GradeStyle.BTN_SUCCESS);
        saveButton.addActionListener(e -> handleSaveStudent());

        viewButton = createButton("View Students", GradeStyle.BTN_INFO);
        viewButton.addActionListener(e -> handleViewStudents());

        exitButton = createButton("Exit", GradeStyle.BTN_DANGER);
        exitButton.addActionListener(e -> handleExit());

        bar.add(calculateButton);
        bar.add(clearButton);
        bar.add(saveButton);
        bar.add(viewButton);
        bar.add(exitButton);

        return bar;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(236, 240, 246));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GradeStyle.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));

        JLabel legendLabel = new JLabel("Grade Scale:  A+ (90-100)  |  A (80-89)  |  B (70-79)  |  C (60-69)  |  D (50-59)  |  F (<50)");
        legendLabel.setFont(GradeStyle.FONT_FOOTER);
        legendLabel.setForeground(GradeStyle.TEXT_MUTED);

        savedCountLabel = new JLabel();
        savedCountLabel.setFont(GradeStyle.FONT_FOOTER_BOLD);
        savedCountLabel.setForeground(GradeStyle.TEXT_PRIMARY);

        footer.add(legendLabel, BorderLayout.WEST);
        footer.add(savedCountLabel, BorderLayout.EAST);
        return footer;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(GradeStyle.FONT_LABEL);
        label.setForeground(GradeStyle.TEXT_PRIMARY);
        return label;
    }

    private JTextField createInputField(String tooltip) {
        JTextField field = new JTextField(12);
        field.setFont(GradeStyle.FONT_INPUT);
        field.setToolTipText(tooltip);
        field.setPreferredSize(new Dimension(140, 30));
        return field;
    }

    private JLabel createMetricValueLabel() {
        JLabel label = new JLabel("-", SwingConstants.CENTER);
        label.setFont(GradeStyle.FONT_RESULT_VALUE);
        label.setForeground(GradeStyle.TEXT_PRIMARY);
        label.setOpaque(true);
        label.setBackground(GradeStyle.BG_RESULT_CARD);
        return label;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(GradeStyle.FONT_BUTTON);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(114, 36));
        return button;
    }

    /**
     * Collects text inputs, validates them via GradeCalculator, and updates the result panel.
     * Returns null if validation fails (and displays an error dialog).
     */
    private Student validateAndDisplayResult() {
        String[] markInputs = new String[GradeCalculator.SUBJECT_COUNT];
        for (int i = 0; i < GradeCalculator.SUBJECT_COUNT; i++) {
            markInputs[i] = subjectFields[i].getText();
        }

        try {
            Student student = gradeCalculator.validateAndCalculate(
                    nameField.getText(),
                    rollNumberField.getText(),
                    markInputs
            );
            displayResult(student);
            return student;
        } catch (ValidationException ex) {
            showValidationError(ex);
            return null;
        }
    }

    private void displayResult(Student student) {
        totalValueLabel.setText(GradeCalculator.formatNumber(student.getTotal()) + " / 500");
        averageValueLabel.setText(String.format("%.2f%%", student.getAverage()));

        String grade = student.getGrade();
        gradeValueLabel.setText(grade);
        gradeValueLabel.setForeground(GradeStyle.getGradeForeground(grade));
        gradeValueLabel.setBackground(GradeStyle.getGradeBackground(grade));

        boolean passed = !"F".equals(grade);
        statusValueLabel.setText(passed ? "PASS" : "FAIL");
        statusValueLabel.setForeground(passed ? new Color(21, 128, 61) : new Color(185, 28, 28));
    }

    private void resetResultDisplay() {
        totalValueLabel.setText("—");
        averageValueLabel.setText("—");
        gradeValueLabel.setText("—");
        gradeValueLabel.setForeground(GradeStyle.TEXT_PRIMARY);
        gradeValueLabel.setBackground(GradeStyle.BG_RESULT_CARD);
        statusValueLabel.setText("—");
        statusValueLabel.setForeground(GradeStyle.TEXT_PRIMARY);
    }

    private void showValidationError(ValidationException ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Input Validation Error",
                JOptionPane.ERROR_MESSAGE
        );

        JTextField targetField;
        int idx = ex.getFieldIndex();
        if (idx == -2) {
            targetField = nameField;
        } else if (idx == -1) {
            targetField = rollNumberField;
        } else if (idx >= 0 && idx < subjectFields.length) {
            targetField = subjectFields[idx];
        } else {
            return;
        }

        targetField.requestFocusInWindow();
        targetField.selectAll();
    }

    private void handleCalculate() {
        validateAndDisplayResult();
    }

    private void handleClear() {
        nameField.setText("");
        rollNumberField.setText("");
        for (JTextField field : subjectFields) {
            field.setText("");
        }
        resetResultDisplay();
        nameField.requestFocusInWindow();
    }

    private void handleSaveStudent() {
        Student student = validateAndDisplayResult();
        if (student == null) {
            return;
        }

        if (studentManager.existsByRollNumber(student.getRollNumber())) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "A student with Roll Number \"" + student.getRollNumber() + "\" already exists.\n"
                    + "Do you want to update the existing record?",
                    "Duplicate Roll Number",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (choice == JOptionPane.YES_OPTION) {
                studentManager.updateByRollNumber(student);
                updateSavedCountLabel();
                JOptionPane.showMessageDialog(
                        this,
                        "Student record updated successfully!",
                        "Record Updated",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            return;
        }

        studentManager.addStudent(student);
        updateSavedCountLabel();
        JOptionPane.showMessageDialog(
                this,
                "Student record for " + student.getName() + " saved successfully!",
                "Record Saved",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleViewStudents() {
        ViewStudentsDialog dialog = new ViewStudentsDialog(this, studentManager);
        dialog.setVisible(true);
        // Refresh footer count in case records were deleted in the dialog
        updateSavedCountLabel();
    }

    private void handleExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?\nUnsaved records are stored only in memory for this session.",
                "Exit Application",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private void updateSavedCountLabel() {
        savedCountLabel.setText("Saved Records: " + studentManager.getStudentCount());
    }
}
