package utils;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * UIStyle - Professional Theming Utility
 * Supports DARK (default) and LIGHT modes
 * Dark: BG #0F172A, Sidebar #1E293B, Accent #38BDF8, Text #F8FAFC
 * Light: BG #F8FAFC, Sidebar #E2E8F0, Accent #0284C7, Text #0F172A
 */
public class UIStyle {

    public enum Theme { DARK, LIGHT }

    private static Theme currentTheme = Theme.DARK;

    // --- DARK MODE PALETTE ---
    public static final Color DARK_BG         = new Color(0x0F172A);
    public static final Color DARK_SIDEBAR     = new Color(0x1E293B);
    public static final Color DARK_CARD        = new Color(0x1E293B);
    public static final Color DARK_ACCENT      = new Color(0x38BDF8);
    public static final Color DARK_ACCENT2     = new Color(0x818CF8);
    public static final Color DARK_TEXT        = new Color(0xF8FAFC);
    public static final Color DARK_TEXT_MUTED  = new Color(0x94A3B8);
    public static final Color DARK_BORDER      = new Color(0x334155);
    public static final Color DARK_ROW_EVEN    = new Color(0x1E293B);
    public static final Color DARK_ROW_ODD     = new Color(0x263348);
    public static final Color DARK_HOVER       = new Color(0x0EA5E9);
    public static final Color DARK_SUCCESS     = new Color(0x22C55E);
    public static final Color DARK_WARNING     = new Color(0xF59E0B);
    public static final Color DARK_DANGER      = new Color(0xEF4444);
    public static final Color DARK_INPUT_BG    = new Color(0x0F172A);

    // --- LIGHT MODE PALETTE ---
    public static final Color LIGHT_BG         = new Color(0xF8FAFC);
    public static final Color LIGHT_SIDEBAR     = new Color(0xE2E8F0);
    public static final Color LIGHT_CARD        = new Color(0xFFFFFF);
    public static final Color LIGHT_ACCENT      = new Color(0x0284C7);
    public static final Color LIGHT_ACCENT2     = new Color(0x6366F1);
    public static final Color LIGHT_TEXT        = new Color(0x0F172A);
    public static final Color LIGHT_TEXT_MUTED  = new Color(0x64748B);
    public static final Color LIGHT_BORDER      = new Color(0xCBD5E1);
    public static final Color LIGHT_ROW_EVEN    = new Color(0xFFFFFF);
    public static final Color LIGHT_ROW_ODD     = new Color(0xF1F5F9);
    public static final Color LIGHT_HOVER       = new Color(0x0369A1);
    public static final Color LIGHT_SUCCESS     = new Color(0x16A34A);
    public static final Color LIGHT_WARNING     = new Color(0xD97706);
    public static final Color LIGHT_DANGER      = new Color(0xDC2626);
    public static final Color LIGHT_INPUT_BG    = new Color(0xFFFFFF);

    // --- FONTS ---
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_ICON    = new Font("Segoe UI Emoji", Font.PLAIN, 16);

    public static void setTheme(Theme theme) { currentTheme = theme; }
    public static Theme getTheme() { return currentTheme; }
    public static boolean isDark() { return currentTheme == Theme.DARK; }

    // --- DYNAMIC COLOR GETTERS ---
    public static Color bg()         { return isDark() ? DARK_BG : LIGHT_BG; }
    public static Color sidebar()    { return isDark() ? DARK_SIDEBAR : LIGHT_SIDEBAR; }
    public static Color card()       { return isDark() ? DARK_CARD : LIGHT_CARD; }
    public static Color accent()     { return isDark() ? DARK_ACCENT : LIGHT_ACCENT; }
    public static Color accent2()    { return isDark() ? DARK_ACCENT2 : LIGHT_ACCENT2; }
    public static Color text()       { return isDark() ? DARK_TEXT : LIGHT_TEXT; }
    public static Color textMuted()  { return isDark() ? DARK_TEXT_MUTED : LIGHT_TEXT_MUTED; }
    public static Color border()     { return isDark() ? DARK_BORDER : LIGHT_BORDER; }
    public static Color rowEven()    { return isDark() ? DARK_ROW_EVEN : LIGHT_ROW_EVEN; }
    public static Color rowOdd()     { return isDark() ? DARK_ROW_ODD : LIGHT_ROW_ODD; }
    public static Color hover()      { return isDark() ? DARK_HOVER : LIGHT_HOVER; }
    public static Color success()    { return isDark() ? DARK_SUCCESS : LIGHT_SUCCESS; }
    public static Color warning()    { return isDark() ? DARK_WARNING : LIGHT_WARNING; }
    public static Color danger()     { return isDark() ? DARK_DANGER : LIGHT_DANGER; }
    public static Color inputBg()    { return isDark() ? DARK_INPUT_BG : LIGHT_INPUT_BG; }

    // ============================================================
    //  COMPONENT FACTORIES
    // ============================================================

    /** Styled rounded button with hover animation */
    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            private float alpha = 1f;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override
            protected void paintBorder(Graphics g) {
                // no border painting needed
            }
        };
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setOpaque(false);

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
            @Override public void mousePressed(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }
            @Override public void mouseReleased(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }
        });
        return btn;
    }

    public static JButton createAccentButton(String text) {
        return createButton(text, accent());
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, danger());
    }

    public static JButton createSuccessButton(String text) {
        return createButton(text, success());
    }

    public static JButton createWarningButton(String text) {
        return createButton(text, warning());
    }

    /** Styled text field */
    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleTextField(field);
        return field;
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(inputBg());
        field.setForeground(text());
        field.setCaretColor(accent());
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(border(), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    /** Styled password field */
    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(inputBg());
        field.setForeground(text());
        field.setCaretColor(accent());
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(border(), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    /** Styled combo box */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setBackground(inputBg());
        combo.setForeground(text());
        combo.setFont(FONT_BODY);
        combo.setBorder(new LineBorder(border(), 1, true));
        return combo;
    }

    /** Styled label */
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** Styled text area */
    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setBackground(inputBg());
        area.setForeground(text());
        area.setCaretColor(accent());
        area.setFont(FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 10, 6, 10));
        return area;
    }

    /** Styled scrollpane */
    public static JScrollPane createScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(bg());
        sp.getViewport().setBackground(bg());
        sp.setBorder(new LineBorder(border(), 1));
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
        return sp;
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setBackground(sidebar());
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = isDark() ? new Color(0x475569) : new Color(0x94A3B8);
                trackColor = sidebar();
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });
    }

    /** Zebra-striped JTable with no grid lines */
    public static JTable createStyledTable(String[] columns) {
        JTable table = new JTable() {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? rowEven() : rowOdd());
                    c.setForeground(text());
                } else {
                    c.setBackground(accent());
                    c.setForeground(Color.WHITE);
                }
                if (c instanceof JLabel) ((JLabel)c).setBorder(new EmptyBorder(5, 10, 5, 10));
                return c;
            }
        };
        table.setModel(new DefaultTableModel(new Object[][]{}, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        table.setBackground(rowEven());
        table.setForeground(text());
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(accent());
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(sidebar());
        header.setForeground(text());
        header.setFont(FONT_SUBHEAD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, accent()));
        header.setReorderingAllowed(false);

        return table;
    }

    /** Dashboard stat card panel */
    public static JPanel createStatCard(String icon, String title, String value, Color accentColor) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(card());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Left accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(10, 5));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(accentColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(textMuted());

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(text());

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(valueLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    /** Panel with card styling (rounded, shadowed background) */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(card());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        return panel;
    }

    /** Search field with icon look */
    public static JTextField createSearchField() {
        JTextField field = new JTextField("🔍  Search...");
        field.setBackground(sidebar());
        field.setForeground(textMuted());
        field.setCaretColor(accent());
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(border(), 1, true),
            new EmptyBorder(7, 12, 7, 12)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().startsWith("🔍")) {
                    field.setText("");
                    field.setForeground(text());
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText("🔍  Search...");
                    field.setForeground(textMuted());
                }
            }
        });
        return field;
    }

    /** Separator line */
    public static JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(border());
        sep.setBackground(border());
        return sep;
    }

    /** Apply global UI look and feel defaults */
    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", bg());
        UIManager.put("Label.foreground", text());
        UIManager.put("TextField.background", inputBg());
        UIManager.put("TextField.foreground", text());
        UIManager.put("TextField.caretForeground", accent());
        UIManager.put("ComboBox.background", inputBg());
        UIManager.put("ComboBox.foreground", text());
        UIManager.put("Table.background", rowEven());
        UIManager.put("Table.foreground", text());
        UIManager.put("OptionPane.background", card());
        UIManager.put("OptionPane.messageForeground", text());
    }

    /** Status badge (colored label) */
    public static JLabel createStatusBadge(String status) {
        JLabel badge = new JLabel(status) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        Color badgeColor = getStatusColor(status);
        badge.setBackground(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 40));
        badge.setForeground(badgeColor);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));
        badge.setOpaque(false);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        return badge;
    }

    private static Color getStatusColor(String status) {
        if (status == null) return textMuted();
        return switch (status.toUpperCase()) {
            case "ACTIVE", "CONFIRMED", "PAID", "ARRIVED", "SCHEDULED" -> success();
            case "PENDING", "DELAYED", "IN_TRANSIT", "LOADED" -> warning();
            case "CANCELLED", "FAILED", "INACTIVE", "LOST", "DAMAGED" -> danger();
            case "COMPLETED", "CHECKED_IN" -> accent();
            default -> textMuted();
        };
    }
}
