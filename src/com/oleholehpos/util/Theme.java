package com.oleholehpos.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class Theme {
    public static final Color CHARCOAL = Color.decode("#2C2C2C");
    public static final Color ON_CHARCOAL = Color.decode("#FFFFFF");
    public static final Color SOFT_GRAY = Color.decode("#D9D9D9");
    public static final Color ON_SOFT_GRAY = Color.decode("#2C2C2C");

    public static final Color DARK_BG = Color.decode("#121414");
    public static final Color LIGHT_BG = Color.decode("#FAF9F9");
    public static final Color SURFACE = Color.decode("#FFFFFF");
    public static final Color SURFACE_LOW = Color.decode("#F4F3F3");
    public static final Color SURFACE_MID = Color.decode("#EEEEEE");
    public static final Color ON_SURFACE = Color.decode("#1A1C1C");
    public static final Color ON_SURFACE_VARIANT = Color.decode("#444748");
    public static final Color OUTLINE = Color.decode("#747878");
    public static final Color OUTLINE_VARIANT = Color.decode("#C4C7C7");
    public static final Color MUTED_ON_DARK = Color.decode("#9E9E9E");

    public static final Color SUCCESS = Color.decode("#15803D");
    public static final Color SUCCESS_BG = Color.decode("#DCFCE7");
    public static final Color WARNING = Color.decode("#B45309");
    public static final Color WARNING_BG = Color.decode("#FEF3C7");
    public static final Color ERROR = Color.decode("#BA1A1A");
    public static final Color ERROR_BG = Color.decode("#FFDAD6");

    private static final String HEADING_FAMILY = resolveFont("Red Hat Text", "Segoe UI", "SansSerif");
    private static final String BODY_FAMILY = resolveFont("Instrument Sans", "Segoe UI", "SansSerif");
    private static final String MONO_FAMILY = resolveFont("Spline Sans Mono", "Consolas", "Monospaced");

    public static final Font DISPLAY_LG = new Font(HEADING_FAMILY, Font.BOLD, 32);
    public static final Font HEADLINE_LG = new Font(HEADING_FAMILY, Font.BOLD, 24);
    public static final Font HEADLINE_MD = new Font(HEADING_FAMILY, Font.BOLD, 20);
    public static final Font TITLE_MD = new Font(HEADING_FAMILY, Font.BOLD, 16);
    public static final Font BODY_MD = new Font(BODY_FAMILY, Font.PLAIN, 14);
    public static final Font BODY_SM = new Font(BODY_FAMILY, Font.PLAIN, 12);
    public static final Font LABEL_LG = new Font(BODY_FAMILY, Font.BOLD, 14);
    public static final Font LABEL_SM = new Font(BODY_FAMILY, Font.BOLD, 12);
    public static final Font MONO_MD = new Font(MONO_FAMILY, Font.PLAIN, 13);

    private Theme() {
    }

    private static String resolveFont(String preferred, String fallback1, String fallback2) {
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String f : available) {
            if (f.equalsIgnoreCase(preferred)) return preferred;
        }
        for (String f : available) {
            if (f.equalsIgnoreCase(fallback1)) return fallback1;
        }
        return fallback2;
    }

    public static JTextField createSharpTextField(Color bg, Color fg) {
        JTextField field = new JTextField();
        styleSharpField(field, bg, fg);
        return field;
    }

    public static JPasswordField createSharpPasswordField(Color bg, Color fg) {
        JPasswordField field = new JPasswordField();
        styleSharpField(field, bg, fg);
        return field;
    }

    private static void styleSharpField(JTextField field, Color bg, Color fg) {
        field.setBackground(bg);
        field.setForeground(fg);
        field.setCaretColor(fg);
        field.setFont(BODY_MD);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    public static JButton createSharpButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(LABEL_LG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        return btn;
    }

    public static Border createOutlineBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OUTLINE_VARIANT, 1),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)
        );
    }
}