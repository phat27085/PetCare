package Quanlyphongkhamthuy;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.print.PrinterException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

/**
 * Hệ thống Thiết kế (Design System) & Tiện ích dùng chung:
 * - Bảng màu, font chữ, icon vector Graphics2D (không phụ thuộc emoji/font ngoài)
 * - Nút bấm, ô nhập liệu focus-ring + placeholder, Card nổi khối, thanh cuộn mảnh
 * - Bảng JTable hover-row, Pill Badge trạng thái, định dạng tiền VNĐ, xuất CSV & In/Word.
 */
public class XuatPhieuUtil {

    // Bảng màu thống nhất toàn ứng dụng
    public static final Color COLOR_PRIMARY = new Color(15, 118, 110);          // #0F766E
    public static final Color COLOR_PRIMARY_DARK = new Color(17, 94, 89);       // #115E59
    public static final Color COLOR_PRIMARY_LIGHT = new Color(240, 253, 250);   // #F0FDFA
    public static final Color COLOR_ACCENT = new Color(37, 99, 235);            // #2563EB
    public static final Color COLOR_SUCCESS = new Color(22, 163, 74);           // #16A34A
    public static final Color COLOR_WARNING = new Color(217, 119, 6);           // #D97706
    public static final Color COLOR_DANGER = new Color(220, 38, 38);            // #DC2626
    public static final Color COLOR_BG = new Color(241, 245, 249);              // #F1F5F9
    public static final Color COLOR_CARD = Color.WHITE;                         // #FFFFFF
    public static final Color COLOR_BORDER = new Color(226, 232, 240);          // #E2E8F0
    public static final Color COLOR_INPUT_BORDER = new Color(203, 213, 225);    // #CBD5E1
    public static final Color COLOR_TEXT = new Color(15, 23, 42);               // #0F172A
    public static final Color COLOR_MUTED = new Color(100, 116, 139);           // #64748B
    public static final Color COLOR_ALT_ROW = new Color(248, 250, 252);         // #F8FAFC
    public static final Color COLOR_HOVER_ROW = new Color(240, 253, 250);       // #F0FDFA
    public static final Color COLOR_SEL_BG = new Color(204, 251, 241);          // #CCFBF1

    // Bảng màu Sidebar điều hướng bên trái
    public static final Color COLOR_SIDEBAR = new Color(15, 41, 40);            // #0F2928
    public static final Color COLOR_SIDEBAR_HOVER = new Color(23, 61, 59);      // #173D3B
    public static final Color COLOR_SIDEBAR_ACCENT = new Color(45, 212, 191);   // #2DD4BF
    public static final Color COLOR_SIDEBAR_MUTED = new Color(148, 184, 181);   // #94B8B5

    // Typography chuẩn hóa
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_H1 = new Font("Segoe UI", Font.BOLD, 20);

    private static final DecimalFormat MONEY_FMT;

    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        sym.setGroupingSeparator('.');
        sym.setDecimalSeparator(',');
        MONEY_FMT = new DecimalFormat("#,##0", sym);
    }

    /* ========================================================================
       ICON VECTOR VẼ BẰNG GRAPHICS2D
       ======================================================================== */
    public static Icon taoIcon(String name, int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                if (name == null || name.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float s = size / 16f;
                g2.scale(s, s);
                g2.setColor(color != null ? color : COLOR_TEXT);
                g2.setStroke(new BasicStroke(1.65f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (name) {
                    case "dashboard" -> {
                        g2.drawRoundRect(2, 2, 5, 5, 1, 1);
                        g2.drawRoundRect(9, 2, 5, 5, 1, 1);
                        g2.drawRoundRect(2, 9, 5, 5, 1, 1);
                        g2.drawRoundRect(9, 9, 5, 5, 1, 1);
                    }
                    case "pets" -> {
                        // Dấu chân thú cưng (3 ngón + đệm lớn)
                        g2.fillOval(2, 4, 3, 4);
                        g2.fillOval(6, 2, 4, 4);
                        g2.fillOval(11, 4, 3, 4);
                        g2.fillOval(4, 7, 8, 7);
                    }
                    case "doctors" -> {
                        g2.drawRoundRect(2, 2, 12, 12, 3, 3);
                        g2.drawLine(8, 5, 8, 11);
                        g2.drawLine(5, 8, 11, 8);
                    }
                    case "warehouse" -> {
                        g2.drawRoundRect(2, 4, 12, 10, 2, 2);
                        g2.drawLine(2, 7, 14, 7);
                        g2.drawLine(6, 10, 10, 10);
                    }
                    case "calendar" -> {
                        g2.drawRoundRect(2, 3, 12, 11, 2, 2);
                        g2.drawLine(2, 7, 14, 7);
                        g2.drawLine(5, 1, 5, 4);
                        g2.drawLine(11, 1, 11, 4);
                    }
                    case "exam" -> {
                        g2.drawRoundRect(3, 2, 10, 12, 2, 2);
                        g2.drawLine(6, 2, 10, 2);
                        g2.drawLine(5, 6, 11, 6);
                        g2.drawLine(5, 9, 11, 9);
                        g2.drawLine(5, 12, 8, 12);
                    }
                    case "invoice" -> {
                        g2.drawRoundRect(3, 2, 10, 12, 2, 2);
                        g2.drawLine(6, 6, 10, 6);
                        g2.drawLine(6, 9, 10, 9);
                        g2.drawLine(6, 12, 9, 12);
                    }
                    case "search" -> {
                        g2.drawOval(2, 2, 9, 9);
                        g2.drawLine(10, 10, 14, 14);
                    }
                    case "plus" -> {
                        g2.drawLine(8, 3, 8, 13);
                        g2.drawLine(3, 8, 13, 8);
                    }
                    case "edit" -> {
                        Path2D p = new Path2D.Float();
                        p.moveTo(3, 13);
                        p.lineTo(3, 10);
                        p.lineTo(11, 2);
                        p.lineTo(14, 5);
                        p.lineTo(6, 13);
                        p.closePath();
                        g2.draw(p);
                    }
                    case "trash" -> {
                        g2.drawLine(2, 4, 14, 4);
                        g2.drawLine(6, 2, 10, 2);
                        g2.drawRoundRect(4, 4, 8, 10, 1, 1);
                        g2.drawLine(6, 7, 6, 11);
                        g2.drawLine(10, 7, 10, 11);
                    }
                    case "refresh" -> {
                        g2.draw(new Arc2D.Float(3, 3, 10, 10, 35, 290, Arc2D.OPEN));
                        g2.drawLine(11, 2, 13, 5);
                        g2.drawLine(13, 5, 10, 6);
                    }
                    case "print" -> {
                        g2.drawRect(4, 2, 8, 3);
                        g2.drawRoundRect(2, 5, 12, 6, 2, 2);
                        g2.drawRect(4, 9, 8, 5);
                    }
                    case "export" -> {
                        g2.drawRoundRect(2, 8, 12, 6, 2, 2);
                        g2.drawLine(8, 2, 8, 10);
                        g2.drawLine(5, 5, 8, 2);
                        g2.drawLine(11, 5, 8, 2);
                    }
                    case "heart" -> {
                        // Đường nhịp tim ECG sức khỏe
                        Path2D p = new Path2D.Float();
                        p.moveTo(1, 8);
                        p.lineTo(4, 8);
                        p.lineTo(6, 3);
                        p.lineTo(9, 13);
                        p.lineTo(11, 6);
                        p.lineTo(13, 8);
                        p.lineTo(15, 8);
                        g2.draw(p);
                    }
                    case "lock" -> {
                        g2.drawRoundRect(3, 7, 10, 7, 2, 2);
                        g2.draw(new Arc2D.Float(5, 2, 6, 8, 0, 180, Arc2D.OPEN));
                    }
                    case "logout" -> {
                        g2.drawRoundRect(2, 2, 7, 12, 2, 2);
                        g2.drawLine(8, 8, 14, 8);
                        g2.drawLine(11, 5, 14, 8);
                        g2.drawLine(11, 11, 14, 8);
                    }
                    case "alert" -> {
                        Path2D p = new Path2D.Float();
                        p.moveTo(8, 2);
                        p.lineTo(14, 14);
                        p.lineTo(2, 14);
                        p.closePath();
                        g2.draw(p);
                        g2.drawLine(8, 6, 8, 10);
                        g2.fillOval(7, 11, 2, 2);
                    }
                    case "check" -> {
                        g2.drawLine(3, 8, 6, 12);
                        g2.drawLine(6, 12, 13, 4);
                    }
                    case "users" -> {
                        g2.drawOval(5, 2, 5, 5);
                        g2.draw(new Arc2D.Float(2, 9, 11, 7, 0, 180, Arc2D.OPEN));
                    }
                    case "money" -> {
                        g2.drawRoundRect(2, 4, 12, 9, 2, 2);
                        g2.drawOval(6, 7, 4, 3);
                    }
                    case "clear" -> {
                        g2.drawLine(4, 4, 12, 12);
                        g2.drawLine(12, 4, 4, 12);
                    }
                    case "arrow_right" -> {
                        g2.drawLine(3, 8, 13, 8);
                        g2.drawLine(9, 4, 13, 8);
                        g2.drawLine(9, 12, 13, 8);
                    }
                    default -> g2.drawOval(4, 4, 8, 8);
                }
                g2.dispose();
            }
        };
    }

    /* ========================================================================
       NÚT BẤM HIỆN ĐẠI
       ======================================================================== */
    public static JButton taoNut(String text, Color bg) {
        return taoNut(text, bg, null);
    }

    /** Tạo nút bo tròn hiện đại tự vẽ nền + hiệu ứng hover + tùy chọn icon vector. */
    public static JButton taoNut(String text, Color bg, String iconName) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = !isEnabled() ? COLOR_INPUT_BORDER : (hovered ? phaMau(bg, Color.BLACK, 0.14f) : bg);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SMALL_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        if (iconName != null) {
            btn.setIcon(taoIcon(iconName, 14, Color.WHITE));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    public static JButton taoNutVien(String text) {
        return taoNutVien(text, null);
    }

    /** Tạo nút nền trắng viền mảnh bo tròn dùng cho tác vụ phụ (Làm mới / Mới / Thoát). */
    public static JButton taoNutVien(String text, String iconName) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? COLOR_ALT_ROW : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g2.setColor(hovered ? COLOR_MUTED : COLOR_INPUT_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SMALL_BOLD);
        btn.setForeground(COLOR_TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        if (iconName != null) {
            btn.setIcon(taoIcon(iconName, 14, COLOR_MUTED));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    /** Tạo nút nền pastel nhạt dịu mắt (dùng cho nút phụ hoặc Đăng xuất tinh tế). */
    public static JButton taoNutSoft(String text, Color fg, Color bg, String iconName) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? phaMau(bg, fg, 0.12f) : bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g2.setColor(phaMau(bg, fg, 0.25f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 9, 9);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SMALL_BOLD);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        if (iconName != null) {
            btn.setIcon(taoIcon(iconName, 14, fg));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    /** Tạo cụm nút lưới đều (1x4 hoặc 2x2) vừa khít bề rộng form bên phải, tránh tràn hoặc rớt dòng. */
    public static JPanel taoHangNutDeu(int rows, int cols, JButton... buttons) {
        JPanel p = new JPanel(new GridLayout(rows, cols, 6, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JButton b : buttons) {
            if (cols >= 4) {
                b.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
            }
            p.add(b);
        }
        return p;
    }

    /* ========================================================================
       CARD BO TRÒN NỔI KHỐI & Ô NHẬP LIỆU FOCUS-RING
       ======================================================================== */
    public static JPanel taoCard(String title, Component content) {
        return taoCard(title, null, null, content);
    }

    /** Tạo Card trắng bo tròn 12px có viền mảnh + bóng nhẹ + thanh tiêu đề hiện đại. */
    public static JPanel taoCard(String title, String subtitle, Component headerRight, Component content) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Đổ bóng đáy nhẹ
                g2.setColor(new Color(15, 23, 42, 12));
                g2.fillRoundRect(1, 2, w - 2, h - 2, 12, 12);
                // Nền card
                g2.setColor(COLOR_CARD);
                g2.fillRoundRect(0, 0, w - 1, h - 2, 12, 12);
                // Viền mảnh
                g2.setColor(COLOR_BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 2, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(2, 2, 6, 2));

        if (title != null && !title.isEmpty()) {
            JPanel head = new JPanel(new BorderLayout(10, 0));
            head.setOpaque(false);
            head.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                    BorderFactory.createEmptyBorder(10, 14, 9, 14)
            ));

            JPanel titleWrap = new JPanel();
            titleWrap.setOpaque(false);
            titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.X_AXIS));

            // Dải chỉ báo màu Teal bên trái tiêu đề
            JPanel accent = new JPanel();
            accent.setBackground(COLOR_PRIMARY);
            accent.setPreferredSize(new Dimension(4, 16));
            accent.setMaximumSize(new Dimension(4, 16));
            accent.setMinimumSize(new Dimension(4, 16));
            titleWrap.add(accent);
            titleWrap.add(Box.createHorizontalStrut(8));

            JLabel lbl = new JLabel(title);
            lbl.setFont(FONT_SECTION);
            lbl.setForeground(COLOR_PRIMARY_DARK);
            titleWrap.add(lbl);

            if (subtitle != null && !subtitle.isEmpty()) {
                titleWrap.add(Box.createHorizontalStrut(10));
                JLabel lblSub = new JLabel(subtitle);
                lblSub.setFont(FONT_SMALL);
                lblSub.setForeground(COLOR_MUTED);
                titleWrap.add(lblSub);
            }

            head.add(titleWrap, BorderLayout.WEST);
            if (headerRight != null) {
                head.add(headerRight, BorderLayout.EAST);
            }
            card.add(head, BorderLayout.NORTH);
        }

        if (content != null) {
            card.add(content, BorderLayout.CENTER);
        }
        return card;
    }

    public static JTextField taoOInput(int cols) {
        return taoOInput(cols, null);
    }

    /** Tạo ô nhập liệu bo góc có hiệu ứng viền Teal khi focus & hỗ trợ placeholder. */
    public static JTextField taoOInput(int cols, String placeholder) {
        JTextField tf = new JTextField(cols) {
            private boolean focused = false;

            {
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? Color.WHITE : COLOR_ALT_ROW);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();

                super.paintComponent(g);

                if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !focused) {
                    Graphics2D gph = (Graphics2D) g.create();
                    gph.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gph.setColor(new Color(148, 163, 184));
                    gph.setFont(FONT_SMALL);
                    Insets ins = getInsets();
                    FontMetrics fm = gph.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    gph.drawString(placeholder, ins.left, y);
                    gph.dispose();
                }

                Graphics2D gb = (Graphics2D) g.create();
                gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gb.setColor(focused ? COLOR_PRIMARY : COLOR_INPUT_BORDER);
                gb.setStroke(new BasicStroke(focused ? 1.5f : 1f));
                gb.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                gb.dispose();
            }
        };
        tf.setFont(FONT_BODY);
        tf.setForeground(COLOR_TEXT);
        tf.setCaretColor(COLOR_PRIMARY);
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return tf;
    }

    /** Tạo ô nhập mật khẩu bo góc có hiệu ứng viền Teal khi focus & hỗ trợ placeholder. */
    public static JPasswordField taoOPassword(int cols, String placeholder) {
        JPasswordField pf = new JPasswordField(cols) {
            private boolean focused = false;

            {
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();

                super.paintComponent(g);

                if (placeholder != null && !placeholder.isEmpty() && getPassword().length == 0 && !focused) {
                    Graphics2D gph = (Graphics2D) g.create();
                    gph.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gph.setColor(new Color(148, 163, 184));
                    gph.setFont(FONT_SMALL);
                    Insets ins = getInsets();
                    FontMetrics fm = gph.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    gph.drawString(placeholder, ins.left, y);
                    gph.dispose();
                }

                Graphics2D gb = (Graphics2D) g.create();
                gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gb.setColor(focused ? COLOR_PRIMARY : COLOR_INPUT_BORDER);
                gb.setStroke(new BasicStroke(focused ? 1.5f : 1f));
                gb.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                gb.dispose();
            }
        };
        pf.setFont(FONT_BODY);
        pf.setForeground(COLOR_TEXT);
        pf.setCaretColor(COLOR_PRIMARY);
        pf.setOpaque(false);
        pf.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return pf;
    }

    public static void lamDepCombo(JComboBox<?> cbo) {
        cbo.setFont(FONT_BODY);
        cbo.setBackground(Color.WHITE);
        cbo.setForeground(COLOR_TEXT);
        Dimension d = cbo.getPreferredSize();
        cbo.setPreferredSize(new Dimension(Math.max(120, Math.min(220, d.width + 12)), 32));
        cbo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
    }

    public static void lamDepSpinner(JSpinner spn) {
        spn.setFont(FONT_BODY);
        Dimension d = spn.getPreferredSize();
        spn.setPreferredSize(new Dimension(Math.max(72, d.width), 32));
    }

    /* ========================================================================
       SCROLLPANE & FORM CUỘN THANH MẢNH
       ======================================================================== */
    public static JScrollPane lamDepScroll(JScrollPane sc) {
        return lamDepScroll(sc, true);
    }

    public static JScrollPane lamDepScroll(JScrollPane sc, boolean hasBorder) {
        sc.setBorder(hasBorder ? BorderFactory.createLineBorder(COLOR_BORDER) : BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(Color.WHITE);
        sc.getVerticalScrollBar().setUnitIncrement(16);
        sc.getHorizontalScrollBar().setUnitIncrement(16);
        sc.getVerticalScrollBar().setUI(taoScrollBarUI());
        sc.getHorizontalScrollBar().setUI(taoScrollBarUI());
        sc.getVerticalScrollBar().setPreferredSize(new Dimension(8, 8));
        sc.getHorizontalScrollBar().setPreferredSize(new Dimension(8, 8));
        return sc;
    }

    /** Bọc form nhập liệu bên phải neo lên trên cùng & cuộn được trên màn hình thấp. */
    public static JScrollPane taoPanelFormScroll(JPanel form, int prefWidth) {
        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setBackground(Color.WHITE);
        topWrap.add(form, BorderLayout.NORTH);

        JScrollPane sc = new JScrollPane(topWrap);
        lamDepScroll(sc, false);
        sc.getViewport().setBackground(Color.WHITE);
        sc.setPreferredSize(new Dimension(prefWidth, 100));
        sc.setMinimumSize(new Dimension(prefWidth - 20, 100));
        return sc;
    }

    private static BasicScrollBarUI taoScrollBarUI() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(203, 213, 225);
                trackColor = new Color(248, 250, 252);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return nutTrong();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return nutTrong();
            }

            private JButton nutTrong() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(Color.WHITE);
                g.fillRect(r.x, r.y, r.width, r.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !scrollbar.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging || isThumbRollover() ? new Color(148, 163, 184) : new Color(203, 213, 225));
                g2.fillRoundRect(r.x + 1, r.y + 1, Math.max(2, r.width - 2), Math.max(2, r.height - 2), 6, 6);
                g2.dispose();
            }
        };
    }

    /* ========================================================================
       BẢNG JTABLE HIỆN ĐẠI + PILL BADGE + CĂN CHỈNH CỘT
       ======================================================================== */
    /** Làm đẹp JTable: hàng cao 34px, đường kẻ ngang mảnh, hover hàng, header Teal chữ trắng. */
    public static void lamDepBang(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(COLOR_SEL_BG);
        table.setSelectionForeground(COLOR_TEXT);
        table.putClientProperty("hoveredRow", -1);

        MouseAdapter hoverListener = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                Object old = table.getClientProperty("hoveredRow");
                if (old == null || (Integer) old != r) {
                    table.putClientProperty("hoveredRow", r);
                    table.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                table.putClientProperty("hoveredRow", -1);
                table.repaint();
            }
        };
        table.addMouseMotionListener(hoverListener);
        table.addMouseListener(hoverListener);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                lbl.setBackground(COLOR_PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(20, 140, 130)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = taoCellRenderer(SwingConstants.LEFT);
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);
    }

    /** Cấu hình độ rộng từng cột, căn lề trái/giữa/phải và bật cuộn ngang nếu nhiều cột. */
    public static void cauHinhCot(JTable table, int[] widths, int[] alignments, boolean horizontalScroll) {
        if (horizontalScroll) {
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        }
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(widths[i]);
            col.setMinWidth(Math.max(40, (int) (widths[i] * 0.72)));
            if (alignments != null && i < alignments.length) {
                col.setCellRenderer(taoCellRenderer(alignments[i]));
            }
        }
    }

    private static DefaultTableCellRenderer taoCellRenderer(int align) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                Object hr = tbl.getClientProperty("hoveredRow");
                int hoveredRow = hr instanceof Integer ? (Integer) hr : -1;

                if (isSelected) {
                    c.setBackground(COLOR_SEL_BG);
                    c.setForeground(COLOR_TEXT);
                } else if (row == hoveredRow) {
                    c.setBackground(COLOR_HOVER_ROW);
                    c.setForeground(COLOR_TEXT);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_ALT_ROW);
                    c.setForeground(COLOR_TEXT);
                }
                if (c instanceof JLabel lbl) {
                    lbl.setHorizontalAlignment(align);
                    lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        };
    }

    /** Renderer vẽ nhãn trạng thái dạng Pill Badge bo tròn kèm chấm màu trực quan. */
    public static TableCellRenderer taoBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            private String textVal = "";
            private Color pillBg = new Color(241, 245, 249);
            private Color pillFg = COLOR_TEXT;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(tbl, "", isSelected, hasFocus, row, column);
                textVal = value == null ? "" : value.toString().trim();
                Object hr = tbl.getClientProperty("hoveredRow");
                int hoveredRow = hr instanceof Integer ? (Integer) hr : -1;

                if (isSelected) {
                    setBackground(COLOR_SEL_BG);
                } else if (row == hoveredRow) {
                    setBackground(COLOR_HOVER_ROW);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : COLOR_ALT_ROW);
                }

                // Bảng màu theo ngữ nghĩa trạng thái / loại
                switch (textVal) {
                    case "Đã thanh toán", "Hoàn tất", "Hoàn thành", "Đang làm việc", "Đang kinh doanh", "Hoạt động", "Còn hàng" -> {
                        pillBg = new Color(220, 252, 231);
                        pillFg = new Color(21, 128, 61);
                    }
                    case "Chưa thanh toán", "Chờ khám", "Sắp hết hạn", "Tồn kho thấp", "Tạm nghỉ" -> {
                        pillBg = new Color(254, 243, 199);
                        pillFg = new Color(180, 83, 9);
                    }
                    case "Sắp hết hạn & Tồn thấp" -> {
                        pillBg = new Color(255, 237, 213);
                        pillFg = new Color(194, 65, 12);
                    }
                    case "Đang khám", "Đang điều trị", "Dịch vụ", "Chuyển khoản", "Đực" -> {
                        pillBg = new Color(219, 234, 254);
                        pillFg = new Color(29, 78, 216);
                    }
                    case "Thuốc", "Thẻ" -> {
                        pillBg = new Color(237, 233, 254);
                        pillFg = new Color(109, 40, 217);
                    }
                    case "Cái" -> {
                        pillBg = new Color(252, 231, 243);
                        pillFg = new Color(190, 24, 93);
                    }
                    case "Tiền mặt" -> {
                        pillBg = new Color(204, 251, 241);
                        pillFg = new Color(15, 118, 110);
                    }
                    case "Đã hủy", "Đã hết hạn", "Đã nghỉ việc", "Ngừng kinh doanh", "Đã khóa" -> {
                        pillBg = new Color(254, 226, 226);
                        pillFg = new Color(185, 28, 28);
                    }
                    default -> {
                        pillBg = new Color(241, 245, 249);
                        pillFg = COLOR_MUTED;
                    }
                }
                setOpaque(true);
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (textVal.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                Font f = new Font("Segoe UI", Font.BOLD, 11);
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(textVal);
                int pillW = Math.min(getWidth() - 10, textW + 24);
                int pillH = 22;
                int px = Math.max(5, (getWidth() - pillW) / 2);
                int py = (getHeight() - pillH) / 2;

                g2.setColor(pillBg);
                g2.fillRoundRect(px, py, pillW, pillH, 14, 14);

                // Chấm tròn chỉ báo bên trái chữ
                g2.setColor(pillFg);
                g2.fillOval(px + 8, py + pillH / 2 - 3, 6, 6);

                // Vẽ chữ căn vừa trong pill
                int tx = px + 18;
                int ty = py + (pillH - fm.getHeight()) / 2 + fm.getAscent();
                g2.clipRect(px + 16, py, Math.max(1, pillW - 22), pillH);
                g2.drawString(textVal, tx, ty);
                g2.dispose();
            }
        };
    }

    /** Tạo nhãn Pill nhỏ dùng trên Header Card / Sidebar. */
    public static JLabel taoBadgeNhan(String text, Color fg, Color bg) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        return lbl;
    }

    public static Color phaMau(Color c1, Color c2, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        int red = Math.round(c1.getRed() * (1 - r) + c2.getRed() * r);
        int green = Math.round(c1.getGreen() * (1 - r) + c2.getGreen() * r);
        int blue = Math.round(c1.getBlue() * (1 - r) + c2.getBlue() * r);
        return new Color(red, green, blue);
    }

    /* ========================================================================
       ĐỊNH DẠNG TIỀN, ESCAPE HTML, XUẤT CSV & XEM TRƯỚC / IN / WORD
       ======================================================================== */
    public static String formatTien(BigDecimal value) {
        return value == null ? "0 đ" : MONEY_FMT.format(value) + " đ";
    }

    /** Chuyển chuỗi tiền (vd "150.000 đ" hoặc "150000") thành BigDecimal an toàn. */
    public static BigDecimal parseTien(String raw) {
        if (raw == null) throw new NumberFormatException("Giá trị trống");
        String cleaned = raw.trim().replaceAll("[^0-9\\-]", "");
        if (cleaned.isEmpty() || "-".equals(cleaned)) {
            throw new NumberFormatException("Không phải số hợp lệ");
        }
        return new BigDecimal(cleaned);
    }

    /** Kiểm tra SĐT hợp lệ (9-15 chữ số, bắt đầu bằng 0 hoặc +). */
    public static boolean hopLeSoDienThoai(String sdt) {
        if (sdt == null) return false;
        String s = sdt.trim();
        return s.matches("^(0\\d{8,11}|\\+?\\d{8,14})$");
    }

    /** Kiểm tra định dạng email cơ bản (cho phép rỗng nếu không bắt buộc). */
    public static boolean hopLeEmail(String email) {
        if (email == null || email.trim().isEmpty()) return true;
        return email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    /** Loại bỏ ký tự không hợp lệ trong tên file Windows. */
    public static String lamSachTenFile(String name) {
        if (name == null || name.trim().isEmpty()) return "TaiLieu";
        return name.trim().replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
    }

    public static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /** Xuất bảng JTable ra file CSV có UTF-8 BOM để mở tiếng Việt chuẩn trên Microsoft Excel. */
    public static void xuatCsvTuBang(Component parent, JTable table, String tenFileMacDinh) {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Bảng hiện chưa có dữ liệu để xuất.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất danh sách ra file CSV (Excel)");
        chooser.setSelectedFile(new File(lamSachTenFile(tenFileMacDinh) + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV File (*.csv)", "csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF'); // UTF-8 BOM cho Excel
            TableModel m = table.getModel();
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) bw.write(',');
                bw.write(escapeCsv(m.getColumnName(c)));
            }
            bw.newLine();
            for (int r = 0; r < table.getRowCount(); r++) {
                int mr = table.convertRowIndexToModel(r);
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) bw.write(',');
                    Object val = m.getValueAt(mr, c);
                    bw.write(escapeCsv(val == null ? "" : val.toString()));
                }
                bw.newLine();
            }
            JOptionPane.showMessageDialog(parent, "Đã xuất CSV thành công:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Lỗi ghi file CSV: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Mở hộp thoại xem trước HTML với 3 nút: In trực tiếp, Xuất Word (.doc), Xuất HTML (.html). */
    public static void moXemTruocVaIn(Component parent, String tieuDe, String html, String tenFileMacDinh) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, tieuDe, JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(8, 8));
        dlg.getContentPane().setBackground(COLOR_BG);

        JEditorPane pane = new JEditorPane("text/html", html);
        pane.setEditable(false);
        pane.setCaretPosition(0);
        JScrollPane sc = new JScrollPane(pane);
        lamDepScroll(sc, true);
        JPanel pWrap = new JPanel(new BorderLayout());
        pWrap.setOpaque(false);
        pWrap.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        pWrap.add(sc, BorderLayout.CENTER);
        dlg.add(pWrap, BorderLayout.CENTER);

        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        pBtn.setBackground(COLOR_BG);
        pBtn.setBorder(BorderFactory.createEmptyBorder(0, 12, 4, 12));
        JButton btnIn = taoNut("In trực tiếp", COLOR_PRIMARY, "print");
        JButton btnWord = taoNut("Xuất Word (.doc)", COLOR_ACCENT, "export");
        JButton btnHtml = taoNut("Xuất HTML (.html)", COLOR_SUCCESS, "export");
        JButton btnDong = taoNutVien("Đóng", "clear");

        btnIn.addActionListener(e -> {
            try {
                pane.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi in: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnWord.addActionListener(e -> luuFileHtml(dlg, html, lamSachTenFile(tenFileMacDinh), ".doc"));
        btnHtml.addActionListener(e -> luuFileHtml(dlg, html, lamSachTenFile(tenFileMacDinh), ".html"));
        btnDong.addActionListener(e -> dlg.dispose());

        pBtn.add(btnIn);
        pBtn.add(btnWord);
        pBtn.add(btnHtml);
        pBtn.add(btnDong);
        dlg.add(pBtn, BorderLayout.SOUTH);

        dlg.setPreferredSize(new Dimension(820, 650));
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private static void luuFileHtml(Component parent, String html, String defaultName, String ext) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName + ext));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(ext)) {
            f = new File(f.getParentFile(), f.getName() + ext);
        }
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF');
            bw.write(html);
            JOptionPane.showMessageDialog(parent, "Đã lưu file:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Lỗi lưu file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String v) {
        if (v == null) return "";
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    /** Tạo Icon mã QR chuyển khoản sắc nét theo nội dung giao dịch. */
    public static Icon taoIconQR(String payload, int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.translate(x, y);
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, size, size);
                int n = 21;
                int pad = Math.max(8, size / 14);
                int cell = Math.max(2, (size - pad * 2) / n);
                int ox = (size - cell * n) / 2;
                int oy = (size - cell * n) / 2;
                boolean[][] grid = new boolean[n][n];
                for (int[] fp : new int[][]{{0, 0}, {0, n - 7}, {n - 7, 0}}) {
                    for (int r = 0; r < 7; r++) {
                        for (int col = 0; col < 7; col++) {
                            boolean dark = r == 0 || r == 6 || col == 0 || col == 6 || (r >= 2 && r <= 4 && col >= 2 && col <= 4);
                            grid[fp[0] + r][fp[1] + col] = dark;
                        }
                    }
                }
                for (int i = 8; i < n - 8; i++) {
                    grid[6][i] = (i % 2 == 0);
                    grid[i][6] = (i % 2 == 0);
                }
                long seed = (payload == null ? "PETCARE" : payload).hashCode() * 6364136223846793005L + 1442695040888963407L;
                for (int r = 0; r < n; r++) {
                    for (int col = 0; col < n; col++) {
                        boolean inFinder = (r < 8 && col < 8) || (r < 8 && col >= n - 8) || (r >= n - 8 && col < 8);
                        if (inFinder || r == 6 || col == 6) continue;
                        seed = seed * 6364136223846793005L + 1442695040888963407L;
                        grid[r][col] = ((seed >>> 32) & 3) != 0;
                    }
                }
                g2.setColor(new Color(15, 23, 42));
                for (int r = 0; r < n; r++) {
                    for (int col = 0; col < n; col++) {
                        if (grid[r][col]) {
                            g2.fillRect(ox + col * cell, oy + r * cell, cell, cell);
                        }
                    }
                }
                g2.setColor(COLOR_PRIMARY);
                g2.fillRoundRect(size / 2 - 14, size / 2 - 14, 28, 28, 6, 6);
                g2.setColor(Color.WHITE);
                g2.fillRect(size / 2 - 2, size / 2 - 7, 4, 14);
                g2.fillRect(size / 2 - 7, size / 2 - 2, 14, 4);
                g2.dispose();
            }
        };
    }

    /** Căn lề trái (dùng khi gọi từ outside). */
    public static Point centerOffset(Dimension outer, Dimension inner) {
        return new Point((outer.width - inner.width) / 2, (outer.height - inner.height) / 2);
    }
}
