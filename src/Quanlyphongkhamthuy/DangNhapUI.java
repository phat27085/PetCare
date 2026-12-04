package Quanlyphongkhamthuy;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Màn hình Đăng nhập hiện đại cho Hệ thống Quản lý Phòng khám Thú y PetCare.
 */
public class DangNhapUI extends JFrame {

    private JTextField txtTenDangNhap;
    private JPasswordField txtMatKhau;
    private JCheckBox chkHienMatKhau;
    private JLabel lblLoi;
    private JButton btnDangNhap, btnThoat;

    public DangNhapUI(String title) {
        super(title);
        addControls();
        addEvents();
    }

    public void addControls() {
        Container con = getContentPane();
        con.setLayout(new BorderLayout());
        con.setBackground(Color.WHITE);

        // Panel thương hiệu bên trái với nền gradient Teal sâu + họa tiết trang trí
        JPanel pnLeft = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, XuatPhieuUtil.COLOR_PRIMARY,
                        getWidth(), getHeight(), new Color(13, 59, 56));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Vòng tròn trang trí mờ tạo chiều sâu
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-55, -45, 190, 190);
                g2.fillOval(getWidth() - 120, getHeight() - 130, 210, 210);
                g2.setColor(new Color(45, 212, 191, 22));
                g2.fillOval(getWidth() - 70, 45, 100, 100);

                // Huy hiệu chữ thập thú y trung tâm
                int cx = getWidth() / 2;
                int cy = 104;
                g2.setColor(new Color(255, 255, 255, 32));
                g2.fillOval(cx - 42, cy - 42, 84, 84);
                g2.setColor(new Color(255, 255, 255, 55));
                g2.drawOval(cx - 42, cy - 42, 84, 84);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(cx - 8, cy - 22, 16, 44, 7, 7);
                g2.fillRoundRect(cx - 22, cy - 8, 44, 16, 7, 7);
                g2.dispose();
            }
        };
        pnLeft.setPreferredSize(new Dimension(300, 440));
        pnLeft.setLayout(new BoxLayout(pnLeft, BoxLayout.Y_AXIS));
        pnLeft.setBorder(BorderFactory.createEmptyBorder(162, 22, 26, 22));

        JLabel lblBrand = new JLabel("PETCARE", SwingConstants.CENTER);
        lblBrand.setAlignmentX(CENTER_ALIGNMENT);
        lblBrand.setMaximumSize(new Dimension(256, 36));
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("<html><div style='text-align:center'>Hệ thống Quản lý<br>Phòng Khám Thú Y</div></html>", SwingConstants.CENTER);
        lblSub.setAlignmentX(CENTER_ALIGNMENT);
        lblSub.setMaximumSize(new Dimension(256, 44));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(204, 251, 241));

        JPanel pnHighlights = new JPanel();
        pnHighlights.setOpaque(false);
        pnHighlights.setAlignmentX(CENTER_ALIGNMENT);
        pnHighlights.setMaximumSize(new Dimension(256, 130));
        pnHighlights.setLayout(new BoxLayout(pnHighlights, BoxLayout.Y_AXIS));
        pnHighlights.setBorder(BorderFactory.createEmptyBorder(24, 12, 0, 4));
        pnHighlights.add(taoDongMoTa("Hồ sơ sức khỏe & cân nặng"));
        pnHighlights.add(Box.createVerticalStrut(10));
        pnHighlights.add(taoDongMoTa("Lịch hẹn, kê đơn & kho thuốc"));
        pnHighlights.add(Box.createVerticalStrut(10));
        pnHighlights.add(taoDongMoTa("Hóa đơn & báo cáo doanh thu"));

        pnLeft.add(lblBrand);
        pnLeft.add(Box.createVerticalStrut(6));
        pnLeft.add(lblSub);
        pnLeft.add(pnHighlights);
        pnLeft.add(Box.createVerticalGlue());
        con.add(pnLeft, BorderLayout.WEST);

        // Panel form đăng nhập bên phải
        JPanel pnRight = new JPanel(new GridBagLayout());
        pnRight.setBackground(Color.WHITE);
        pnRight.setBorder(BorderFactory.createEmptyBorder(28, 38, 28, 38));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JLabel lblTitle = new JLabel("Đăng nhập");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(XuatPhieuUtil.COLOR_TEXT);

        JLabel lblDesc = new JLabel("Nhập tài khoản nhân sự để truy cập hệ thống");
        lblDesc.setFont(XuatPhieuUtil.FONT_SMALL);
        lblDesc.setForeground(XuatPhieuUtil.COLOR_MUTED);

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(XuatPhieuUtil.FONT_BOLD);
        lblUser.setForeground(XuatPhieuUtil.COLOR_TEXT);
        txtTenDangNhap = XuatPhieuUtil.taoOInput(22, "Nhập tên đăng nhập...");
        txtTenDangNhap.setPreferredSize(new Dimension(260, 38));

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(XuatPhieuUtil.FONT_BOLD);
        lblPass.setForeground(XuatPhieuUtil.COLOR_TEXT);
        txtMatKhau = XuatPhieuUtil.taoOPassword(22, "Nhập mật khẩu...");
        txtMatKhau.setPreferredSize(new Dimension(260, 38));

        chkHienMatKhau = new JCheckBox("Hiển thị mật khẩu");
        chkHienMatKhau.setBackground(Color.WHITE);
        chkHienMatKhau.setForeground(XuatPhieuUtil.COLOR_MUTED);
        chkHienMatKhau.setFont(XuatPhieuUtil.FONT_SMALL);
        chkHienMatKhau.setFocusPainted(false);
        chkHienMatKhau.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lblLoi = new JLabel(" ");
        lblLoi.setFont(XuatPhieuUtil.FONT_SMALL);
        lblLoi.setForeground(XuatPhieuUtil.COLOR_DANGER);
        lblLoi.setPreferredSize(new Dimension(260, 20));

        JPanel pnBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnBtn.setBackground(Color.WHITE);
        btnDangNhap = XuatPhieuUtil.taoNut("Đăng nhập", XuatPhieuUtil.COLOR_PRIMARY, "arrow_right");
        btnDangNhap.setPreferredSize(new Dimension(142, 40));
        btnThoat = XuatPhieuUtil.taoNutVien("Thoát", "clear");
        btnThoat.setPreferredSize(new Dimension(96, 40));
        pnBtn.add(btnDangNhap);
        pnBtn.add(btnThoat);

        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0, 0, 4, 0); pnRight.add(lblTitle, g);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); pnRight.add(lblDesc, g);
        g.gridy = 2; g.insets = new Insets(2, 0, 5, 0); pnRight.add(lblUser, g);
        g.gridy = 3; g.insets = new Insets(0, 0, 12, 0); pnRight.add(txtTenDangNhap, g);
        g.gridy = 4; g.insets = new Insets(2, 0, 5, 0); pnRight.add(lblPass, g);
        g.gridy = 5; g.insets = new Insets(0, 0, 6, 0); pnRight.add(txtMatKhau, g);
        g.gridy = 6; g.insets = new Insets(0, 0, 6, 0); pnRight.add(chkHienMatKhau, g);
        g.gridy = 7; g.insets = new Insets(0, 0, 8, 0); pnRight.add(lblLoi, g);
        g.gridy = 8; g.insets = new Insets(2, 0, 0, 0); pnRight.add(pnBtn, g);

        con.add(pnRight, BorderLayout.CENTER);
    }

    private JLabel taoDongMoTa(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setIcon(XuatPhieuUtil.taoIcon("check", 13, XuatPhieuUtil.COLOR_SIDEBAR_ACCENT));
        lbl.setIconTextGap(8);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(226, 252, 248));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    public void addEvents() {
        btnDangNhap.addActionListener(e -> xuLyDangNhap());
        txtTenDangNhap.addActionListener(e -> txtMatKhau.requestFocus());
        txtMatKhau.addActionListener(e -> xuLyDangNhap());
        btnThoat.addActionListener(e -> System.exit(0));
        char defaultEcho = txtMatKhau.getEchoChar();
        chkHienMatKhau.addActionListener(e ->
                txtMatKhau.setEchoChar(chkHienMatKhau.isSelected() ? (char) 0 : defaultEcho));
    }

    private void xuLyDangNhap() {
        lblLoi.setText(" ");
        String user = txtTenDangNhap.getText().trim();
        String pass = new String(txtMatKhau.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            lblLoi.setText("Vui lòng nhập đầy đủ Tên đăng nhập và Mật khẩu.");
            return;
        }
        String sql = "SELECT MaTK, HoTenHienThi, VaiTro, MaBS, MatKhauHash FROM dbo.TaiKhoan WHERE TenDangNhap = ? AND TrangThai = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && DBConnection.checkPassword(pass, rs.getString("MatKhauHash"))) {
                    int maTK = rs.getInt("MaTK");
                    String hoTen = rs.getNString("HoTenHienThi");
                    String vaiTro = rs.getNString("VaiTro");
                    int bsVal = rs.getInt("MaBS");
                    Integer maBS = rs.wasNull() ? null : bsVal;

                    QuanLyPhongKhamUI main = new QuanLyPhongKhamUI(maTK, hoTen, vaiTro, maBS);
                    main.showWindow();
                    dispose();
                } else {
                    lblLoi.setText("Sai tài khoản hoặc mật khẩu, vui lòng thử lại.");
                    txtMatKhau.selectAll();
                    txtMatKhau.requestFocus();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được cơ sở dữ liệu SQL Server:\n" + ex.getMessage(),
                    "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showWindow() {
        setSize(740, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }
}
