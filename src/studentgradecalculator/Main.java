package studentgradecalculator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import studentgradecalculator.ui.StudentGradeCalculatorFrame;

/**
 * Application entry point for the Student Grade Calculator.
 */
public class Main {

    public static void main(String[] args) {
        // Apply Nimbus Look & Feel for consistent, modern Swing rendering
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if Nimbus is unavailable
        }

        // Launch the Swing UI safely on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            StudentGradeCalculatorFrame frame = new StudentGradeCalculatorFrame();
            frame.setVisible(true);
        });
    }
}
