package studentgradecalculator.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Shared visual palette, typography, and grade color mappings
 * used across the application's Swing components.
 */
public final class GradeStyle {

    public static final Color BG_WINDOW = new Color(244, 246, 250);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(30, 58, 138);
    public static final Color BG_RESULT_CARD = new Color(248, 250, 252);
    public static final Color BORDER_SUBTLE = new Color(218, 224, 234);

    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color BTN_PRIMARY = new Color(37, 99, 235);
    public static final Color BTN_SUCCESS = new Color(22, 163, 74);
    public static final Color BTN_INFO = new Color(14, 116, 144);
    public static final Color BTN_NEUTRAL = new Color(100, 116, 139);
    public static final Color BTN_DANGER = new Color(220, 38, 38);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_RESULT_VALUE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_FOOTER = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_FOOTER_BOLD = new Font("Segoe UI", Font.BOLD, 11);

    private GradeStyle() {
    }

    /**
     * Returns a foreground color corresponding to the given letter grade.
     * @param grade
     * @return 
     */
    public static Color getGradeForeground(String grade) {
        if (grade == null) {
            return TEXT_PRIMARY;
        }
        switch (grade) {
            case "A+":
            case "A":
                return new Color(21, 128, 61);
            case "B":
                return new Color(29, 78, 216);
            case "C":
                return new Color(180, 83, 9);
            case "D":
                return new Color(194, 65, 12);
            case "F":
                return new Color(185, 28, 28);
            default:
                return TEXT_PRIMARY;
        }
    }

    /**
     * Returns a soft badge background color corresponding to the given letter grade.
     * @param grade
     * @return 
     */
    public static Color getGradeBackground(String grade) {
        if (grade == null) {
            return BG_RESULT_CARD;
        }
        switch (grade) {
            case "A+":
            case "A":
                return new Color(220, 252, 231);
            case "B":
                return new Color(219, 234, 254);
            case "C":
                return new Color(254, 243, 199);
            case "D":
                return new Color(255, 237, 213);
            case "F":
                return new Color(254, 226, 226);
            default:
                return BG_RESULT_CARD;
        }
    }
}
