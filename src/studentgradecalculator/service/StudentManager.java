package studentgradecalculator.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import studentgradecalculator.model.Student;

/**
 * Manages temporary in-memory storage of Student records using an ArrayList.
 * No database is used; records persist for the duration of the application session.
 */
public class StudentManager {

    private final ArrayList<Student> students;

    public StudentManager() {
        this.students = new ArrayList<>();
    }

    /**
     * Adds a new student record to the list.
     *
     * @param student the student record to save
     */
    public void addStudent(Student student) {
        students.add(student);
    }

    /**
     * Checks if a student with the given roll number already exists (case-insensitive).
     *
     * @param rollNumber roll number to search for
     * @return true if a matching record exists
     */
    public boolean existsByRollNumber(String rollNumber) {
        return findIndexByRollNumber(rollNumber) >= 0;
    }

    /**
     * Replaces an existing student record matching the same roll number.
     *
     * @param updatedStudent updated student record
     * @return true if an existing record was found and replaced
     */
    public boolean updateByRollNumber(Student updatedStudent) {
        int index = findIndexByRollNumber(updatedStudent.getRollNumber());
        if (index >= 0) {
            students.set(index, updatedStudent);
            return true;
        }
        return false;
    }

    /**
     * Removes a student record at the specified index.
     *
     * @param index position in the list
     */
    public void removeStudent(int index) {
        if (index >= 0 && index < students.size()) {
            students.remove(index);
        }
    }

    /**
     * Returns an unmodifiable view of all saved students.
     */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    /**
     * Returns the number of saved student records.
     */
    public int getStudentCount() {
        return students.size();
    }

    /**
     * Computes the overall class average across all saved students.
     *
     * @return mean average score, or 0.0 if no students are saved
     */
    public double getClassAverage() {
        if (students.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student s : students) {
            sum += s.getAverage();
        }
        return sum / students.size();
    }

    private int findIndexByRollNumber(String rollNumber) {
        if (rollNumber == null) {
            return -1;
        }
        String target = rollNumber.trim();
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getRollNumber().equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }
}
