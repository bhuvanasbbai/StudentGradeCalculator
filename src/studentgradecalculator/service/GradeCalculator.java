package studentgradecalculator.service;

import studentgradecalculator.model.Student;

/**
 * Handles input validation, marks calculation (total and average),
 * and grade assignment rules.
 */
public class GradeCalculator {

    public static final int SUBJECT_COUNT = 5;
    public static final double MIN_MARK = 0.0;
    public static final double MAX_MARK = 100.0;
    public static final double MAX_TOTAL = SUBJECT_COUNT * MAX_MARK;

    /**
     * Custom exception used to identify which input field failed validation
     * so the GUI can focus the offending field for the user.
     */
    public static class ValidationException extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;
        private final int fieldIndex; // -2 = name, -1 = rollNumber, 0..4 = subject index

        public ValidationException(String message, int fieldIndex) {
            super(message);
            this.fieldIndex = fieldIndex;
        }

        public int getFieldIndex() {
            return fieldIndex;
        }
    }

    /**
     * Validates all student inputs and returns a fully populated Student object.
     *
     * @param nameInput       raw text from Student Name field
     * @param rollNumberInput raw text from Roll Number field
     * @param markInputs      raw text values from the 5 Subject mark fields
     * @return validated and calculated Student instance
     * @throws ValidationException if any input is empty, non-numeric, or out of range
     */
    public Student validateAndCalculate(String nameInput, String rollNumberInput, String[] markInputs) {
        String name = validateRequiredText(nameInput, "Student Name", -2);
        String rollNumber = validateRequiredText(rollNumberInput, "Roll Number", -1);

        if (markInputs == null || markInputs.length != SUBJECT_COUNT) {
            throw new IllegalArgumentException("Exactly " + SUBJECT_COUNT + " subject marks are required.");
        }

        double[] marks = new double[SUBJECT_COUNT];
        for (int i = 0; i < SUBJECT_COUNT; i++) {
            marks[i] = parseAndValidateMark(markInputs[i], "Subject " + (i + 1) + " Marks", i);
        }

        double total = calculateTotal(marks);
        double average = calculateAverage(total);
        String grade = assignGrade(average);

        return new Student(name, rollNumber, marks, total, average, grade);
    }

    private String validateRequiredText(String input, String fieldLabel, int fieldIndex) {
        if (input == null || input.trim().isEmpty()) {
            throw new ValidationException(fieldLabel + " cannot be empty.", fieldIndex);
        }
        return input.trim();
    }

    /**
     * Parses and validates a single subject mark (must be non-empty, numeric, and 0-100).
     */
    private double parseAndValidateMark(String input, String fieldLabel, int subjectIndex) {
        if (input == null || input.trim().isEmpty()) {
            throw new ValidationException(fieldLabel + " cannot be empty.", subjectIndex);
        }

        String trimmed = input.trim();

        // Reject Java float/double type suffixes like "85d" or "85f"
        char lastChar = trimmed.charAt(trimmed.length() - 1);
        if (lastChar == 'd' || lastChar == 'D' || lastChar == 'f' || lastChar == 'F') {
            throw new ValidationException(fieldLabel + " must be a valid numeric value.", subjectIndex);
        }

        double mark;
        try {
            mark = Double.parseDouble(trimmed);
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldLabel + " must be a valid numeric value.", subjectIndex);
        }

        if (Double.isNaN(mark) || Double.isInfinite(mark)) {
            throw new ValidationException(fieldLabel + " must be a valid numeric value.", subjectIndex);
        }

        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new ValidationException(
                    fieldLabel + " must be between 0 and 100.", subjectIndex);
        }

        return mark;
    }

    /**
     * Calculates the total marks across all subjects (out of 500).
     *
     * @param marks array of subject marks
     * @return sum of marks
     */
    public double calculateTotal(double[] marks) {
        double total = 0.0;
        for (double mark : marks) {
            total += mark;
        }
        return total;
    }

    /**
     * Calculates the average marks out of 100.
     *
     * @param total total marks out of 500
     * @return average mark (0 to 100)
     */
    public double calculateAverage(double total) {
        return total / SUBJECT_COUNT;
    }

    /**
     * Assigns a letter grade based on the average mark:
     * 90-100: A+, 80-89: A, 70-79: B, 60-69: C, 50-59: D, Below 50: F.
     *
     * @param average average mark out of 100
     * @return corresponding letter grade
     */
    public String assignGrade(double average) {
        if (average >= 90.0) {
            return "A+";
        } else if (average >= 80.0) {
            return "A";
        } else if (average >= 70.0) {
            return "B";
        } else if (average >= 60.0) {
            return "C";
        } else if (average >= 50.0) {
            return "D";
        } else {
            return "F";
        }
    }

    /**
     * Formats numeric values cleanly (omits ".00" for whole numbers,
     * otherwise displays up to 2 decimal places).
     */
    public static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-9) {
            return String.format("%.0f", value);
        }
        return String.format("%.2f", value);
    }
}
