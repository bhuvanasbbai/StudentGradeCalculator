# Student Grade Calculator

A Java Swing desktop application that accepts student details and marks across five subjects, validates inputs, calculates total (out of 500), average (out of 100), and letter grade, stores records temporarily in an `ArrayList`, and displays saved students in a `JTable`.

## Project Structure

- `src/studentgradecalculator/Main.java` — Application entry point (configures Nimbus Look & Feel and launches the GUI).
- `src/studentgradecalculator/model/Student.java` — Student domain model.
- `src/studentgradecalculator/service/GradeCalculator.java` — Input validation, total/average calculation, and grade assignment.
- `src/studentgradecalculator/service/StudentManager.java` — In-memory `ArrayList<Student>` storage manager.
- `src/studentgradecalculator/ui/GradeStyle.java` — Shared UI palette, fonts, and grade color styling.
- `src/studentgradecalculator/ui/StudentGradeCalculatorFrame.java` — Main `JFrame` window.
- `src/studentgradecalculator/ui/ViewStudentsDialog.java` — Modal `JDialog` containing the `JTable` of saved students.

## Grading Scale

| Average (%) | Grade |
|-------------|-------|
| 90 – 100    | A+    |
| 80 – 89     | A     |
| 70 – 79     | B     |
| 60 – 69     | C     |
| 50 – 59     | D     |
| Below 50    | F     |

## Running in Apache NetBeans

1. Open **Apache NetBeans**.
2. Go to **File -> Open Project...**.
3. Select the `StudentGradeCalculator` folder and click **Open Project**.
   *(NetBeans will automatically generate `nbproject/build-impl.xml` if needed.)*
4. Click **Run Project** (or press **F6**). The main class `studentgradecalculator.Main` is preconfigured.

## Running from Command Line

```powershell
javac -d build/classes src/studentgradecalculator/model/Student.java src/studentgradecalculator/service/*.java src/studentgradecalculator/ui/*.java src/studentgradecalculator/Main.java
java -cp build/classes studentgradecalculator.Main
```
