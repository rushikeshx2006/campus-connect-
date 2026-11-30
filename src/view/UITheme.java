package view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * UITheme - Centralized UI styling, modern blue-and-white color palette,
 * typography, and custom component factories for CampusConnect.
 */
public class UITheme {

    // Modern Blue & Slate Color Palette
    public static final Color PRIMARY_NAVY     = new Color(30, 58, 138);   // #1E3A8A - Sidebar & Headers
    public static final Color PRIMARY_BLUE     = new Color(37, 99, 235);   // #2563EB - Primary Action Buttons
    public static final Color PRIMARY_HOVER    = new Color(29, 78, 216);   // #1D4ED8
    public static final Color SIDEBAR_HOVER    = new Color(49, 78, 160);   // #314EA0
    public static final Color SIDEBAR_ACTIVE   = new Color(59, 130, 246);  // #3B82F6

    public static final Color BG_LIGHT         = new Color(248, 250, 252); // #F8FAFC - Main Body BG
    public static final Color CARD_BG          = Color.WHITE;              // #FFFFFF
    public static final Color BORDER_COLOR     = new Color(226, 232, 240); // #E2E8F0

    public static final Color TEXT_DARK        = new Color(15, 23, 42);    // #0F172A
    public static final Color TEXT_MUTED       = new Color(100, 116, 139); // #64748B
    public static final Color TEXT_LIGHT       = Color.WHITE;

    // Status Colors
    public static final Color DANGER_RED       = new Color(239, 68, 68);   // #EF4444 (Lost)
    public static final Color DANGER_HOVER     = new Color(220, 38, 38);
    public static final Color WARNING_AMBER    = new Color(245, 158, 11);  // #F59E0B (Found)
    public static final Color SUCCESS_GREEN    = new Color(16, 185, 129);  // #10B981 (Returned/Resolved)
    public static final Color SUCCESS_HOVER    = new Color(5, 150, 105);
    public static final Color INFO_PURPLE      = new Color(99, 102, 241);  // #6366F1

    // Typography
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE     = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE  = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SECTION   = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY      = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_METRIC    = new Font(FONT_FAMILY, Font.BOLD, 28);

    /**
     * Creates a styled primary button with hover feedback.
     */
    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY_BLUE, PRIMARY_HOVER, Color.WHITE);
    }

    /**
     * Creates a styled success button with hover feedback.
     */
    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, SUCCESS_GREEN, SUCCESS_HOVER, Color.WHITE);
    }

    /**
     * Creates a styled danger button with hover feedback.
     */
    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER_RED, DANGER_HOVER, Color.WHITE);
    }

    /**
     * Creates a secondary outline button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(241, 245, 249));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        return btn;
    }

    /**
     * Internal button styling helper.
     */
    private static JButton createStyledButton(String text, Color baseColor, Color hoverColor, Color textColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(baseColor);
        btn.setForeground(textColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(hoverColor);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(baseColor);
                }
            }
        });
        return btn;
    }

    /**
     * Creates a styled single-line text input field.
     */
    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_DARK);
        tf.setBackground(Color.WHITE);
        tf.setCaretColor(PRIMARY_BLUE);
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
        return tf;
    }

    /**
     * Creates a styled password input field.
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_BODY);
        pf.setForeground(TEXT_DARK);
        pf.setBackground(Color.WHITE);
        pf.setCaretColor(PRIMARY_BLUE);
        pf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
        return pf;
    }

    /**
     * Creates a styled multi-line text area with scrolling.
     */
    public static JScrollPane createTextAreaWithScroll(JTextArea ta, int rows, int cols) {
        ta.setRows(rows);
        ta.setColumns(cols);
        ta.setFont(FONT_BODY);
        ta.setForeground(TEXT_DARK);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        return sp;
    }

    /**
     * Creates a styled combo box.
     */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(FONT_BODY);
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_DARK);
        cb.setFocusable(false);
        cb.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        return cb;
    }

    /**
     * Creates a standard form label.
     */
    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(TEXT_DARK);
        return label;
    }

    /**
     * Creates a white card panel with a subtle border and inner padding.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    /**
     * Creates a dashboard stat metric card.
     */
    public static JPanel createMetricCard(String title, String count, String subtitle, String iconSymbol, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        // Top Row: Icon symbol + Title
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel iconLabel = new JLabel(iconSymbol);
        iconLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 24));

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        titleLabel.setForeground(TEXT_MUTED);

        topRow.add(iconLabel, BorderLayout.WEST);
        topRow.add(titleLabel, BorderLayout.CENTER);

        // Center: Big count number
        JLabel countLabel = new JLabel(count);
        countLabel.setName("metricValue");
        countLabel.setFont(FONT_METRIC);
        countLabel.setForeground(accentColor);

        // Bottom: Subtitle
        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_SMALL);
        subLabel.setForeground(TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Applies full styling to a JTable, including customized table headers,
     * row heights, alternating row colors, and custom badge renderers.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(219, 234, 254)); // Soft light blue
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(PRIMARY_NAVY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        // Alternating row background renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                
                // Left padding
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(new EmptyBorder(0, 8, 0, 8));
                }

                // If this is the status or type column, color-code it
                String valStr = value != null ? value.toString() : "";
                if ("Lost".equalsIgnoreCase(valStr)) {
                    c.setForeground(DANGER_RED);
                    c.setFont(FONT_BODY_BOLD);
                } else if ("Found".equalsIgnoreCase(valStr)) {
                    c.setForeground(new Color(217, 119, 6)); // Darker amber for readability
                    c.setFont(FONT_BODY_BOLD);
                } else if ("Returned".equalsIgnoreCase(valStr) || "Resolved".equalsIgnoreCase(valStr)) {
                    c.setForeground(new Color(5, 150, 105)); // Forest green
                    c.setFont(FONT_BODY_BOLD);
                } else {
                    if (!isSelected) {
                        c.setForeground(TEXT_DARK);
                    }
                    c.setFont(FONT_BODY);
                }

                return c;
            }
        });
    }
}
