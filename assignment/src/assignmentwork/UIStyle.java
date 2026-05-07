package assignmentwork;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Reusable Swing styling helpers.
 * Call after initComponents() so the NetBeans GUI builder remains usable.
 */
public final class UIStyle {
    private UIStyle() {}

    public static void applyAppDefaults() {
        setUiDefaults();
        tryNimbus();
    }

    private static void tryNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {
        }
    }

    private static void setUiDefaults() {
        UIManager.put("defaultFont", Theme.FONT_BASE);
        UIManager.put("Label.font", Theme.FONT_BASE);
        UIManager.put("Button.font", Theme.FONT_BASE_BOLD);
        UIManager.put("TextField.font", Theme.FONT_BASE);
        UIManager.put("PasswordField.font", Theme.FONT_BASE);
        UIManager.put("ComboBox.font", Theme.FONT_BASE);
        UIManager.put("Table.font", Theme.FONT_BASE);
        UIManager.put("TableHeader.font", Theme.FONT_BASE_BOLD);
        UIManager.put("OptionPane.messageFont", Theme.FONT_BASE);
        UIManager.put("OptionPane.buttonFont", Theme.FONT_BASE_BOLD);
    }

    public static void styleFrame(JFrame f, String title) {
        if (title != null) f.setTitle(title);
        f.getContentPane().setBackground(Theme.BG_APP);
        if (f.getRootPane() != null) {
            f.getRootPane().setBorder(new EmptyBorder(10, 10, 10, 10));
        }
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setOpaque(true);
        p.setBackground(Theme.BG_SURFACE);
        p.setBorder(compound(roundLine(Theme.BORDER, 12), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    public static Border roundLine(Color color, int thickness) {
        // Swing doesn't have rounded border built-in; LineBorder supports rounded corners.
        return new LineBorder(color, 1, true);
    }

    public static Border compound(Border outer, Border inner) {
        return new CompoundBorder(outer, inner);
    }

    public static void styleTitle(JLabel l) {
        l.setFont(Theme.FONT_H1);
        l.setForeground(Theme.TEXT_PRIMARY);
    }

    public static void styleSubtitle(JLabel l) {
        l.setFont(Theme.FONT_BASE);
        l.setForeground(Theme.TEXT_MUTED);
    }

    public static void stylePrimaryButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(Theme.PRIMARY);
        b.setForeground(Color.WHITE);
        addHover(b, Theme.PRIMARY, Theme.PRIMARY_HOVER);
    }

    public static void styleSecondaryButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(Theme.TABLE_HEADER_BG);
        b.setForeground(Theme.TEXT_PRIMARY);
        addHover(b, Theme.TABLE_HEADER_BG, new Color(0xE8EEF7));
    }

    public static void styleDangerButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(Theme.DANGER);
        b.setForeground(Color.WHITE);
        addHover(b, Theme.DANGER, new Color(0xB91C1C));
    }

    private static void styleButtonBase(JButton b) {
        b.setFont(Theme.FONT_BASE_BOLD);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
    }

    private static void addHover(AbstractButton b, Color normal, Color hover) {
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(hover);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(normal);
            }
        });
    }

    public static void styleTextField(JTextField t) {
        t.setFont(Theme.FONT_BASE);
        t.setBorder(textFieldBorder(false));
        t.setBackground(Color.WHITE);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setCaretColor(Theme.TEXT_PRIMARY);
        installFocusBorder(t);
    }

    public static void stylePasswordField(JPasswordField t) {
        t.setFont(Theme.FONT_BASE);
        t.setBorder(textFieldBorder(false));
        t.setBackground(Color.WHITE);
        t.setForeground(Theme.TEXT_PRIMARY);
        t.setCaretColor(Theme.TEXT_PRIMARY);
        installFocusBorder(t);
    }

    private static Border textFieldBorder(boolean focused) {
        Color c = focused ? Theme.BORDER_FOCUS : Theme.BORDER;
        return compound(new LineBorder(c, 1, true), new EmptyBorder(9, 10, 9, 10));
    }

    private static void installFocusBorder(JComponent c) {
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                c.setBorder(textFieldBorder(true));
            }
            @Override public void focusLost(FocusEvent e) {
                c.setBorder(textFieldBorder(false));
            }
        });
    }

    public static void styleTable(JTable table) {
        table.setFont(Theme.FONT_BASE);
        table.setRowHeight(28);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.TABLE_SELECTION_BG);
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.BORDER);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.FONT_BASE_BOLD);
        header.setBackground(Theme.TABLE_HEADER_BG);
        header.setForeground(Theme.TEXT_PRIMARY);
        header.setBorder(new LineBorder(Theme.BORDER, 1, false));
        header.setReorderingAllowed(false);

        // Alternating rows renderer (keeps selection colors)
        TableCellRenderer existing = table.getDefaultRenderer(Object.class);
        table.setDefaultRenderer(Object.class, (tbl, value, isSelected, hasFocus, row, col) -> {
            Component c = existing.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
            if (!isSelected) {
                c.setBackground((row % 2 == 0) ? Color.WHITE : Theme.TABLE_ROW_ALT);
                c.setForeground(Theme.TEXT_PRIMARY);
            }
            if (c instanceof JComponent jc) {
                jc.setBorder(new EmptyBorder(0, 10, 0, 10));
            }
            return c;
        });

        // Align header padding
        DefaultTableCellRenderer headerR = new DefaultTableCellRenderer();
        headerR.setHorizontalAlignment(SwingConstants.LEFT);
        headerR.setBorder(new EmptyBorder(8, 10, 8, 10));
        headerR.setOpaque(true);
        headerR.setBackground(Theme.TABLE_HEADER_BG);
        headerR.setForeground(Theme.TEXT_PRIMARY);
        header.setDefaultRenderer(headerR);
    }

    public static JPanel buildCenteredPage(JComponent centerCard) {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(true);
        page.setBackground(Theme.BG_APP);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.NONE;
        page.add(centerCard, gbc);
        return page;
    }
}

