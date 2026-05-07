package assignmentwork;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralized design tokens for a consistent Swing theme.
 * Keep this class small and stable so forms can depend on it safely.
 */
public final class Theme {
    private Theme() {}

    // Base colors
    public static final Color BG_APP = new Color(0xF6F8FC);
    public static final Color BG_SURFACE = Color.WHITE;
    public static final Color BG_SIDEBAR = new Color(0x0F172A); // slate-900

    public static final Color TEXT_PRIMARY = new Color(0x0F172A);
    public static final Color TEXT_MUTED = new Color(0x64748B); // slate-500
    public static final Color TEXT_ON_DARK = new Color(0xE2E8F0); // slate-200

    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color BORDER_FOCUS = new Color(0x60A5FA); // blue-400

    // Brand / actions
    public static final Color PRIMARY = new Color(0x2563EB); // blue-600
    public static final Color PRIMARY_HOVER = new Color(0x1D4ED8); // blue-700

    public static final Color SUCCESS = new Color(0x16A34A); // green-600
    public static final Color WARNING = new Color(0xF59E0B); // amber-500
    public static final Color DANGER = new Color(0xDC2626); // red-600

    // Table
    public static final Color TABLE_HEADER_BG = new Color(0xF1F5F9); // slate-100
    public static final Color TABLE_ROW_ALT = new Color(0xF8FAFC); // slate-50
    public static final Color TABLE_SELECTION_BG = new Color(0xDBEAFE); // blue-100

    // Fonts (use logical fonts that exist on Windows)
    public static final Font FONT_BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BASE_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_H1 = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
}

