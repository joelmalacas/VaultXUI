package Theme;

import java.awt.*;

public class Theme {
    // Background layers
    public static final Color BG_DARK      = new Color(10, 12, 18);
    public static final Color BG_PANEL     = new Color(16, 20, 30);
    public static final Color BG_CARD      = new Color(22, 28, 42);
    public static final Color BG_CARD_HOV  = new Color(28, 36, 54);
    public static final Color BG_INPUT     = new Color(14, 18, 28);

    // Accent — electric teal
    public static final Color ACCENT       = new Color(0, 210, 180);
    public static final Color ACCENT_DIM   = new Color(0, 140, 120);
    public static final Color ACCENT_GLOW  = new Color(0, 210, 180, 40);

    // Danger
    public static final Color DANGER       = new Color(255, 75, 95);
    public static final Color DANGER_DIM   = new Color(180, 40, 55);

    // Warning
    public static final Color WARN         = new Color(255, 190, 50);

    // Text
    public static final Color TEXT_PRIMARY  = new Color(220, 230, 245);
    public static final Color TEXT_SECONDARY= new Color(110, 130, 160);
    public static final Color TEXT_MUTED    = new Color(60, 75, 100);

    // Border
    public static final Color BORDER        = new Color(35, 45, 65);
    public static final Color BORDER_FOCUS  = new Color(0, 210, 180, 120);

    // Fonts — using built-in monospace + sans for a terminal-vault feel
    public static final Font FONT_TITLE    = new Font("Courier New", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE = new Font("Courier New", Font.PLAIN, 13);
    public static final Font FONT_LABEL    = new Font("Courier New", Font.BOLD, 11);
    public static final Font FONT_BODY     = new Font("Courier New", Font.PLAIN, 12);
    public static final Font FONT_INPUT    = new Font("Courier New", Font.PLAIN, 13);
    public static final Font FONT_MONO     = new Font("Courier New", Font.PLAIN, 12);
    public static final Font FONT_ICON     = new Font("Dialog", Font.PLAIN, 16);

    // Strength colors
    public static final Color[] STRENGTH_COLORS = {
            new Color(255, 75, 95),   // weak
            new Color(255, 140, 50),  // fair
            new Color(255, 210, 50),  // good
            new Color(80, 220, 130),  // strong
            new Color(0, 210, 180),   // very strong
    };
}