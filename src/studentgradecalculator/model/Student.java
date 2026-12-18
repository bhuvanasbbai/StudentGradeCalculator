package studentgradecalculator.model;

import java.util.Arrays;

/**
 * Domain model representing a student and their marks across five subjects,
 * along with calculated total, average, and letter grade.
 */
public class Student {

    private String name;
    private String rollNumber;
    private double[] marks;
    private double total;
    private double average;
    private String grade;

    /**
     * Constructs a new Student record with all calculated fields.
     *
     * @param name       student's full name
     * @param rollNumber unique roll number identifier
     * @param marks      array of 5 subject marks (each 0 to 100)
     * @param total      total marks out of 500
     * @param average    average marks out of 100
     * @param grade      assigned letter grade (A+, A, B, C, D, or F)
     */
    public Student(String name, String rollNumber, double[] marks,
                   double total, double average, String grade) {
        this.name = name;
        this.rollNumber = rollNumber;
        // Defensive copy to protect internal state from external array mutation
        this.marks = Arrays.copyOf(marks, marks.length);
        this.total = total;
        this.average = average;
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public double[] getMarks() {
        return Arrays.copyOf(marks, marks.length);
    }

    public void setMarks(double[] marks) {
        this.marks = Arrays.copyOf(marks, marks.length);
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return String.format("Student[roll=%s, name=%s, total=%.2f, avg=%.2f, grade=%s]",
                rollNumber, name, total, average, grade);
    }
}
