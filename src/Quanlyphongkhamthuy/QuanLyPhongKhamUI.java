package Quanlyphongkhamthuy;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Cửa sổ chính Quản lý Phòng khám Thú y PetCare:
 * - Điều hướng Left Sidebar hiện đại với nhóm chức năng, biểu tượng vector, badge đếm trực tiếp & phân quyền RBAC
 * - Top Header Bar hiển thị tiêu đề trang, đồng hồ thời gian thực, Đổi mật khẩu & Đăng xuất
 * - CardLayout cho 7 phân hệ nghiệp vụ + Tìm kiếm/Lọc tức thì + Pill Badge trạng thái + Luồng thao tác liền mạch.
 */
public class QuanLyPhongKhamUI extends JFrame {

    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_CLOCK = DateTimeFormatter.ofPattern("dd/MM/yyyy  •  HH:mm:ss");

    /** Phần tử gọn nhẹ hiển thị trong JComboBox (lưu cả Mã ID lẫn tên hiển thị). */
    private record ComboItem(int id, String label) {
        @Override public String toString() { return label; }
    }

    private final int currentMaTK;
    private final String currentHoTen;
    private final String currentVaiTro;
    private final Integer currentMaBS;

    // Shell điều hướng Sidebar + CardLayout
    private CardLayout cardLayout;
    private JPanel pCards;
    private JLabel lblPageTitle, lblPageSub, lblClock;
    private Timer clockTimer;
    private String currentCardKey = "dashboard";
    private final Map<String, SidebarItemButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String[]> pageMeta = new HashMap<>();

    private BieuDoPanel bieuDoPanel;
    private KhoThuocPanel khoThuocPanel;

    // 2. Khách hàng & Thú cưng
    private DefaultTableModel modelKH, modelTC;
    private JTable tblKH, tblTC;
    private JTextField txtTimKH, txtTenKH, txtSdtKH, txtEmailKH, txtDiaChiKH;
    private JTextField txtTimTC, txtTenTC, txtGiong, txtNgaySinh, txtCanNang, txtMauLong, txtGhiChuTC;
    private JComboBox<ComboItem> cboChuNuoi;
    private JComboBox<String> cboLoaiTC, cboGioiTinhTC;
    private Integer selMaKH = null, selMaTC = null;

    // 3. Bác sĩ & Dịch vụ/Thuốc
    private DefaultTableModel modelBS, modelDV;
    private JTable tblBS, tblDV;
    private TableRowSorter<DefaultTableModel> sorterBS, sorterDV;
    private JTextField txtTimBS, txtTenBS, txtChuyenKhoa, txtSdtBS, txtEmailBS;
    private JComboBox<String> cboTrangThaiBS;
    private JTextField txtTimDV, txtTenDV, txtDvtDV, txtDonGiaDV, txtTonKhoDV, txtHsdDV, txtMoTaDV;
    private JComboBox<String> cboLoaiDV, cboTrangThaiDV, cboLocLoaiDV, cboLocTrangThaiDV;
    private Integer selMaBS = null, selMaDV = null;

    // 4. Lịch hẹn
    private DefaultTableModel modelLH;
    private JTable tblLH;
    private TableRowSorter<DefaultTableModel> sorterLH;
    private JTextField txtTimLH, txtThoiGianLH, txtLyDoLH, txtGhiChuLH;
    private JComboBox<ComboItem> cboThuCungLH, cboBacSiLH;
    private JComboBox<String> cboTrangThaiLH, cboLocTrangThaiLH, cboLocNgayLH;
    private Integer selMaLH = null;
    private final Map<Integer, Integer> lhMaBSMap = new HashMap<>();

    // 5. Phiếu khám & Kê đơn
    private DefaultTableModel modelPK, modelCT;
    private JTable tblPK, tblCT;
    private TableRowSorter<DefaultTableModel> sorterPK;
    private JTextField txtTimPK, txtCanNangPK, txtNhietDoPK, txtTrieuChung, txtChanDoan, txtPhacDo, txtTaiKham, txtLieuDung;
    private JComboBox<ComboItem> cboThuCungPK, cboBacSiPK, cboDichVuPK;
    private JComboBox<String> cboTrangThaiPK, cboLocTrangThaiPK;
    private JCheckBox chkTuTaoTaiKham;
    private JSpinner spnSoLuong;
    private JLabel lblTongChiPhiPK, lblLienKetLH;
    private Integer selMaPK = null, selMaCT = null, pendingMaLH = null;
    private final Map<Integer, int[]> pkRefs = new HashMap<>(); // MaPK -> {MaTC, MaBS}
    private final Map<Integer, Integer> ctMaDVMap = new HashMap<>(); // MaCT -> MaDV

    // 6. Hóa đơn & Thanh toán
    private DefaultTableModel modelHD;
    private JTable tblHD;
    private TableRowSorter<DefaultTableModel> sorterHD;
    private JTextField txtTimHD, txtGiamGiaHD, txtGhiChuHD, txtKhachDuaHD;
    private JComboBox<ComboItem> cboPhieuKhamHD;
    private JComboBox<String> cboPtttHD, cboTrangThaiHD, cboLocTrangThaiHD;
    private JLabel lblHdInfo, lblHdTong, lblHdGiam, lblHdCanThu, lblHdTienThoi;
    private JButton btnQrHD;
    private BigDecimal selHdTongTien = BigDecimal.ZERO;
    private Integer selMaHD = null;

    public QuanLyPhongKhamUI(int maTK, String hoTen, String vaiTro) {
        this(maTK, hoTen, vaiTro, null);
    }

    public QuanLyPhongKhamUI(int maTK, String hoTen, String vaiTro, Integer maBS) {
        super("Quản Lý Phòng Khám Thú Y PetCare - " + hoTen + " (" + vaiTro + ")");
        this.currentMaTK = maTK;
        this.currentHoTen = hoTen;
        this.currentVaiTro = vaiTro;
        this.currentMaBS = maBS;
        addControls();
        taiDuLieuNen();
        chonTrang("dashboard");
        khoiDongDongHo();
    }

    public void addControls() {
        Container con = getContentPane();
        con.setLayout(new BorderLayout());
        con.setBackground(XuatPhieuUtil.COLOR_BG);

        // 1. SIDEBAR TRÁI
        JPanel pSidebar = taoSidebar();
        con.add(pSidebar, BorderLayout.WEST);

        // 2. KHU VỰC NỘI DUNG BÊN PHẢI (Top Bar + CardLayout)
        JPanel pRightMain = new JPanel(new BorderLayout());
        pRightMain.setBackground(XuatPhieuUtil.COLOR_BG);
        pRightMain.add(taoTopBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        pCards = new JPanel(cardLayout);
        pCards.setBackground(XuatPhieuUtil.COLOR_BG);

        bieuDoPanel = new BieuDoPanel();
        bieuDoPanel.setOnNavigate(key -> {
            if (navButtons.containsKey(key)) chonTrang(key);
        });
        themTrang("dashboard", "Dashboard & Thống kê",
                "Theo dõi hiệu suất khám chữa bệnh, doanh thu và cảnh báo kho thuốc", bieuDoPanel);

        themTrang("khachhang", "Khách hàng & Thú cưng",
                "Quản lý chủ nuôi, danh sách thú cưng và mở nhanh Hồ sơ sức khỏe trọn đời", taoTabKhachHangThuCung());

        themTrang("lichhen", "Lịch hẹn khám bệnh",
                "Sắp xếp lịch hẹn, phân công bác sĩ và chuyển tiếp nhanh sang Phiếu khám", taoTabLichHen());

        if ("Admin".equalsIgnoreCase(currentVaiTro) || "BacSi".equalsIgnoreCase(currentVaiTro)) {
            themTrang("phieukham", "Phiếu khám & Kê đơn thuốc",
                    "Ghi nhận lâm sàng, chỉ số sinh tồn, kê đơn trừ tồn kho và lập hóa đơn nhanh", taoTabPhieuKham());

            themTrang("bacsi", "Bác sĩ & Danh mục Dịch vụ / Thuốc",
                    "Quản lý đội ngũ bác sĩ thú y, bảng giá dịch vụ và danh mục thuốc", taoTabBacSiDichVu());

            khoThuocPanel = new KhoThuocPanel(currentMaTK);
            khoThuocPanel.setOnDataChanged(() -> { taiDichVu(); capNhatBadgeSidebar(); });
            themTrang("khothuoc", "Nhập kho & Quản lý Hạn sử dụng",
                    "Quản lý nhà cung cấp, cảnh báo thuốc sắp hết hạn / tồn thấp và lập phiếu nhập", khoThuocPanel);
        }

        if ("Admin".equalsIgnoreCase(currentVaiTro) || "LeTan".equalsIgnoreCase(currentVaiTro)) {
            themTrang("hoadon", "Hóa đơn & Thanh toán",
                    "Lập hóa đơn từ phiếu khám, áp dụng ưu đãi giảm giá, thanh toán và in phiếu thu", taoTabHoaDon());
        }

        pRightMain.add(pCards, BorderLayout.CENTER);
        con.add(pRightMain, BorderLayout.CENTER);
        caiDatPhimTat();
    }

    private void themTrang(String key, String title, String sub, Component comp) {
        pageMeta.put(key, new String[]{title, sub});
        pCards.add(comp, key);
    }

    private JPanel taoSidebar() {
        JPanel sb = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, XuatPhieuUtil.COLOR_SIDEBAR, 0, getHeight(), new Color(19, 54, 52)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sb.setPreferredSize(new Dimension(248, 700));
        sb.setBorder(BorderFactory.createEmptyBorder(16, 12, 14, 12));

        // Logo thương hiệu trên cùng
        JPanel pBrand = new JPanel(new BorderLayout(10, 0));
        pBrand.setOpaque(false);
        pBrand.setBorder(BorderFactory.createEmptyBorder(2, 6, 16, 6));

        JPanel pCross = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY);
                g2.fillRoundRect(0, 2, 38, 38, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(16, 9, 6, 24, 3, 3);
                g2.fillRoundRect(7, 18, 24, 6, 3, 3);
                g2.dispose();
            }
        };
        pCross.setOpaque(false);
        pCross.setPreferredSize(new Dimension(40, 42));

        JPanel pBrandText = new JPanel();
        pBrandText.setOpaque(false);
        pBrandText.setLayout(new BoxLayout(pBrandText, BoxLayout.Y_AXIS));
        JLabel lName = new JLabel("PETCARE");
        lName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lName.setForeground(Color.WHITE);
        JLabel lSub = new JLabel("Veterinary Clinic");
        lSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lSub.setForeground(XuatPhieuUtil.COLOR_SIDEBAR_ACCENT);
        pBrandText.add(lName);
        pBrandText.add(lSub);

        pBrand.add(pCross, BorderLayout.WEST);
        pBrand.add(pBrandText, BorderLayout.CENTER);
        sb.add(pBrand, BorderLayout.NORTH);

        // Danh sách menu phân nhóm theo RBAC
        JPanel pMenu = new JPanel();
        pMenu.setOpaque(false);
        pMenu.setLayout(new BoxLayout(pMenu, BoxLayout.Y_AXIS));

        themNhomMenu(pMenu, "TỔNG QUAN");
        themNutMenu(pMenu, "dashboard", "Dashboard", "dashboard");

        themNhomMenu(pMenu, "KHÁM & CHĂM SÓC");
        themNutMenu(pMenu, "khachhang", "Khách hàng & Thú cưng", "pets");
        themNutMenu(pMenu, "lichhen", "Lịch hẹn khám", "calendar");

        boolean isAdminOrBs = "Admin".equalsIgnoreCase(currentVaiTro) || "BacSi".equalsIgnoreCase(currentVaiTro);
        boolean isAdminOrLt = "Admin".equalsIgnoreCase(currentVaiTro) || "LeTan".equalsIgnoreCase(currentVaiTro);

        if (isAdminOrBs) {
            themNutMenu(pMenu, "phieukham", "Phiếu khám & Kê đơn", "exam");
            themNhomMenu(pMenu, "KHO & DANH MỤC");
            themNutMenu(pMenu, "bacsi", "Bác sĩ & Dịch vụ", "doctors");
            themNutMenu(pMenu, "khothuoc", "Nhập kho & HSD", "warehouse");
        }
        if (isAdminOrLt) {
            themNhomMenu(pMenu, "TÀI CHÍNH");
            themNutMenu(pMenu, "hoadon", "Hóa đơn & Thanh toán", "invoice");
        }
        pMenu.add(Box.createVerticalGlue());

        JScrollPane scMenu = new JScrollPane(pMenu);
        scMenu.setOpaque(false);
        scMenu.getViewport().setOpaque(false);
        scMenu.setBorder(null);
        scMenu.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sb.add(scMenu, BorderLayout.CENTER);

        // Thẻ hồ sơ người dùng dưới đáy Sidebar
        JPanel pUserCard = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 28));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        pUserCard.setOpaque(false);
        pUserCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String initials = layChuCaiDau(currentHoTen);
        JPanel pAvatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY);
                g2.fillOval(0, 2, 34, 34);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (34 - fm.stringWidth(initials)) / 2, 2 + (34 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        pAvatar.setOpaque(false);
        pAvatar.setPreferredSize(new Dimension(36, 38));

        JPanel pUserMeta = new JPanel();
        pUserMeta.setOpaque(false);
        pUserMeta.setLayout(new BoxLayout(pUserMeta, BoxLayout.Y_AXIS));
        JLabel lHoTen = new JLabel(currentHoTen);
        lHoTen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lHoTen.setForeground(Color.WHITE);
        JLabel lRole = new JLabel(hienThiVaiTro(currentVaiTro));
        lRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lRole.setForeground(XuatPhieuUtil.COLOR_SIDEBAR_ACCENT);
        pUserMeta.add(lHoTen);
        pUserMeta.add(lRole);

        pUserCard.add(pAvatar, BorderLayout.WEST);
        pUserCard.add(pUserMeta, BorderLayout.CENTER);
        sb.add(pUserCard, BorderLayout.SOUTH);
        return sb;
    }

    private void themNhomMenu(JPanel parent, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(XuatPhieuUtil.COLOR_SIDEBAR_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(12, 10, 5, 6));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private void themNutMenu(JPanel parent, String key, String label, String iconName) {
        SidebarItemButton btn = new SidebarItemButton(label, iconName);
        btn.addActionListener(e -> chonTrang(key));
        navButtons.put(key, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(3));
    }

    private JPanel taoTopBar() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(800, 62));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, XuatPhieuUtil.COLOR_BORDER),
                BorderFactory.createEmptyBorder(9, 20, 9, 20)
        ));

        JPanel pLeft = new JPanel();
        pLeft.setOpaque(false);
        pLeft.setLayout(new BoxLayout(pLeft, BoxLayout.Y_AXIS));
        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblPageTitle.setForeground(XuatPhieuUtil.COLOR_TEXT);
        lblPageSub = new JLabel("Tổng quan hoạt động phòng khám");
        lblPageSub.setFont(XuatPhieuUtil.FONT_SMALL);
        lblPageSub.setForeground(XuatPhieuUtil.COLOR_MUTED);
        pLeft.add(lblPageTitle);
        pLeft.add(lblPageSub);

        JPanel pRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pRight.setOpaque(false);
        lblClock = new JLabel(FMT_CLOCK.format(LocalDateTime.now()));
        lblClock.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lblClock.setForeground(XuatPhieuUtil.COLOR_MUTED);
        lblClock.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        if ("Admin".equalsIgnoreCase(currentVaiTro)) {
            JButton btnTaiKhoan = XuatPhieuUtil.taoNutSoft("Tài khoản", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_PRIMARY_LIGHT, "users");
            btnTaiKhoan.addActionListener(e -> moQuanLyTaiKhoan());
            pRight.add(btnTaiKhoan);
        }
        JButton btnDoiMK = XuatPhieuUtil.taoNutVien("Đổi mật khẩu", "lock");
        JButton btnDangXuat = XuatPhieuUtil.taoNutSoft("Đăng xuất", XuatPhieuUtil.COLOR_DANGER, new Color(254, 242, 242), "logout");
        btnDoiMK.addActionListener(e -> doiMatKhau());
        btnDangXuat.addActionListener(e -> {
            new DangNhapUI("Đăng nhập - Quản lý phòng khám thú y").showWindow();
            dispose();
        });
        pRight.add(lblClock);
        pRight.add(btnDoiMK);
        pRight.add(btnDangXuat);

        top.add(pLeft, BorderLayout.WEST);
        top.add(pRight, BorderLayout.EAST);
        return top;
    }

    /** Chuyển phân hệ hiển thị theo tên cardKey và tải mới dữ liệu trang đó. */
    public void chonTrang(String cardKey) {
        if (!navButtons.containsKey(cardKey)) return;
        currentCardKey = cardKey;
        cardLayout.show(pCards, cardKey);

        for (Map.Entry<String, SidebarItemButton> e : navButtons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(cardKey));
        }
        String[] meta = pageMeta.get(cardKey);
        if (meta != null) {
            lblPageTitle.setText(meta[0]);
            lblPageSub.setText(meta[1]);
        }

        switch (cardKey) {
            case "dashboard" -> bieuDoPanel.taiDuLieu();
            case "khachhang" -> { taiKhachHang(); taiThuCung(); }
            case "bacsi" -> { taiBacSi(); taiDichVu(); }
            case "khothuoc" -> { if (khoThuocPanel != null) khoThuocPanel.taiDuLieu(); }
            case "lichhen" -> { taiThuCung(); taiBacSi(); taiLichHen(); }
            case "phieukham" -> { taiThuCung(); taiBacSi(); taiDichVu(); if (modelPK != null) taiPhieuKham(); }
            case "hoadon" -> { if (modelHD != null) taiHoaDon(); }
        }
        capNhatBadgeSidebar();
    }

    private void khoiDongDongHo() {
        clockTimer = new Timer(1000, e -> lblClock.setText(FMT_CLOCK.format(LocalDateTime.now())));
        clockTimer.start();
    }

    @Override
    public void dispose() {
        if (clockTimer != null) clockTimer.stop();
        super.dispose();
    }

    public void showWindow() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(1380, Math.max(1140, screen.width - 48));
        int h = Math.min(840, Math.max(700, screen.height - 60));
        setSize(w, h);
        setMinimumSize(new Dimension(1120, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /* ========================================================================
       2. PHÂN HỆ KHÁCH HÀNG & THÚ CƯNG
       ======================================================================== */
    private JPanel taoTabKhachHangThuCung() {
        // Nửa trên: Khách hàng
        JPanel bodyKH = new JPanel(new BorderLayout(12, 8));
        bodyKH.setBackground(Color.WHITE);
        bodyKH.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel pTimKH = new JPanel(new BorderLayout(8, 0));
        pTimKH.setOpaque(false);
        JPanel pTimKHLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pTimKHLeft.setOpaque(false);
        txtTimKH = XuatPhieuUtil.taoOInput(22, "Tìm theo họ tên hoặc SĐT...");
        JButton btnTimKH = XuatPhieuUtil.taoNut("Tìm kiếm", XuatPhieuUtil.COLOR_PRIMARY, "search");
        JButton btnXoaLocKH = XuatPhieuUtil.taoNutVien("Tất cả", "refresh");
        btnTimKH.addActionListener(e -> taiKhachHang());
        txtTimKH.addActionListener(e -> taiKhachHang());
        btnXoaLocKH.addActionListener(e -> { txtTimKH.setText(""); taiKhachHang(); });
        pTimKHLeft.add(txtTimKH);
        pTimKHLeft.add(btnTimKH);
        pTimKHLeft.add(btnXoaLocKH);

        JButton btnCsvKH = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        btnCsvKH.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblKH, "DanhSach_KhachHang"));
        pTimKH.add(pTimKHLeft, BorderLayout.WEST);
        pTimKH.add(btnCsvKH, BorderLayout.EAST);
        bodyKH.add(pTimKH, BorderLayout.NORTH);

        modelKH = taoModel("Mã KH", "Họ tên", "Số ĐT", "Email", "Địa chỉ");
        tblKH = taoBang(modelKH);
        XuatPhieuUtil.cauHinhCot(tblKH,
                new int[]{68, 175, 112, 175, 240},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT},
                false);
        tblKH.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblKH.getSelectedRow() >= 0) {
                int r = tblKH.convertRowIndexToModel(tblKH.getSelectedRow());
                selMaKH = (Integer) modelKH.getValueAt(r, 0);
                txtTenKH.setText(str(modelKH.getValueAt(r, 1)));
                txtSdtKH.setText(str(modelKH.getValueAt(r, 2)));
                txtEmailKH.setText(str(modelKH.getValueAt(r, 3)));
                txtDiaChiKH.setText(str(modelKH.getValueAt(r, 4)));
                chonComboTheoId(cboChuNuoi, selMaKH);
            }
        });
        bodyKH.add(taoScroll(tblKH), BorderLayout.CENTER);

        JPanel fKH = new JPanel(new GridBagLayout());
        fKH.setBackground(Color.WHITE);
        GridBagConstraints g = gbc();
        txtTenKH = XuatPhieuUtil.taoOInput(16, "Nguyễn Văn A");
        txtSdtKH = XuatPhieuUtil.taoOInput(16, "09xxxxxxxx");
        txtEmailKH = XuatPhieuUtil.taoOInput(16, "email@example.com");
        txtDiaChiKH = XuatPhieuUtil.taoOInput(16, "Địa chỉ liên hệ...");
        themDong(fKH, g, 0, "Họ tên (*):", txtTenKH);
        themDong(fKH, g, 1, "Số ĐT (*):", txtSdtKH);
        themDong(fKH, g, 2, "Email:", txtEmailKH);
        themDong(fKH, g, 3, "Địa chỉ:", txtDiaChiKH);

        JButton btnThemKH = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaKH = XuatPhieuUtil.taoNut("Sửa", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaKH = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiKH = XuatPhieuUtil.taoNutVien("Mới");
        btnThemKH.addActionListener(e -> luuKhachHang(false));
        btnSuaKH.addActionListener(e -> luuKhachHang(true));
        btnXoaKH.addActionListener(e -> xoaTheoId("DELETE FROM dbo.KhachHang WHERE MaKH = ?", selMaKH, () -> { selMaKH = null; taiKhachHang(); }));
        btnMoiKH.addActionListener(e -> { selMaKH = null; txtTenKH.setText(""); txtSdtKH.setText(""); txtEmailKH.setText(""); txtDiaChiKH.setText(""); tblKH.clearSelection(); });
        JPanel bKH = XuatPhieuUtil.taoHangNutDeu(1, 4, btnThemKH, btnSuaKH, btnXoaKH, btnMoiKH);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; fKH.add(bKH, g);
        bodyKH.add(XuatPhieuUtil.taoPanelFormScroll(fKH, 335), BorderLayout.EAST);

        // Nửa dưới: Thú cưng
        JPanel bodyTC = new JPanel(new BorderLayout(12, 8));
        bodyTC.setBackground(Color.WHITE);
        bodyTC.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel pTimTC = new JPanel(new BorderLayout(8, 0));
        pTimTC.setOpaque(false);
        JPanel pTimTCLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pTimTCLeft.setOpaque(false);
        txtTimTC = XuatPhieuUtil.taoOInput(15, "Tìm tên bé, loài, chủ...");
        JButton btnTimTC = XuatPhieuUtil.taoNut("Tìm", XuatPhieuUtil.COLOR_PRIMARY, "search");
        JButton btnXoaLocTC = XuatPhieuUtil.taoNutVien("Tất cả", "refresh");
        btnTimTC.addActionListener(e -> taiThuCung());
        txtTimTC.addActionListener(e -> taiThuCung());
        btnXoaLocTC.addActionListener(e -> { txtTimTC.setText(""); taiThuCung(); });
        pTimTCLeft.add(txtTimTC);
        pTimTCLeft.add(btnTimTC);
        pTimTCLeft.add(btnXoaLocTC);

        JPanel pTimTCRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        pTimTCRight.setOpaque(false);
        JButton btnHoSoTC = XuatPhieuUtil.taoNut("Hồ sơ bé", XuatPhieuUtil.COLOR_ACCENT, "heart");
        JButton btnDatLichTC = XuatPhieuUtil.taoNutSoft("Đặt lịch", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_PRIMARY_LIGHT, "calendar");
        btnHoSoTC.addActionListener(e -> moHoSoThuCung());
        btnDatLichTC.addActionListener(e -> datLichNhanhTuThuCung());
        pTimTCRight.add(btnHoSoTC);
        pTimTCRight.add(btnDatLichTC);
        if ("Admin".equalsIgnoreCase(currentVaiTro) || "BacSi".equalsIgnoreCase(currentVaiTro)) {
            JButton btnKhamNgayTC = XuatPhieuUtil.taoNut("Khám ngay", XuatPhieuUtil.COLOR_PRIMARY, "exam");
            btnKhamNgayTC.addActionListener(e -> khamNgayTuThuCung());
            pTimTCRight.add(btnKhamNgayTC);
        }
        JButton btnCsvTC = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        btnCsvTC.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblTC, "DanhSach_ThuCung"));
        pTimTCRight.add(btnCsvTC);
        pTimTC.add(pTimTCLeft, BorderLayout.WEST);
        pTimTC.add(pTimTCRight, BorderLayout.EAST);
        bodyTC.add(pTimTC, BorderLayout.NORTH);

        modelTC = taoModel("Mã TC", "Mã KH", "Chủ nuôi", "Tên thú cưng", "Loài", "Giống", "Giới tính", "Ngày sinh", "Cân nặng", "Màu lông", "Lưu ý / Dị ứng");
        tblTC = taoBang(modelTC);
        XuatPhieuUtil.cauHinhCot(tblTC,
                new int[]{62, 62, 148, 115, 78, 128, 86, 98, 82, 100, 175},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER,
                        SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT},
                true);
        tblTC.getColumnModel().getColumn(6).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblTC.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblTC.getSelectedRow() >= 0) {
                    moHoSoThuCung();
                }
            }
        });
        tblTC.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblTC.getSelectedRow() >= 0) {
                int r = tblTC.convertRowIndexToModel(tblTC.getSelectedRow());
                selMaTC = (Integer) modelTC.getValueAt(r, 0);
                chonComboTheoId(cboChuNuoi, (Integer) modelTC.getValueAt(r, 1));
                txtTenTC.setText(str(modelTC.getValueAt(r, 3)));
                cboLoaiTC.setSelectedItem(str(modelTC.getValueAt(r, 4)));
                txtGiong.setText(str(modelTC.getValueAt(r, 5)));
                cboGioiTinhTC.setSelectedItem(str(modelTC.getValueAt(r, 6)));
                txtNgaySinh.setText(str(modelTC.getValueAt(r, 7)));
                txtCanNang.setText(str(modelTC.getValueAt(r, 8)));
                txtMauLong.setText(str(modelTC.getValueAt(r, 9)));
                txtGhiChuTC.setText(str(modelTC.getValueAt(r, 10)));
            }
        });
        bodyTC.add(taoScroll(tblTC), BorderLayout.CENTER);

        // Form thú cưng ghép cặp để gọn chiều dọc và cuộn được
        JPanel fTC = new JPanel();
        fTC.setBackground(Color.WHITE);
        fTC.setLayout(new BoxLayout(fTC, BoxLayout.Y_AXIS));

        cboChuNuoi = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboChuNuoi);
        txtTenTC = XuatPhieuUtil.taoOInput(15, "Tên thú cưng...");
        cboLoaiTC = new JComboBox<>(new String[]{"Chó", "Mèo", "Hamster", "Thỏ", "Chim", "Khác"});
        cboLoaiTC.setEditable(true);
        XuatPhieuUtil.lamDepCombo(cboLoaiTC);
        txtGiong = XuatPhieuUtil.taoOInput(15, "Poodle, Anh lông ngắn...");
        cboGioiTinhTC = new JComboBox<>(new String[]{"Đực", "Cái", "Chưa rõ"});
        XuatPhieuUtil.lamDepCombo(cboGioiTinhTC);
        txtNgaySinh = XuatPhieuUtil.taoOInput(10, "dd/MM/yyyy");
        txtCanNang = XuatPhieuUtil.taoOInput(10, "vd: 4.2");
        txtMauLong = XuatPhieuUtil.taoOInput(15, "Trắng, Vàng kem...");
        txtGhiChuTC = XuatPhieuUtil.taoOInput(15, "Dị ứng thức ăn, lưu ý đặc biệt...");

        fTC.add(taoFieldKhoi("Chủ nuôi (*):", cboChuNuoi));
        fTC.add(Box.createVerticalStrut(4));
        fTC.add(taoFieldKhoi("Tên thú cưng (*):", txtTenTC));
        fTC.add(Box.createVerticalStrut(4));

        JPanel rowLG = new JPanel(new GridLayout(1, 2, 8, 0));
        rowLG.setOpaque(false);
        rowLG.setAlignmentX(LEFT_ALIGNMENT);
        rowLG.add(taoFieldKhoi("Loài (*):", cboLoaiTC));
        rowLG.add(taoFieldKhoi("Giới tính:", cboGioiTinhTC));
        fTC.add(rowLG);
        fTC.add(Box.createVerticalStrut(4));

        JPanel rowGM = new JPanel(new GridLayout(1, 2, 8, 0));
        rowGM.setOpaque(false);
        rowGM.setAlignmentX(LEFT_ALIGNMENT);
        rowGM.add(taoFieldKhoi("Giống:", txtGiong));
        rowGM.add(taoFieldKhoi("Màu lông:", txtMauLong));
        fTC.add(rowGM);
        fTC.add(Box.createVerticalStrut(4));

        JPanel rowNC = new JPanel(new GridLayout(1, 2, 8, 0));
        rowNC.setOpaque(false);
        rowNC.setAlignmentX(LEFT_ALIGNMENT);
        rowNC.add(taoFieldKhoi("Ngày sinh (dd/MM/yyyy):", txtNgaySinh));
        rowNC.add(taoFieldKhoi("Cân nặng (kg):", txtCanNang));
        fTC.add(rowNC);
        fTC.add(Box.createVerticalStrut(4));

        fTC.add(taoFieldKhoi("Lưu ý / Dị ứng:", txtGhiChuTC));
        fTC.add(Box.createVerticalStrut(8));

        JButton btnThemTC = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaTC = XuatPhieuUtil.taoNut("Sửa", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaTC = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiTC = XuatPhieuUtil.taoNutVien("Mới");
        btnThemTC.addActionListener(e -> luuThuCung(false));
        btnSuaTC.addActionListener(e -> luuThuCung(true));
        btnXoaTC.addActionListener(e -> xoaTheoId("DELETE FROM dbo.ThuCung WHERE MaTC = ?", selMaTC, () -> { selMaTC = null; taiThuCung(); }));
        btnMoiTC.addActionListener(e -> { selMaTC = null; txtTenTC.setText(""); txtGiong.setText(""); txtNgaySinh.setText(""); txtCanNang.setText(""); txtMauLong.setText(""); txtGhiChuTC.setText(""); tblTC.clearSelection(); });
        JPanel bTC = XuatPhieuUtil.taoHangNutDeu(1, 4, btnThemTC, btnSuaTC, btnXoaTC, btnMoiTC);
        bTC.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        fTC.add(bTC);
        bodyTC.add(XuatPhieuUtil.taoPanelFormScroll(fTC, 345), BorderLayout.EAST);

        JLabel lblTipHoSo = XuatPhieuUtil.taoBadgeNhan(
                "Mẹo: Nhấp đúp thú cưng để mở Hồ sơ sức khỏe",
                XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_SEL_BG);

        return bocSplit(
                XuatPhieuUtil.taoCard("1. Danh sách Khách hàng (Chủ nuôi)", bodyKH),
                XuatPhieuUtil.taoCard("2. Danh sách Thú cưng", null, lblTipHoSo, bodyTC),
                0.42);
    }

    /* ========================================================================
       3. PHÂN HỆ BÁC SĨ & DỊCH VỤ / THUỐC
       ======================================================================== */
    private JPanel taoTabBacSiDichVu() {
        JPanel bodyBS = new JPanel(new BorderLayout(12, 8));
        bodyBS.setBackground(Color.WHITE);
        bodyBS.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel pTimBS = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pTimBS.setOpaque(false);
        txtTimBS = XuatPhieuUtil.taoOInput(22, "Tìm bác sĩ theo tên, chuyên khoa, SĐT...");
        txtTimBS.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locBacSi(); }
        });
        pTimBS.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        pTimBS.add(txtTimBS);
        bodyBS.add(pTimBS, BorderLayout.NORTH);

        modelBS = taoModel("Mã BS", "Họ tên", "Chuyên khoa", "Số ĐT", "Email", "Trạng thái");
        tblBS = taoBang(modelBS);
        sorterBS = new TableRowSorter<>(modelBS);
        tblBS.setRowSorter(sorterBS);
        XuatPhieuUtil.cauHinhCot(tblBS,
                new int[]{72, 175, 165, 110, 185, 134},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER},
                false);
        tblBS.getColumnModel().getColumn(5).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblBS.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblBS.getSelectedRow() >= 0) {
                int r = tblBS.convertRowIndexToModel(tblBS.getSelectedRow());
                selMaBS = (Integer) modelBS.getValueAt(r, 0);
                txtTenBS.setText(str(modelBS.getValueAt(r, 1)));
                txtChuyenKhoa.setText(str(modelBS.getValueAt(r, 2)));
                txtSdtBS.setText(str(modelBS.getValueAt(r, 3)));
                txtEmailBS.setText(str(modelBS.getValueAt(r, 4)));
                cboTrangThaiBS.setSelectedItem(str(modelBS.getValueAt(r, 5)));
            }
        });
        bodyBS.add(taoScroll(tblBS), BorderLayout.CENTER);

        JPanel fBS = new JPanel(new GridBagLayout());
        fBS.setBackground(Color.WHITE);
        GridBagConstraints g1 = gbc();
        txtTenBS = XuatPhieuUtil.taoOInput(16, "BS. Nguyễn Văn B");
        txtChuyenKhoa = XuatPhieuUtil.taoOInput(16, "Nội khoa, Ngoại khoa...");
        txtSdtBS = XuatPhieuUtil.taoOInput(16, "09xxxxxxxx");
        txtEmailBS = XuatPhieuUtil.taoOInput(16, "bacsi@petcare.vn");
        cboTrangThaiBS = new JComboBox<>(new String[]{"Đang làm việc", "Tạm nghỉ", "Đã nghỉ việc"});
        XuatPhieuUtil.lamDepCombo(cboTrangThaiBS);
        themDong(fBS, g1, 0, "Họ tên (*):", txtTenBS);
        themDong(fBS, g1, 1, "Chuyên khoa (*):", txtChuyenKhoa);
        themDong(fBS, g1, 2, "Số ĐT (*):", txtSdtBS);
        themDong(fBS, g1, 3, "Email:", txtEmailBS);
        themDong(fBS, g1, 4, "Trạng thái:", cboTrangThaiBS);

        JButton btnThemBS = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaBS = XuatPhieuUtil.taoNut("Sửa", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaBS = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiBS = XuatPhieuUtil.taoNutVien("Mới");
        btnThemBS.addActionListener(e -> luuBacSi(false));
        btnSuaBS.addActionListener(e -> luuBacSi(true));
        btnXoaBS.addActionListener(e -> xoaTheoId("DELETE FROM dbo.BacSi WHERE MaBS = ?", selMaBS, () -> { selMaBS = null; taiBacSi(); }));
        btnMoiBS.addActionListener(e -> { selMaBS = null; txtTenBS.setText(""); txtChuyenKhoa.setText(""); txtSdtBS.setText(""); txtEmailBS.setText(""); tblBS.clearSelection(); });
        JPanel bBS = XuatPhieuUtil.taoHangNutDeu(1, 4, btnThemBS, btnSuaBS, btnXoaBS, btnMoiBS);
        g1.gridx = 0; g1.gridy = 5; g1.gridwidth = 2; fBS.add(bBS, g1);
        bodyBS.add(XuatPhieuUtil.taoPanelFormScroll(fBS, 335), BorderLayout.EAST);

        // Dưới: Dịch vụ & Thuốc
        JPanel bodyDV = new JPanel(new BorderLayout(12, 8));
        bodyDV.setBackground(Color.WHITE);
        bodyDV.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel pTimDV = new JPanel(new BorderLayout(8, 0));
        pTimDV.setOpaque(false);
        JPanel pTimDVLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pTimDVLeft.setOpaque(false);
        txtTimDV = XuatPhieuUtil.taoOInput(18, "Tìm tên dịch vụ / thuốc...");
        cboLocLoaiDV = new JComboBox<>(new String[]{"Tất cả loại", "Dịch vụ", "Thuốc"});
        XuatPhieuUtil.lamDepCombo(cboLocLoaiDV);
        cboLocTrangThaiDV = new JComboBox<>(new String[]{"Đang kinh doanh", "Ngừng kinh doanh", "Tất cả trạng thái"});
        XuatPhieuUtil.lamDepCombo(cboLocTrangThaiDV);
        txtTimDV.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locDichVu(); }
        });
        cboLocLoaiDV.addActionListener(e -> locDichVu());
        cboLocTrangThaiDV.addActionListener(e -> locDichVu());
        pTimDVLeft.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        pTimDVLeft.add(txtTimDV);
        pTimDVLeft.add(cboLocLoaiDV);
        pTimDVLeft.add(cboLocTrangThaiDV);

        JButton btnCsvDV = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        btnCsvDV.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblDV, "DanhMuc_DichVuThuoc"));
        pTimDV.add(pTimDVLeft, BorderLayout.WEST);
        pTimDV.add(btnCsvDV, BorderLayout.EAST);
        bodyDV.add(pTimDV, BorderLayout.NORTH);

        modelDV = taoModel("Mã DV", "Tên dịch vụ / thuốc", "Loại", "ĐVT", "Đơn giá", "Tồn kho", "Hạn sử dụng", "Trạng thái", "Mô tả");
        tblDV = taoBang(modelDV);
        sorterDV = new TableRowSorter<>(modelDV);
        tblDV.setRowSorter(sorterDV);
        XuatPhieuUtil.cauHinhCot(tblDV,
                new int[]{62, 156, 86, 62, 92, 68, 92, 128, 170},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER,
                        SwingConstants.RIGHT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT},
                true);
        tblDV.getColumnModel().getColumn(2).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblDV.getColumnModel().getColumn(7).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblDV.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblDV.getSelectedRow() >= 0) {
                int r = tblDV.convertRowIndexToModel(tblDV.getSelectedRow());
                selMaDV = (Integer) modelDV.getValueAt(r, 0);
                txtTenDV.setText(str(modelDV.getValueAt(r, 1)));
                cboLoaiDV.setSelectedItem(str(modelDV.getValueAt(r, 2)));
                txtDvtDV.setText(str(modelDV.getValueAt(r, 3)));
                txtDonGiaDV.setText(str(modelDV.getValueAt(r, 4)).replaceAll("[^0-9]", ""));
                String ton = str(modelDV.getValueAt(r, 5));
                txtTonKhoDV.setText("—".equals(ton) ? "" : ton);
                String hsd = str(modelDV.getValueAt(r, 6));
                txtHsdDV.setText("—".equals(hsd) ? "" : hsd);
                cboTrangThaiDV.setSelectedItem(str(modelDV.getValueAt(r, 7)));
                txtMoTaDV.setText(str(modelDV.getValueAt(r, 8)));
            }
        });
        bodyDV.add(taoScroll(tblDV), BorderLayout.CENTER);

        // Form dịch vụ ghép cặp gọn
        JPanel fDV = new JPanel();
        fDV.setBackground(Color.WHITE);
        fDV.setLayout(new BoxLayout(fDV, BoxLayout.Y_AXIS));

        txtTenDV = XuatPhieuUtil.taoOInput(16, "Tên dịch vụ hoặc thuốc...");
        cboLoaiDV = new JComboBox<>(new String[]{"Dịch vụ", "Thuốc"});
        XuatPhieuUtil.lamDepCombo(cboLoaiDV);
        txtDvtDV = XuatPhieuUtil.taoOInput(10, "Lần, Viên, Lọ...");
        txtDonGiaDV = XuatPhieuUtil.taoOInput(10, "vd: 150000");
        txtTonKhoDV = XuatPhieuUtil.taoOInput(10, "0");
        txtHsdDV = XuatPhieuUtil.taoOInput(10, "dd/MM/yyyy");
        cboTrangThaiDV = new JComboBox<>(new String[]{"Đang kinh doanh", "Ngừng kinh doanh"});
        XuatPhieuUtil.lamDepCombo(cboTrangThaiDV);
        txtMoTaDV = XuatPhieuUtil.taoOInput(16, "Mô tả công dụng...");
        cboLoaiDV.addActionListener(e -> {
            boolean isThuoc = "Thuốc".equals(cboLoaiDV.getSelectedItem());
            txtTonKhoDV.setEnabled(isThuoc);
            txtHsdDV.setEnabled(isThuoc);
            if (!isThuoc) {
                txtTonKhoDV.setText("");
                txtHsdDV.setText("");
            }
        });
        txtTonKhoDV.setEnabled(false);
        txtHsdDV.setEnabled(false);

        fDV.add(taoFieldKhoi("Tên dịch vụ / thuốc (*):", txtTenDV));
        fDV.add(Box.createVerticalStrut(4));

        JPanel rowLD = new JPanel(new GridLayout(1, 2, 8, 0));
        rowLD.setOpaque(false);
        rowLD.setAlignmentX(LEFT_ALIGNMENT);
        rowLD.add(taoFieldKhoi("Loại (*):", cboLoaiDV));
        rowLD.add(taoFieldKhoi("Đơn vị tính (*):", txtDvtDV));
        fDV.add(rowLD);
        fDV.add(Box.createVerticalStrut(4));

        JPanel rowGT = new JPanel(new GridLayout(1, 2, 8, 0));
        rowGT.setOpaque(false);
        rowGT.setAlignmentX(LEFT_ALIGNMENT);
        rowGT.add(taoFieldKhoi("Đơn giá VNĐ (*):", txtDonGiaDV));
        rowGT.add(taoFieldKhoi("Tồn kho (Thuốc):", txtTonKhoDV));
        fDV.add(rowGT);
        fDV.add(Box.createVerticalStrut(4));

        JPanel rowHT = new JPanel(new GridLayout(1, 2, 8, 0));
        rowHT.setOpaque(false);
        rowHT.setAlignmentX(LEFT_ALIGNMENT);
        rowHT.add(taoFieldKhoi("Hạn SD (dd/MM/yyyy):", txtHsdDV));
        rowHT.add(taoFieldKhoi("Trạng thái:", cboTrangThaiDV));
        fDV.add(rowHT);
        fDV.add(Box.createVerticalStrut(4));
        fDV.add(taoFieldKhoi("Mô tả:", txtMoTaDV));
        fDV.add(Box.createVerticalStrut(8));

        JButton btnThemDV = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaDV = XuatPhieuUtil.taoNut("Sửa", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaDV = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiDV = XuatPhieuUtil.taoNutVien("Mới");
        btnThemDV.addActionListener(e -> luuDichVu(false));
        btnSuaDV.addActionListener(e -> luuDichVu(true));
        btnXoaDV.addActionListener(e -> xoaHoacAnDichVu());
        btnMoiDV.addActionListener(e -> { selMaDV = null; txtTenDV.setText(""); txtDvtDV.setText(""); txtDonGiaDV.setText(""); txtTonKhoDV.setText(""); txtHsdDV.setText(""); txtMoTaDV.setText(""); cboTrangThaiDV.setSelectedIndex(0); tblDV.clearSelection(); });
        JPanel bDV = XuatPhieuUtil.taoHangNutDeu(1, 4, btnThemDV, btnSuaDV, btnXoaDV, btnMoiDV);
        bDV.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        fDV.add(bDV);
        bodyDV.add(XuatPhieuUtil.taoPanelFormScroll(fDV, 345), BorderLayout.EAST);

        return bocSplit(
                XuatPhieuUtil.taoCard("1. Đội ngũ Bác sĩ thú y", bodyBS),
                XuatPhieuUtil.taoCard("2. Danh mục Dịch vụ & Kho Thuốc", bodyDV),
                0.42);
    }

    /* ========================================================================
       4. PHÂN HỆ LỊCH HẸN KHÁM
       ======================================================================== */
    private JPanel taoTabLichHen() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(XuatPhieuUtil.COLOR_BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel bodyList = new JPanel(new BorderLayout(8, 10));
        bodyList.setBackground(Color.WHITE);
        bodyList.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel topLH = new JPanel(new BorderLayout(8, 0));
        topLH.setOpaque(false);
        JPanel topLHLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        topLHLeft.setOpaque(false);
        txtTimLH = XuatPhieuUtil.taoOInput(10, "Tìm thú, chủ, BS...");
        cboLocTrangThaiLH = new JComboBox<>(new String[]{"Tất cả trạng thái", "Chờ khám", "Đang khám", "Hoàn thành", "Đã hủy"});
        XuatPhieuUtil.lamDepCombo(cboLocTrangThaiLH);
        cboLocTrangThaiLH.setPreferredSize(new Dimension(132, 32));
        cboLocNgayLH = new JComboBox<>(new String[]{"Mọi ngày", "Hôm nay", "7 ngày tới", "Quá hạn"});
        XuatPhieuUtil.lamDepCombo(cboLocNgayLH);
        cboLocNgayLH.setPreferredSize(new Dimension(106, 32));
        txtTimLH.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locLichHen(); }
        });
        cboLocTrangThaiLH.addActionListener(e -> locLichHen());
        cboLocNgayLH.addActionListener(e -> locLichHen());
        topLHLeft.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        topLHLeft.add(txtTimLH);
        topLHLeft.add(cboLocTrangThaiLH);
        topLHLeft.add(cboLocNgayLH);

        JPanel topLHRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        topLHRight.setOpaque(false);
        if ("Admin".equalsIgnoreCase(currentVaiTro) || "BacSi".equalsIgnoreCase(currentVaiTro)) {
            JButton btnLapPKTuLH = XuatPhieuUtil.taoNut("Lập Phiếu khám", XuatPhieuUtil.COLOR_ACCENT, "exam");
            btnLapPKTuLH.addActionListener(e -> lapPhieuKhamTuLichHen());
            topLHRight.add(btnLapPKTuLH);
        }
        JButton btnCsv = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        btnCsv.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblLH, "DanhSach_LichHen"));
        topLHRight.add(btnCsv);
        topLH.add(topLHLeft, BorderLayout.WEST);
        topLH.add(topLHRight, BorderLayout.EAST);
        bodyList.add(topLH, BorderLayout.NORTH);

        modelLH = taoModel("Mã LH", "Mã TC", "Thú cưng", "Chủ nuôi", "Bác sĩ", "Thời gian hẹn", "Lý do khám", "Trạng thái", "Ghi chú");
        tblLH = taoBang(modelLH);
        sorterLH = new TableRowSorter<>(modelLH);
        tblLH.setRowSorter(sorterLH);
        JPopupMenu popupLH = new JPopupMenu();
        JMenuItem miDangKham = new JMenuItem("Chuyển sang Đang khám");
        JMenuItem miHoanThanh = new JMenuItem("Đánh dấu Hoàn thành");
        JMenuItem miHuy = new JMenuItem("Hủy lịch hẹn");
        miDangKham.addActionListener(e -> capNhatTrangThaiLichNhanh("Đang khám"));
        miHoanThanh.addActionListener(e -> capNhatTrangThaiLichNhanh("Hoàn thành"));
        miHuy.addActionListener(e -> capNhatTrangThaiLichNhanh("Đã hủy"));
        popupLH.add(miDangKham);
        popupLH.add(miHoanThanh);
        popupLH.add(miHuy);
        if ("Admin".equalsIgnoreCase(currentVaiTro) || "BacSi".equalsIgnoreCase(currentVaiTro)) {
            JMenuItem miLapPK = new JMenuItem("Lập Phiếu khám ngay");
            miLapPK.addActionListener(e -> lapPhieuKhamTuLichHen());
            popupLH.addSeparator();
            popupLH.add(miLapPK);
        }
        tblLH.setComponentPopupMenu(popupLH);
        tblLH.setToolTipText("Nhấp chuột phải để đổi nhanh trạng thái lịch hẹn");
        XuatPhieuUtil.cauHinhCot(tblLH,
                new int[]{64, 64, 115, 150, 150, 130, 185, 124, 165},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT,
                        SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT},
                true);
        tblLH.getColumnModel().getColumn(7).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblLH.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLH.getSelectedRow() >= 0) {
                int r = tblLH.convertRowIndexToModel(tblLH.getSelectedRow());
                selMaLH = (Integer) modelLH.getValueAt(r, 0);
                chonHoacThemThuCung(cboThuCungLH, (Integer) modelLH.getValueAt(r, 1), str(modelLH.getValueAt(r, 2)));
                Integer maBS = lhMaBSMap.get(selMaLH);
                if (maBS != null) {
                    chonHoacThemBacSi(cboBacSiLH, maBS, str(modelLH.getValueAt(r, 4)));
                }
                txtThoiGianLH.setText(str(modelLH.getValueAt(r, 5)));
                txtLyDoLH.setText(str(modelLH.getValueAt(r, 6)));
                cboTrangThaiLH.setSelectedItem(str(modelLH.getValueAt(r, 7)));
                txtGhiChuLH.setText(str(modelLH.getValueAt(r, 8)));
            }
        });
        bodyList.add(taoScroll(tblLH), BorderLayout.CENTER);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        cboThuCungLH = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboThuCungLH);
        cboBacSiLH = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboBacSiLH);
        txtThoiGianLH = XuatPhieuUtil.taoOInput(17, "dd/MM/yyyy HH:mm");
        txtThoiGianLH.setText(FMT_DT.format(LocalDateTime.now().plusHours(1)));
        txtLyDoLH = XuatPhieuUtil.taoOInput(17, "Khám định kỳ, tiêm phòng...");
        cboTrangThaiLH = new JComboBox<>(new String[]{"Chờ khám", "Đang khám", "Hoàn thành", "Đã hủy"});
        XuatPhieuUtil.lamDepCombo(cboTrangThaiLH);
        txtGhiChuLH = XuatPhieuUtil.taoOInput(17, "Ghi chú thêm...");

        JPanel pThuocPickLH = new JPanel(new BorderLayout(6, 0));
        pThuocPickLH.setOpaque(false);
        pThuocPickLH.add(cboThuCungLH, BorderLayout.CENTER);
        JButton btnKhachMoiLH = XuatPhieuUtil.taoNutSoft("Mới", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_PRIMARY_LIGHT, "plus");
        btnKhachMoiLH.setPreferredSize(new Dimension(74, 30));
        btnKhachMoiLH.setToolTipText("Thêm nhanh Khách hàng & Thú cưng mới ngay khi đặt lịch");
        btnKhachMoiLH.addActionListener(e -> themKhachVaThuNhanh());
        pThuocPickLH.add(btnKhachMoiLH, BorderLayout.EAST);

        form.add(taoFieldKhoi("Thú cưng (*):", pThuocPickLH));
        form.add(Box.createVerticalStrut(7));
        form.add(taoFieldKhoi("Bác sĩ phụ trách:", cboBacSiLH));
        form.add(Box.createVerticalStrut(7));
        form.add(taoFieldKhoi("Thời gian hẹn (dd/MM/yyyy HH:mm) (*):", txtThoiGianLH));
        form.add(Box.createVerticalStrut(7));
        form.add(taoFieldKhoi("Lý do khám (*):", txtLyDoLH));
        form.add(Box.createVerticalStrut(7));
        form.add(taoFieldKhoi("Trạng thái:", cboTrangThaiLH));
        form.add(Box.createVerticalStrut(7));
        form.add(taoFieldKhoi("Ghi chú:", txtGhiChuLH));
        form.add(Box.createVerticalStrut(12));

        JButton btnThem = XuatPhieuUtil.taoNut("Đặt lịch", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSua = XuatPhieuUtil.taoNut("Cập nhật", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoa = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoi = XuatPhieuUtil.taoNutVien("Mới");
        btnThem.addActionListener(e -> luuLichHen(false));
        btnSua.addActionListener(e -> luuLichHen(true));
        btnXoa.addActionListener(e -> xoaTheoId("DELETE FROM dbo.LichHen WHERE MaLH = ?", selMaLH, () -> { selMaLH = null; taiLichHen(); }));
        btnMoi.addActionListener(e -> {
            selMaLH = null;
            txtThoiGianLH.setText(FMT_DT.format(LocalDateTime.now().plusHours(1)));
            txtLyDoLH.setText("");
            txtGhiChuLH.setText("");
            cboTrangThaiLH.setSelectedIndex(0);
            if (currentMaBS != null) chonComboTheoId(cboBacSiLH, currentMaBS);
            tblLH.clearSelection();
        });
        JPanel bLH = XuatPhieuUtil.taoHangNutDeu(2, 2, btnThem, btnSua, btnXoa, btnMoi);
        bLH.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        form.add(bLH);

        root.add(XuatPhieuUtil.taoCard("Danh sách Lịch hẹn khám", bodyList), BorderLayout.CENTER);
        root.add(XuatPhieuUtil.taoCard("Đặt / Cập nhật Lịch hẹn", XuatPhieuUtil.taoPanelFormScroll(form, 355)), BorderLayout.EAST);
        return root;
    }

    /* ========================================================================
       5. PHÂN HỆ PHIẾU KHÁM & KÊ ĐƠN THUỐC
       ======================================================================== */
    private JPanel taoTabPhieuKham() {
        JPanel bodyPK = new JPanel(new BorderLayout(12, 8));
        bodyPK.setBackground(Color.WHITE);
        bodyPK.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel topPK = new JPanel(new BorderLayout(8, 0));
        topPK.setOpaque(false);
        JPanel topPKLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        topPKLeft.setOpaque(false);
        txtTimPK = XuatPhieuUtil.taoOInput(12, "Tìm thú, chủ, chẩn đoán...");
        cboLocTrangThaiPK = new JComboBox<>(new String[]{"Tất cả trạng thái", "Đang điều trị", "Hoàn tất"});
        XuatPhieuUtil.lamDepCombo(cboLocTrangThaiPK);
        cboLocTrangThaiPK.setPreferredSize(new Dimension(132, 32));
        txtTimPK.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locPhieuKham(); }
        });
        cboLocTrangThaiPK.addActionListener(e -> locPhieuKham());
        topPKLeft.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        topPKLeft.add(txtTimPK);
        topPKLeft.add(cboLocTrangThaiPK);

        JPanel topPKRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        topPKRight.setOpaque(false);
        JButton btnHoSoPK = XuatPhieuUtil.taoNutSoft("Hồ sơ bé", XuatPhieuUtil.COLOR_ACCENT, new Color(239, 246, 255), "heart");
        JButton btnInDon = XuatPhieuUtil.taoNut("In Đơn thuốc", XuatPhieuUtil.COLOR_ACCENT, "print");
        JButton btnLapHDNhanh = XuatPhieuUtil.taoNut("Lập Hóa đơn", XuatPhieuUtil.COLOR_SUCCESS, "invoice");
        btnHoSoPK.addActionListener(e -> moHoSoTuPhieuKham());
        btnInDon.addActionListener(e -> inDonThuoc());
        btnLapHDNhanh.addActionListener(e -> lapHoaDonNhanhTuPhieuKham());
        topPKRight.add(btnHoSoPK);
        topPKRight.add(btnInDon);
        topPKRight.add(btnLapHDNhanh);

        topPK.add(topPKLeft, BorderLayout.WEST);
        topPK.add(topPKRight, BorderLayout.EAST);
        bodyPK.add(topPK, BorderLayout.NORTH);

        modelPK = taoModel("Mã PK", "Ngày khám", "Thú cưng", "Chủ nuôi", "Bác sĩ", "Cân nặng", "Nhiệt độ", "Triệu chứng", "Chẩn đoán", "Phác đồ", "Tái khám", "Trạng thái");
        tblPK = taoBang(modelPK);
        sorterPK = new TableRowSorter<>(modelPK);
        tblPK.setRowSorter(sorterPK);
        XuatPhieuUtil.cauHinhCot(tblPK,
                new int[]{62, 124, 96, 145, 145, 76, 78, 175, 175, 185, 96, 126},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT,
                        SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT,
                        SwingConstants.CENTER, SwingConstants.CENTER},
                true);
        tblPK.getColumnModel().getColumn(11).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblPK.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPK.getSelectedRow() >= 0) {
                int r = tblPK.convertRowIndexToModel(tblPK.getSelectedRow());
                selMaPK = (Integer) modelPK.getValueAt(r, 0);
                pendingMaLH = null;
                int[] refs = pkRefs.get(selMaPK);
                if (refs != null) {
                    chonHoacThemThuCung(cboThuCungPK, refs[0], str(modelPK.getValueAt(r, 2)));
                    chonHoacThemBacSi(cboBacSiPK, refs[1], str(modelPK.getValueAt(r, 4)));
                    lblLienKetLH.setText(refs[2] > 0 ? ("Liên kết Lịch hẹn #" + refs[2]) : "Khám trực tiếp (không qua lịch hẹn)");
                }
                txtCanNangPK.setText(str(modelPK.getValueAt(r, 5)));
                txtNhietDoPK.setText(str(modelPK.getValueAt(r, 6)));
                txtTrieuChung.setText(str(modelPK.getValueAt(r, 7)));
                txtChanDoan.setText(str(modelPK.getValueAt(r, 8)));
                txtPhacDo.setText(str(modelPK.getValueAt(r, 9)));
                txtTaiKham.setText(str(modelPK.getValueAt(r, 10)));
                cboTrangThaiPK.setSelectedItem(str(modelPK.getValueAt(r, 11)));
                taiChiTietPhieuKham(selMaPK);
            }
        });
        bodyPK.add(taoScroll(tblPK), BorderLayout.CENTER);

        // Form Phiếu khám ghép cặp các ô ngắn & cuộn mảnh để không bao giờ khuất nút
        JPanel fPK = new JPanel();
        fPK.setBackground(Color.WHITE);
        fPK.setLayout(new BoxLayout(fPK, BoxLayout.Y_AXIS));

        cboThuCungPK = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboThuCungPK);
        cboThuCungPK.addActionListener(e -> {
            if (selMaPK == null && txtCanNangPK != null && txtCanNangPK.getText().trim().isEmpty()) {
                goiYCanNangThuCung();
            }
        });
        cboBacSiPK = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboBacSiPK);
        txtCanNangPK = XuatPhieuUtil.taoOInput(10, "vd: 4.2");
        txtNhietDoPK = XuatPhieuUtil.taoOInput(10, "38.5");
        txtTrieuChung = XuatPhieuUtil.taoOInput(16, "Biếng ăn, sốt, gãi tai...");
        txtChanDoan = XuatPhieuUtil.taoOInput(16, "Kết luận chẩn đoán...");
        txtPhacDo = XuatPhieuUtil.taoOInput(16, "Hướng điều trị...");
        txtTaiKham = XuatPhieuUtil.taoOInput(10, "dd/MM/yyyy");
        cboTrangThaiPK = new JComboBox<>(new String[]{"Đang điều trị", "Hoàn tất"});
        XuatPhieuUtil.lamDepCombo(cboTrangThaiPK);

        lblLienKetLH = new JLabel("Khám trực tiếp (chưa gắn lịch hẹn)");
        lblLienKetLH.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lblLienKetLH.setForeground(XuatPhieuUtil.COLOR_ACCENT);
        lblLienKetLH.setAlignmentX(LEFT_ALIGNMENT);

        fPK.add(lblLienKetLH);
        fPK.add(Box.createVerticalStrut(4));
        fPK.add(taoFieldKhoi("Thú cưng (*):", cboThuCungPK));
        fPK.add(Box.createVerticalStrut(4));
        fPK.add(taoFieldKhoi("Bác sĩ khám (*):", cboBacSiPK));
        fPK.add(Box.createVerticalStrut(4));

        JPanel rowVit = new JPanel(new GridLayout(1, 2, 8, 0));
        rowVit.setOpaque(false);
        rowVit.setAlignmentX(LEFT_ALIGNMENT);
        rowVit.add(taoFieldKhoi("Cân nặng (kg):", txtCanNangPK));
        rowVit.add(taoFieldKhoi("Nhiệt độ (°C):", txtNhietDoPK));
        fPK.add(rowVit);
        fPK.add(Box.createVerticalStrut(5));

        fPK.add(taoFieldKhoi("Triệu chứng (*):", txtTrieuChung));
        fPK.add(Box.createVerticalStrut(5));
        fPK.add(taoFieldKhoi("Chẩn đoán (*):", txtChanDoan));
        fPK.add(Box.createVerticalStrut(5));
        fPK.add(taoFieldKhoi("Phác đồ điều trị:", txtPhacDo));
        fPK.add(Box.createVerticalStrut(5));

        JPanel rowTkTt = new JPanel(new GridLayout(1, 2, 8, 0));
        rowTkTt.setOpaque(false);
        rowTkTt.setAlignmentX(LEFT_ALIGNMENT);
        rowTkTt.add(taoFieldKhoi("Tái khám (dd/MM/yyyy):", txtTaiKham));
        rowTkTt.add(taoFieldKhoi("Trạng thái:", cboTrangThaiPK));
        fPK.add(rowTkTt);
        fPK.add(Box.createVerticalStrut(3));
        chkTuTaoTaiKham = new JCheckBox("Tự động tạo Lịch hẹn tái khám (09:00)", true);
        chkTuTaoTaiKham.setOpaque(false);
        chkTuTaoTaiKham.setFont(XuatPhieuUtil.FONT_SMALL);
        chkTuTaoTaiKham.setForeground(XuatPhieuUtil.COLOR_PRIMARY_DARK);
        chkTuTaoTaiKham.setAlignmentX(LEFT_ALIGNMENT);
        fPK.add(chkTuTaoTaiKham);
        fPK.add(Box.createVerticalStrut(6));

        JButton btnTaoPK = XuatPhieuUtil.taoNut("Tạo phiếu", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaPK = XuatPhieuUtil.taoNut("Cập nhật", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaPK = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiPK = XuatPhieuUtil.taoNutVien("Mới");
        btnTaoPK.addActionListener(e -> luuPhieuKham(false));
        btnSuaPK.addActionListener(e -> luuPhieuKham(true));
        btnXoaPK.addActionListener(e -> xoaPhieuKham());
        btnMoiPK.addActionListener(e -> lamMoiFormPK());
        JPanel bPK = XuatPhieuUtil.taoHangNutDeu(2, 2, btnTaoPK, btnSuaPK, btnXoaPK, btnMoiPK);
        bPK.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        fPK.add(bPK);
        bodyPK.add(XuatPhieuUtil.taoPanelFormScroll(fPK, 360), BorderLayout.EAST);

        // Dưới: Chi tiết kê đơn
        JPanel bodyCT = new JPanel(new BorderLayout(8, 8));
        bodyCT.setBackground(Color.WHITE);
        bodyCT.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel topCT = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        topCT.setOpaque(false);
        cboDichVuPK = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboDichVuPK);
        cboDichVuPK.setPreferredSize(new Dimension(250, 32));
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        XuatPhieuUtil.lamDepSpinner(spnSoLuong);
        spnSoLuong.setPreferredSize(new Dimension(60, 32));
        txtLieuDung = XuatPhieuUtil.taoOInput(12, "Liều dùng / ghi chú...");
        JButton btnThemCT = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaCT = XuatPhieuUtil.taoNut("Cập nhật", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaCT = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        btnThemCT.addActionListener(e -> themChiTietDon());
        btnSuaCT.addActionListener(e -> capNhatChiTietDon());
        btnXoaCT.addActionListener(e -> xoaChiTietDon());

        topCT.add(new JLabel("DV / Thuốc:")); topCT.add(cboDichVuPK);
        topCT.add(new JLabel("SL:")); topCT.add(spnSoLuong);
        topCT.add(new JLabel("Liều:")); topCT.add(txtLieuDung);
        topCT.add(btnThemCT); topCT.add(btnSuaCT); topCT.add(btnXoaCT);
        bodyCT.add(topCT, BorderLayout.NORTH);

        modelCT = taoModel("Mã CT", "Tên dịch vụ / thuốc", "Loại", "SL", "ĐVT", "Đơn giá", "Thành tiền", "Liều dùng / Ghi chú");
        tblCT = taoBang(modelCT);
        XuatPhieuUtil.cauHinhCot(tblCT,
                new int[]{64, 210, 92, 54, 72, 112, 120, 220},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER,
                        SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.RIGHT, SwingConstants.LEFT},
                true);
        tblCT.getColumnModel().getColumn(2).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblCT.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCT.getSelectedRow() >= 0) {
                int r = tblCT.convertRowIndexToModel(tblCT.getSelectedRow());
                selMaCT = (Integer) modelCT.getValueAt(r, 0);
                Integer maDV = ctMaDVMap.get(selMaCT);
                if (maDV != null) chonComboTheoId(cboDichVuPK, maDV);
                spnSoLuong.setValue((Integer) modelCT.getValueAt(r, 3));
                txtLieuDung.setText(str(modelCT.getValueAt(r, 7)));
            }
        });
        bodyCT.add(taoScroll(tblCT), BorderLayout.CENTER);

        JPanel pTongStrip = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY_LIGHT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(new Color(153, 246, 228));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        pTongStrip.setOpaque(false);
        pTongStrip.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        lblTongChiPhiPK = new JLabel("Tổng chi phí phiếu khám: 0 đ");
        lblTongChiPhiPK.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTongChiPhiPK.setForeground(XuatPhieuUtil.COLOR_PRIMARY_DARK);
        pTongStrip.add(lblTongChiPhiPK, BorderLayout.EAST);
        JLabel lHintCT = new JLabel("Thuốc được tự động trừ/hoàn tồn kho theo giao dịch an toàn (ACID)");
        lHintCT.setFont(XuatPhieuUtil.FONT_SMALL);
        lHintCT.setForeground(XuatPhieuUtil.COLOR_MUTED);
        pTongStrip.add(lHintCT, BorderLayout.WEST);
        bodyCT.add(pTongStrip, BorderLayout.SOUTH);

        return bocSplit(
                XuatPhieuUtil.taoCard("1. Danh sách Phiếu khám bệnh", bodyPK),
                XuatPhieuUtil.taoCard("2. Chi tiết Dịch vụ & Kê đơn Thuốc", bodyCT),
                0.56);
    }

    /* ========================================================================
       6. PHÂN HỆ HÓA ĐƠN & THANH TOÁN
       ======================================================================== */
    private JPanel taoTabHoaDon() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(XuatPhieuUtil.COLOR_BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel bodyList = new JPanel(new BorderLayout(8, 10));
        bodyList.setBackground(Color.WHITE);
        bodyList.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        topLeft.setOpaque(false);
        txtTimHD = XuatPhieuUtil.taoOInput(13, "Tìm KH, thú cưng, mã HĐ...");
        cboLocTrangThaiHD = new JComboBox<>(new String[]{"Tất cả trạng thái", "Chưa thanh toán", "Đã thanh toán", "Đã hủy"});
        XuatPhieuUtil.lamDepCombo(cboLocTrangThaiHD);
        txtTimHD.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locHoaDon(); }
        });
        cboLocTrangThaiHD.addActionListener(e -> locHoaDon());
        topLeft.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        topLeft.add(txtTimHD);
        topLeft.add(cboLocTrangThaiHD);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        topRight.setOpaque(false);
        JButton btnInHD = XuatPhieuUtil.taoNut("Xem / In HĐ", XuatPhieuUtil.COLOR_ACCENT, "print");
        JButton btnCsvHD = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        btnInHD.addActionListener(e -> inHoaDon());
        btnCsvHD.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblHD, "DanhSach_HoaDon"));
        topRight.add(btnInHD);
        topRight.add(btnCsvHD);
        top.add(topLeft, BorderLayout.WEST);
        top.add(topRight, BorderLayout.EAST);
        bodyList.add(top, BorderLayout.NORTH);

        modelHD = taoModel("Mã HD", "Mã PK", "Ngày lập", "Khách hàng", "Thú cưng", "Tổng tiền", "Giảm giá", "Thành tiền", "PTTT", "Trạng thái", "Ghi chú");
        tblHD = taoBang(modelHD);
        sorterHD = new TableRowSorter<>(modelHD);
        tblHD.setRowSorter(sorterHD);
        XuatPhieuUtil.cauHinhCot(tblHD,
                new int[]{64, 64, 128, 155, 100, 110, 96, 114, 122, 136, 165},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT,
                        SwingConstants.RIGHT, SwingConstants.RIGHT, SwingConstants.RIGHT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT},
                true);
        tblHD.getColumnModel().getColumn(8).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblHD.getColumnModel().getColumn(9).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblHD.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHD.getSelectedRow() >= 0) {
                int r = tblHD.convertRowIndexToModel(tblHD.getSelectedRow());
                selMaHD = (Integer) modelHD.getValueAt(r, 0);
                String kh = str(modelHD.getValueAt(r, 3));
                String tc = str(modelHD.getValueAt(r, 4));
                String tongStr = str(modelHD.getValueAt(r, 5));
                String giamStr = str(modelHD.getValueAt(r, 6));
                String rawTong = tongStr.replaceAll("[^0-9]", "");
                selHdTongTien = rawTong.isEmpty() ? BigDecimal.ZERO : new BigDecimal(rawTong);

                lblHdInfo.setText("HĐ #" + selMaHD + " • " + kh + " (" + tc + ")");
                lblHdTong.setText(tongStr);
                txtGiamGiaHD.setText(giamStr.replaceAll("[^0-9]", ""));
                cboPtttHD.setSelectedItem(str(modelHD.getValueAt(r, 8)));
                cboTrangThaiHD.setSelectedItem(str(modelHD.getValueAt(r, 9)));
                txtGhiChuHD.setText(str(modelHD.getValueAt(r, 10)));
                capNhatTomTatHoaDon();
            }
        });
        bodyList.add(taoScroll(tblHD), BorderLayout.CENTER);

        // Panel phải: Khối Tạo HĐ + Thẻ Tóm tắt Thanh toán + Form cập nhật
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        cboPhieuKhamHD = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboPhieuKhamHD);
        JButton btnTaoHD = XuatPhieuUtil.taoNut("Tạo Hóa đơn từ Phiếu chọn", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        btnTaoHD.setAlignmentX(LEFT_ALIGNMENT);
        btnTaoHD.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnTaoHD.addActionListener(e -> taoHoaDonTuCombo());

        form.add(taoFieldKhoi("Phiếu khám chưa lập hóa đơn:", cboPhieuKhamHD));
        form.add(Box.createVerticalStrut(8));
        form.add(btnTaoHD);
        form.add(Box.createVerticalStrut(14));

        // Đường phân cách mảnh
        JPanel sep = new JPanel();
        sep.setBackground(XuatPhieuUtil.COLOR_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setPreferredSize(new Dimension(320, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        form.add(sep);
        form.add(Box.createVerticalStrut(14));

        // Thẻ tóm tắt số tiền thanh toán
        JPanel pPayCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY_LIGHT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(new Color(153, 246, 228));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        pPayCard.setOpaque(false);
        pPayCard.setAlignmentX(LEFT_ALIGNMENT);
        pPayCard.setLayout(new BoxLayout(pPayCard, BoxLayout.Y_AXIS));
        pPayCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblHdInfo = new JLabel("Chọn 1 hóa đơn trên bảng để thanh toán");
        lblHdInfo.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lblHdInfo.setForeground(XuatPhieuUtil.COLOR_PRIMARY_DARK);
        lblHdInfo.setAlignmentX(LEFT_ALIGNMENT);

        lblHdTong = new JLabel("0 đ");
        lblHdGiam = new JLabel("0 đ");
        lblHdCanThu = new JLabel("0 đ");
        lblHdCanThu.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHdCanThu.setForeground(XuatPhieuUtil.COLOR_PRIMARY);

        pPayCard.add(lblHdInfo);
        pPayCard.add(Box.createVerticalStrut(6));
        pPayCard.add(taoDongTomTat("Tổng cộng:", lblHdTong));
        pPayCard.add(Box.createVerticalStrut(2));
        pPayCard.add(taoDongTomTat("Giảm giá:", lblHdGiam));
        pPayCard.add(Box.createVerticalStrut(4));
        pPayCard.add(taoDongTomTat("Cần thanh toán:", lblHdCanThu));
        pPayCard.add(Box.createVerticalStrut(4));
        lblHdTienThoi = new JLabel("0 đ");
        lblHdTienThoi.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lblHdTienThoi.setForeground(XuatPhieuUtil.COLOR_SUCCESS);
        pPayCard.add(taoDongTomTat("Tiền thối lại:", lblHdTienThoi));
        form.add(pPayCard);
        form.add(Box.createVerticalStrut(10));

        txtGiamGiaHD = XuatPhieuUtil.taoOInput(10, "0");
        txtGiamGiaHD.setText("0");
        txtGiamGiaHD.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { capNhatTomTatHoaDon(); }
        });
        txtKhachDuaHD = XuatPhieuUtil.taoOInput(10, "Khách đưa...");
        txtKhachDuaHD.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { capNhatTomTatHoaDon(); }
        });
        JPanel rowGiamDua = new JPanel(new GridLayout(1, 2, 8, 0));
        rowGiamDua.setOpaque(false);
        rowGiamDua.setAlignmentX(LEFT_ALIGNMENT);
        rowGiamDua.add(taoFieldKhoi("Giảm giá (VNĐ):", txtGiamGiaHD));
        rowGiamDua.add(taoFieldKhoi("Khách đưa (VNĐ):", txtKhachDuaHD));

        cboPtttHD = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "Thẻ"});
        XuatPhieuUtil.lamDepCombo(cboPtttHD);
        cboTrangThaiHD = new JComboBox<>(new String[]{"Chưa thanh toán", "Đã thanh toán", "Đã hủy"});
        XuatPhieuUtil.lamDepCombo(cboTrangThaiHD);
        txtGhiChuHD = XuatPhieuUtil.taoOInput(15, "Ghi chú thanh toán...");

        form.add(rowGiamDua);
        form.add(Box.createVerticalStrut(6));
        form.add(taoFieldKhoi("Phương thức thanh toán:", cboPtttHD));
        form.add(Box.createVerticalStrut(6));
        form.add(taoFieldKhoi("Trạng thái hóa đơn:", cboTrangThaiHD));
        form.add(Box.createVerticalStrut(6));
        form.add(taoFieldKhoi("Ghi chú:", txtGhiChuHD));
        form.add(Box.createVerticalStrut(10));

        JButton btnThanhToan = XuatPhieuUtil.taoNut("Xác nhận Đã thanh toán", XuatPhieuUtil.COLOR_SUCCESS, "check");
        btnThanhToan.setAlignmentX(LEFT_ALIGNMENT);
        btnThanhToan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnThanhToan.addActionListener(e -> capNhatHoaDon(true));

        btnQrHD = XuatPhieuUtil.taoNutSoft("Mã QR CK", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_PRIMARY_LIGHT, "invoice");
        btnQrHD.setToolTipText("Hiển thị mã QR chuyển khoản theo đúng số tiền hóa đơn");
        btnQrHD.addActionListener(e -> moDialogQRThanhToan());
        JButton btnLuuHD = XuatPhieuUtil.taoNut("Lưu thay đổi", XuatPhieuUtil.COLOR_ACCENT, "edit");
        btnLuuHD.addActionListener(e -> capNhatHoaDon(false));

        JPanel pHdSubBtns = XuatPhieuUtil.taoHangNutDeu(1, 2, btnQrHD, btnLuuHD);
        pHdSubBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        form.add(btnThanhToan);
        form.add(Box.createVerticalStrut(6));
        form.add(pHdSubBtns);

        root.add(XuatPhieuUtil.taoCard("Danh sách Hóa đơn", bodyList), BorderLayout.CENTER);
        root.add(XuatPhieuUtil.taoCard("Lập & Thanh toán Hóa đơn", XuatPhieuUtil.taoPanelFormScroll(form, 365)), BorderLayout.EAST);
        return root;
    }

    private JPanel taoDongTomTat(String label, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(XuatPhieuUtil.FONT_SMALL);
        l.setForeground(XuatPhieuUtil.COLOR_MUTED);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(l, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private void capNhatTomTatHoaDon() {
        BigDecimal giam = BigDecimal.ZERO;
        try {
            String raw = txtGiamGiaHD.getText().trim().replace(".", "").replace(",", "");
            if (!raw.isEmpty()) giam = new BigDecimal(raw);
        } catch (Exception ignored) {
        }
        BigDecimal canThu = selHdTongTien.subtract(giam).max(BigDecimal.ZERO);
        lblHdGiam.setText(XuatPhieuUtil.formatTien(giam));
        lblHdCanThu.setText(XuatPhieuUtil.formatTien(canThu));
        if (lblHdTienThoi != null && txtKhachDuaHD != null) {
            String rawDua = txtKhachDuaHD.getText().trim();
            BigDecimal khachDua = null;
            if (!rawDua.isEmpty()) {
                try { khachDua = XuatPhieuUtil.parseTien(rawDua); } catch (Exception ignored) { }
            }
            if (khachDua == null) {
                lblHdTienThoi.setForeground(XuatPhieuUtil.COLOR_MUTED);
                lblHdTienThoi.setText("—");
            } else {
                BigDecimal diff = khachDua.subtract(canThu);
                if (diff.compareTo(BigDecimal.ZERO) < 0) {
                    lblHdTienThoi.setForeground(XuatPhieuUtil.COLOR_DANGER);
                    lblHdTienThoi.setText("Thiếu " + XuatPhieuUtil.formatTien(diff.abs()));
                } else {
                    lblHdTienThoi.setForeground(XuatPhieuUtil.COLOR_SUCCESS);
                    lblHdTienThoi.setText(XuatPhieuUtil.formatTien(diff));
                }
            }
        }
    }

    /* ========================================================================
       BỘ LỌC TÌM KIẾM NHANH & LUỒNG CHUYỂN TIẾP NGHIỆP VỤ
       ======================================================================== */
    private void locBacSi() {
        String kw = txtTimBS.getText().trim();
        sorterBS.setRowFilter(kw.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
    }

    private void locDichVu() {
        String kw = txtTimDV.getText().trim();
        String loai = str(cboLocLoaiDV.getSelectedItem());
        String tt = str(cboLocTrangThaiDV.getSelectedItem());
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (!kw.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
        if (!"Tất cả loại".equals(loai)) filters.add(RowFilter.regexFilter("^" + Pattern.quote(loai) + "$", 2));
        if (!"Tất cả trạng thái".equals(tt)) filters.add(RowFilter.regexFilter("^" + Pattern.quote(tt) + "$", 7));
        sorterDV.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void locLichHen() {
        String kw = txtTimLH.getText().trim();
        String tt = str(cboLocTrangThaiLH.getSelectedItem());
        String ngay = cboLocNgayLH == null ? "Mọi ngày" : str(cboLocNgayLH.getSelectedItem());
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (!kw.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
        if (!"Tất cả trạng thái".equals(tt)) filters.add(RowFilter.regexFilter("^" + Pattern.quote(tt) + "$", 7));
        if (!"Mọi ngày".equals(ngay)) {
            LocalDate today = LocalDate.now();
            filters.add(new RowFilter<Object, Object>() {
                @Override
                public boolean include(Entry<? extends Object, ? extends Object> entry) {
                    String tgStr = str(entry.getValue(5));
                    if (tgStr.isEmpty()) return false;
                    try {
                        LocalDateTime dt = LocalDateTime.parse(tgStr, FMT_DT);
                        LocalDate d = dt.toLocalDate();
                        String st = str(entry.getValue(7));
                        return switch (ngay) {
                            case "Hôm nay" -> d.equals(today);
                            case "7 ngày tới" -> !d.isBefore(today) && !d.isAfter(today.plusDays(7));
                            case "Quá hạn" -> dt.isBefore(LocalDateTime.now()) && ("Chờ khám".equals(st) || "Đang khám".equals(st));
                            default -> true;
                        };
                    } catch (Exception ex) {
                        return false;
                    }
                }
            });
        }
        sorterLH.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void locPhieuKham() {
        String kw = txtTimPK.getText().trim();
        String tt = str(cboLocTrangThaiPK.getSelectedItem());
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (!kw.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
        if (!"Tất cả trạng thái".equals(tt)) filters.add(RowFilter.regexFilter("^" + Pattern.quote(tt) + "$", 11));
        sorterPK.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void locHoaDon() {
        String kw = txtTimHD.getText().trim();
        String tt = str(cboLocTrangThaiHD.getSelectedItem());
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (!kw.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
        if (!"Tất cả trạng thái".equals(tt)) filters.add(RowFilter.regexFilter("^" + Pattern.quote(tt) + "$", 9));
        sorterHD.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void lapPhieuKhamTuLichHen() {
        int viewRow = tblLH.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lịch hẹn trong bảng để lập phiếu khám.");
            return;
        }
        int r = tblLH.convertRowIndexToModel(viewRow);
        int maLH = (Integer) modelLH.getValueAt(r, 0);
        int maTC = (Integer) modelLH.getValueAt(r, 1);
        Integer maBS = lhMaBSMap.get(maLH);
        String tenBS = str(modelLH.getValueAt(r, 4));
        String lyDo = str(modelLH.getValueAt(r, 6));
        String trangThaiLH = str(modelLH.getValueAt(r, 7));

        if ("Đã hủy".equals(trangThaiLH)) {
            JOptionPane.showMessageDialog(this, "Lịch hẹn #" + maLH + " đã hủy, không thể lập phiếu khám.",
                    "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer existingMaPK = null;
        BigDecimal currentCanNang = null;
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT MaPK FROM dbo.PhieuKham WHERE MaLH = ?")) {
                ps.setInt(1, maLH);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) existingMaPK = rs.getInt(1);
                }
            }
            if (existingMaPK == null) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT CanNang FROM dbo.ThuCung WHERE MaTC = ?")) {
                    ps.setInt(1, maTC);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) currentCanNang = rs.getBigDecimal(1);
                    }
                }
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi kiểm tra lịch hẹn", ex);
            return;
        }

        if (existingMaPK != null) {
            JOptionPane.showMessageDialog(this,
                    "Lịch hẹn #" + maLH + " đã được lập Phiếu khám #" + existingMaPK + ".\nHệ thống sẽ mở lại phiếu khám đó.");
            chonTrang("phieukham");
            chonDongTheoId(tblPK, modelPK, existingMaPK);
            return;
        }

        chonTrang("phieukham");
        lamMoiFormPK();
        pendingMaLH = maLH;
        lblLienKetLH.setText("Lập từ Lịch hẹn #" + maLH + " (sẽ tự cập nhật trạng thái lịch)");
        chonHoacThemThuCung(cboThuCungPK, maTC, str(modelLH.getValueAt(r, 2)));
        if (maBS != null) {
            chonHoacThemBacSi(cboBacSiPK, maBS, tenBS);
        } else if (currentMaBS != null) {
            chonComboTheoId(cboBacSiPK, currentMaBS);
        }
        if (currentCanNang != null) {
            txtCanNangPK.setText(currentCanNang.toPlainString());
        }
        txtTrieuChung.setText(lyDo);
        txtTrieuChung.requestFocus();
    }

    private void lamMoiFormPK() {
        selMaPK = null;
        selMaCT = null;
        pendingMaLH = null;
        if (lblLienKetLH != null) lblLienKetLH.setText("Khám trực tiếp (chưa gắn lịch hẹn)");
        if (currentMaBS != null && cboBacSiPK != null) chonComboTheoId(cboBacSiPK, currentMaBS);
        txtCanNangPK.setText("");
        txtNhietDoPK.setText("");
        txtTrieuChung.setText("");
        txtChanDoan.setText("");
        txtPhacDo.setText("");
        txtTaiKham.setText("");
        cboTrangThaiPK.setSelectedIndex(0);
        tblPK.clearSelection();
        modelCT.setRowCount(0);
        ctMaDVMap.clear();
        lblTongChiPhiPK.setText("Tổng chi phí phiếu khám: 0 đ");
    }

    /* ========================================================================
       NẠP DỮ LIỆU TỪ SQL SERVER & BADGE SIDEBAR
       ======================================================================== */
    private void taiDuLieuNen() {
        taiKhachHang();
        taiThuCung();
        taiBacSi();
        taiDichVu();
        if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
        taiLichHen();
        if (modelPK != null) taiPhieuKham();
        if (modelHD != null) taiHoaDon();
    }

    private void capNhatBadgeSidebar() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM dbo.LichHen WHERE TrangThai IN (N'Chờ khám', N'Đang khám')) AS LichCho,
                    (SELECT COUNT(*) FROM dbo.vw_ThuocCanhBao) AS ThuocCanhBao,
                    (SELECT COUNT(*) FROM dbo.HoaDon WHERE TrangThai = N'Chưa thanh toán') AS HdChuaThu
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                SidebarItemButton bLich = navButtons.get("lichhen");
                if (bLich != null) bLich.setBadge(rs.getInt("LichCho"), new Color(37, 99, 235));
                SidebarItemButton bKho = navButtons.get("khothuoc");
                if (bKho != null) bKho.setBadge(rs.getInt("ThuocCanhBao"), new Color(217, 119, 6));
                SidebarItemButton bHd = navButtons.get("hoadon");
                if (bHd != null) bHd.setBadge(rs.getInt("HdChuaThu"), new Color(220, 38, 38));
            }
        } catch (SQLException ignored) {
        }
    }

    private void moHoSoThuCung() {
        if (selMaTC == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thú cưng trong bảng để xem hồ sơ sức khỏe.");
            return;
        }
        new HoSoThuCungUI(this, selMaTC).setVisible(true);
    }

    private void taiKhachHang() {
        Integer prevId = selMaKH;
        String kw = txtTimKH == null ? "" : txtTimKH.getText().trim();
        String sql = "SELECT MaKH, HoTen, SoDienThoai, Email, DiaChi FROM dbo.KhachHang WHERE (? = '' OR HoTen LIKE ? OR SoDienThoai LIKE ?) ORDER BY MaKH DESC";
        String sqlAll = "SELECT MaKH, HoTen, SoDienThoai FROM dbo.KhachHang ORDER BY HoTen ASC";
        try (Connection conn = DBConnection.getConnection()) {
            selMaKH = null;
            modelKH.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, kw);
                ps.setNString(2, "%" + kw + "%");
                ps.setString(3, "%" + kw + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelKH.addRow(new Object[]{
                                rs.getInt("MaKH"), rs.getNString("HoTen"), rs.getString("SoDienThoai"),
                                str(rs.getString("Email")), str(rs.getNString("DiaChi"))
                        });
                    }
                }
            }
            cboChuNuoi.removeAllItems();
            try (PreparedStatement ps = conn.prepareStatement(sqlAll); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("MaKH");
                    cboChuNuoi.addItem(new ComboItem(id, id + " - " + rs.getNString("HoTen") + " (" + rs.getString("SoDienThoai") + ")"));
                }
            }
            chonDongTheoId(tblKH, modelKH, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Khách hàng", ex);
        }
    }

    private void taiThuCung() {
        Integer prevId = selMaTC;
        String kw = txtTimTC == null ? "" : txtTimTC.getText().trim();
        String sql = """
                SELECT tc.MaTC, tc.MaKH, kh.HoTen AS ChuNuoi, tc.TenTC, tc.Loai, tc.Giong,
                       tc.GioiTinh, tc.NgaySinh, tc.CanNang, tc.MauLong, tc.GhiChu
                FROM dbo.ThuCung tc INNER JOIN dbo.KhachHang kh ON tc.MaKH = kh.MaKH
                WHERE (? = '' OR tc.TenTC LIKE ? OR tc.Loai LIKE ? OR kh.HoTen LIKE ?)
                ORDER BY tc.MaTC DESC
                """;
        String sqlAll = """
                SELECT tc.MaTC, tc.TenTC, tc.Loai, kh.HoTen AS ChuNuoi
                FROM dbo.ThuCung tc INNER JOIN dbo.KhachHang kh ON tc.MaKH = kh.MaKH
                ORDER BY tc.TenTC ASC, tc.MaTC DESC
                """;
        try (Connection conn = DBConnection.getConnection()) {
            selMaTC = null;
            modelTC.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, kw);
                ps.setNString(2, "%" + kw + "%");
                ps.setNString(3, "%" + kw + "%");
                ps.setNString(4, "%" + kw + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date ns = rs.getDate("NgaySinh");
                        modelTC.addRow(new Object[]{
                                rs.getInt("MaTC"), rs.getInt("MaKH"), rs.getNString("ChuNuoi"),
                                rs.getNString("TenTC"), rs.getNString("Loai"), str(rs.getNString("Giong")),
                                rs.getNString("GioiTinh"), ns == null ? "" : FMT_DATE.format(ns.toLocalDate()),
                                rs.getBigDecimal("CanNang") == null ? "" : rs.getBigDecimal("CanNang"),
                                str(rs.getNString("MauLong")), str(rs.getNString("GhiChu"))
                        });
                    }
                }
            }
            if (cboThuCungLH != null) cboThuCungLH.removeAllItems();
            if (cboThuCungPK != null) cboThuCungPK.removeAllItems();
            try (PreparedStatement ps = conn.prepareStatement(sqlAll); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("MaTC");
                    ComboItem item = new ComboItem(id, "#" + id + " " + rs.getNString("TenTC")
                            + " (" + rs.getNString("Loai") + ") - " + rs.getNString("ChuNuoi"));
                    if (cboThuCungLH != null) cboThuCungLH.addItem(item);
                    if (cboThuCungPK != null) cboThuCungPK.addItem(item);
                }
            }
            chonDongTheoId(tblTC, modelTC, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Thú cưng", ex);
        }
    }

    private void taiBacSi() {
        Integer prevId = selMaBS;
        String sql = "SELECT MaBS, HoTen, ChuyenKhoa, SoDienThoai, Email, TrangThai FROM dbo.BacSi ORDER BY MaBS ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaBS = null;
            if (modelBS != null) modelBS.setRowCount(0);
            if (cboBacSiLH != null) cboBacSiLH.removeAllItems();
            if (cboBacSiPK != null) cboBacSiPK.removeAllItems();
            while (rs.next()) {
                int id = rs.getInt("MaBS");
                String ten = rs.getNString("HoTen");
                String ck = rs.getNString("ChuyenKhoa");
                String tt = rs.getNString("TrangThai");
                if (modelBS != null) {
                    modelBS.addRow(new Object[]{id, ten, ck, rs.getString("SoDienThoai"), str(rs.getString("Email")), tt});
                }
                if ("Đang làm việc".equals(tt)) {
                    ComboItem item = new ComboItem(id, id + " - " + ten);
                    if (cboBacSiLH != null) cboBacSiLH.addItem(item);
                    if (cboBacSiPK != null) cboBacSiPK.addItem(item);
                }
            }
            if (currentMaBS != null) {
                if (cboBacSiLH != null) chonComboTheoId(cboBacSiLH, currentMaBS);
                if (cboBacSiPK != null) chonComboTheoId(cboBacSiPK, currentMaBS);
            }
            if (tblBS != null && modelBS != null) chonDongTheoId(tblBS, modelBS, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Bác sĩ", ex);
        }
    }

    private void taiDichVu() {
        Integer prevId = selMaDV;
        String sql = "SELECT MaDV, TenDV, Loai, DonViTinh, DonGia, SoLuongTon, HanSuDung, TrangThai, MoTa FROM dbo.DichVuThuoc ORDER BY TrangThai DESC, Loai, TenDV";
        LocalDate today = LocalDate.now();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaDV = null;
            if (modelDV != null) modelDV.setRowCount(0);
            if (cboDichVuPK != null) cboDichVuPK.removeAllItems();
            while (rs.next()) {
                int id = rs.getInt("MaDV");
                String ten = rs.getNString("TenDV");
                String loai = rs.getNString("Loai");
                String dvt = rs.getNString("DonViTinh");
                BigDecimal gia = rs.getBigDecimal("DonGia");
                int tonVal = rs.getInt("SoLuongTon");
                Integer ton = rs.wasNull() ? null : tonVal;
                Date hsd = rs.getDate("HanSuDung");
                boolean active = rs.getBoolean("TrangThai");

                if (modelDV != null) {
                    modelDV.addRow(new Object[]{
                            id, ten, loai, dvt, XuatPhieuUtil.formatTien(gia),
                            ton == null ? "—" : ton,
                            hsd == null ? "—" : FMT_DATE.format(hsd.toLocalDate()),
                            active ? "Đang kinh doanh" : "Ngừng kinh doanh",
                            str(rs.getNString("MoTa"))
                    });
                }
                if (active && cboDichVuPK != null) {
                    boolean hetHan = "Thuốc".equals(loai) && hsd != null && hsd.toLocalDate().isBefore(today);
                    boolean sapHetHan = "Thuốc".equals(loai) && hsd != null && !hetHan && !hsd.toLocalDate().isAfter(today.plusDays(30));
                    String statusTag = "";
                    if (hetHan) {
                        statusTag = " [HẾT HẠN]";
                    } else if (ton != null) {
                        String hsdTag = hsd != null ? (" • HSD: " + hsd.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM"))) : "";
                        statusTag = (ton == 0 ? " [Hết tồn]" : " (Tồn: " + ton + hsdTag + ")")
                                + (sapHetHan ? " [Sắp hết hạn]" : "");
                    }
                    cboDichVuPK.addItem(new ComboItem(id, "[" + loai + "] " + ten + " - " + XuatPhieuUtil.formatTien(gia) + statusTag));
                }
            }
            if (tblDV != null && modelDV != null) {
                if (sorterDV != null) locDichVu();
                chonDongTheoId(tblDV, modelDV, prevId);
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Dịch vụ/Thuốc", ex);
        }
    }

    private void taiLichHen() {
        Integer prevId = selMaLH;
        String sql = """
                SELECT lh.MaLH, lh.MaTC, lh.MaBS, tc.TenTC, kh.HoTen AS ChuNuoi, ISNULL(bs.HoTen, N'Chưa phân công') AS BacSi,
                       lh.ThoiGianHen, lh.LyDoKham, lh.TrangThai, lh.GhiChu
                FROM dbo.LichHen lh
                INNER JOIN dbo.ThuCung tc ON lh.MaTC = tc.MaTC
                INNER JOIN dbo.KhachHang kh ON tc.MaKH = kh.MaKH
                LEFT JOIN dbo.BacSi bs ON lh.MaBS = bs.MaBS
                ORDER BY lh.ThoiGianHen DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaLH = null;
            modelLH.setRowCount(0);
            lhMaBSMap.clear();
            while (rs.next()) {
                int maLH = rs.getInt("MaLH");
                int maBS = rs.getInt("MaBS");
                if (!rs.wasNull()) lhMaBSMap.put(maLH, maBS);
                Timestamp ts = rs.getTimestamp("ThoiGianHen");
                modelLH.addRow(new Object[]{
                        maLH, rs.getInt("MaTC"), rs.getNString("TenTC"), rs.getNString("ChuNuoi"),
                        rs.getNString("BacSi"), ts == null ? "" : FMT_DT.format(ts.toLocalDateTime()),
                        rs.getNString("LyDoKham"), rs.getNString("TrangThai"), str(rs.getNString("GhiChu"))
                });
            }
            if (sorterLH != null) locLichHen();
            chonDongTheoId(tblLH, modelLH, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Lịch hẹn", ex);
        }
    }

    private void taiPhieuKham() {
        Integer prevId = selMaPK;
        String sql = """
                SELECT pk.MaPK, pk.MaTC, pk.MaBS, pk.MaLH, pk.NgayKham, tc.TenTC, kh.HoTen AS ChuNuoi, bs.HoTen AS BacSi,
                       pk.CanNangLucKham, pk.NhietDo, pk.TrieuChung, pk.ChanDoan, pk.PhacDoDieuTri, pk.NgayTaiKham, pk.TrangThai
                FROM dbo.PhieuKham pk
                INNER JOIN dbo.ThuCung tc ON pk.MaTC = tc.MaTC
                INNER JOIN dbo.KhachHang kh ON tc.MaKH = kh.MaKH
                INNER JOIN dbo.BacSi bs ON pk.MaBS = bs.MaBS
                ORDER BY pk.NgayKham DESC, pk.MaPK DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaPK = null;
            modelPK.setRowCount(0);
            pkRefs.clear();
            while (rs.next()) {
                int maPK = rs.getInt("MaPK");
                int maLH = rs.getInt("MaLH");
                pkRefs.put(maPK, new int[]{rs.getInt("MaTC"), rs.getInt("MaBS"), rs.wasNull() ? 0 : maLH});
                Timestamp nk = rs.getTimestamp("NgayKham");
                Date tk = rs.getDate("NgayTaiKham");
                BigDecimal cn = rs.getBigDecimal("CanNangLucKham");
                BigDecimal nd = rs.getBigDecimal("NhietDo");
                modelPK.addRow(new Object[]{
                        maPK, nk == null ? "" : FMT_DT.format(nk.toLocalDateTime()),
                        rs.getNString("TenTC"), rs.getNString("ChuNuoi"), rs.getNString("BacSi"),
                        cn == null ? "" : cn.toPlainString(),
                        nd == null ? "" : nd.toPlainString(),
                        rs.getNString("TrieuChung"), rs.getNString("ChanDoan"), str(rs.getNString("PhacDoDieuTri")),
                        tk == null ? "" : FMT_DATE.format(tk.toLocalDate()), rs.getNString("TrangThai")
                });
            }
            if (sorterPK != null) locPhieuKham();
            chonDongTheoId(tblPK, modelPK, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Phiếu khám", ex);
        }
    }

    private void taiChiTietPhieuKham(int maPK) {
        String sql = """
                SELECT ct.MaCT, ct.MaDV, dv.TenDV, dv.Loai, ct.SoLuong, dv.DonViTinh, ct.DonGia, ct.ThanhTien, ct.LieuDungGhiChu
                FROM dbo.ChiTietPhieuKham ct
                INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV = dv.MaDV
                WHERE ct.MaPK = ? ORDER BY ct.MaCT ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPK);
            selMaCT = null;
            modelCT.setRowCount(0);
            ctMaDVMap.clear();
            BigDecimal tong = BigDecimal.ZERO;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maCT = rs.getInt("MaCT");
                    ctMaDVMap.put(maCT, rs.getInt("MaDV"));
                    BigDecimal tt = rs.getBigDecimal("ThanhTien");
                    if (tt != null) tong = tong.add(tt);
                    modelCT.addRow(new Object[]{
                            maCT, rs.getNString("TenDV"), rs.getNString("Loai"),
                            rs.getInt("SoLuong"), rs.getNString("DonViTinh"),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("DonGia")),
                            XuatPhieuUtil.formatTien(tt), str(rs.getNString("LieuDungGhiChu"))
                    });
                }
            }
            lblTongChiPhiPK.setText("Tổng chi phí Phiếu khám #" + maPK + ": " + XuatPhieuUtil.formatTien(tong));
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Chi tiết phiếu khám", ex);
        }
    }

    private void taiHoaDon() {
        Integer prevId = selMaHD;
        String sqlPk = """
                SELECT pk.MaPK, tc.TenTC, kh.HoTen AS ChuNuoi
                FROM dbo.PhieuKham pk
                INNER JOIN dbo.ThuCung tc ON pk.MaTC = tc.MaTC
                INNER JOIN dbo.KhachHang kh ON tc.MaKH = kh.MaKH
                LEFT JOIN dbo.HoaDon hd ON pk.MaPK = hd.MaPK
                WHERE hd.MaHD IS NULL ORDER BY pk.MaPK DESC
                """;
        String sqlHd = """
                SELECT hd.MaHD, hd.MaPK, hd.NgayLap, kh.HoTen AS KhachHang, tc.TenTC,
                       hd.TongTien, hd.GiamGia, hd.ThanhToan, hd.PhuongThucTT, hd.TrangThai, hd.GhiChu
                FROM dbo.HoaDon hd
                INNER JOIN dbo.PhieuKham pk ON hd.MaPK = pk.MaPK
                INNER JOIN dbo.ThuCung tc ON pk.MaTC = tc.MaTC
                INNER JOIN dbo.KhachHang kh ON hd.MaKH = kh.MaKH
                ORDER BY hd.NgayLap DESC, hd.MaHD DESC
                """;
        try (Connection conn = DBConnection.getConnection()) {
            selMaHD = null;
            cboPhieuKhamHD.removeAllItems();
            try (PreparedStatement ps = conn.prepareStatement(sqlPk); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("MaPK");
                    cboPhieuKhamHD.addItem(new ComboItem(id, "PK#" + id + " - " + rs.getNString("TenTC") + " (" + rs.getNString("ChuNuoi") + ")"));
                }
            }
            modelHD.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(sqlHd); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp nl = rs.getTimestamp("NgayLap");
                    modelHD.addRow(new Object[]{
                            rs.getInt("MaHD"), rs.getInt("MaPK"),
                            nl == null ? "" : FMT_DT.format(nl.toLocalDateTime()),
                            rs.getNString("KhachHang"), rs.getNString("TenTC"),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("TongTien")),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("GiamGia")),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("ThanhToan")),
                            rs.getNString("PhuongThucTT"), rs.getNString("TrangThai"), str(rs.getNString("GhiChu"))
                    });
                }
            }
            if (sorterHD != null) locHoaDon();
            chonDongTheoId(tblHD, modelHD, prevId);
            if (selMaHD == null) {
                selHdTongTien = BigDecimal.ZERO;
                lblHdInfo.setText("Chọn 1 hóa đơn trên bảng để thanh toán");
                lblHdTong.setText("0 đ");
                txtGiamGiaHD.setText("0");
                txtGhiChuHD.setText("");
                capNhatTomTatHoaDon();
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Hóa đơn", ex);
        }
    }

    /* ========================================================================
       XỬ LÝ LƯU / CẬP NHẬT / XÓA / IN PHIẾU
       ======================================================================== */
    private void luuKhachHang(boolean isUpdate) {
        String ten = txtTenKH.getText().trim();
        String sdt = txtSdtKH.getText().trim();
        String email = txtEmailKH.getText().trim();
        if (ten.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Họ tên và Số ĐT.");
            return;
        }
        if (!XuatPhieuUtil.hopLeSoDienThoai(sdt)) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ (cần 9-15 chữ số).");
            return;
        }
        if (!XuatPhieuUtil.hopLeEmail(email)) {
            JOptionPane.showMessageDialog(this, "Địa chỉ Email không đúng định dạng.");
            return;
        }
        if (isUpdate && selMaKH == null) { JOptionPane.showMessageDialog(this, "Hãy chọn khách hàng cần sửa."); return; }
        String sql = isUpdate
                ? "UPDATE dbo.KhachHang SET HoTen=?, SoDienThoai=?, Email=?, DiaChi=? WHERE MaKH=?"
                : "INSERT INTO dbo.KhachHang (HoTen, SoDienThoai, Email, DiaChi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            String sqlDup = isUpdate
                    ? "SELECT TOP 1 HoTen FROM dbo.KhachHang WHERE SoDienThoai = ? AND MaKH <> ?"
                    : "SELECT TOP 1 HoTen FROM dbo.KhachHang WHERE SoDienThoai = ?";
            try (PreparedStatement psDup = conn.prepareStatement(sqlDup)) {
                psDup.setString(1, sdt);
                if (isUpdate) psDup.setInt(2, selMaKH);
                try (ResultSet rsDup = psDup.executeQuery()) {
                    if (rsDup.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Số điện thoại " + sdt + " đã được đăng ký cho khách hàng \"" + rsDup.getNString(1) + "\".",
                                "Trùng số điện thoại", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, ten);
                ps.setString(2, sdt);
                ps.setString(3, nullIfEmpty(email));
                ps.setNString(4, nullIfEmpty(txtDiaChiKH.getText()));
                if (isUpdate) ps.setInt(5, selMaKH);
                ps.executeUpdate();
                taiKhachHang();
                taiThuCung();
                JOptionPane.showMessageDialog(this, "Lưu khách hàng thành công!");
            }
        } catch (SQLException ex) {
            baoLoi("Không lưu được khách hàng (kiểm tra trùng SĐT)", ex);
        }
    }

    private void luuThuCung(boolean isUpdate) {
        ComboItem chu = (ComboItem) cboChuNuoi.getSelectedItem();
        if (chu == null || txtTenTC.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Chủ nuôi và nhập Tên thú cưng.");
            return;
        }
        if (isUpdate && selMaTC == null) { JOptionPane.showMessageDialog(this, "Hãy chọn thú cưng cần sửa."); return; }
        LocalDate ns = null;
        if (!txtNgaySinh.getText().trim().isEmpty()) {
            try { ns = LocalDate.parse(txtNgaySinh.getText().trim(), FMT_DATE); }
            catch (Exception e) { JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng định dạng dd/MM/yyyy."); return; }
            if (ns.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không được lớn hơn ngày hiện tại.");
                return;
            }
        }
        BigDecimal cn = null;
        if (!txtCanNang.getText().trim().isEmpty()) {
            try {
                cn = new BigDecimal(txtCanNang.getText().trim().replace(",", "."));
                if (cn.compareTo(BigDecimal.ZERO) <= 0 || cn.compareTo(new BigDecimal("999.99")) > 0) throw new NumberFormatException();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Cân nặng phải nằm trong khoảng 0.01 - 999.99 kg (vd: 4.5).");
                return;
            }
        }
        String sql = isUpdate
                ? "UPDATE dbo.ThuCung SET MaKH=?, TenTC=?, Loai=?, Giong=?, GioiTinh=?, NgaySinh=?, CanNang=?, MauLong=?, GhiChu=? WHERE MaTC=?"
                : "INSERT INTO dbo.ThuCung (MaKH, TenTC, Loai, Giong, GioiTinh, NgaySinh, CanNang, MauLong, GhiChu) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chu.id());
            ps.setNString(2, txtTenTC.getText().trim());
            ps.setNString(3, str(cboLoaiTC.getSelectedItem()));
            ps.setNString(4, nullIfEmpty(txtGiong.getText()));
            ps.setNString(5, str(cboGioiTinhTC.getSelectedItem()));
            if (ns == null) ps.setNull(6, Types.DATE); else ps.setDate(6, Date.valueOf(ns));
            if (cn == null) ps.setNull(7, Types.DECIMAL); else ps.setBigDecimal(7, cn);
            ps.setNString(8, nullIfEmpty(txtMauLong.getText()));
            ps.setNString(9, nullIfEmpty(txtGhiChuTC.getText()));
            if (isUpdate) ps.setInt(10, selMaTC);
            ps.executeUpdate();
            taiThuCung();
            JOptionPane.showMessageDialog(this, "Lưu thú cưng thành công!");
        } catch (SQLException ex) {
            baoLoi("Lỗi lưu thú cưng", ex);
        }
    }

    private void luuBacSi(boolean isUpdate) {
        String ten = txtTenBS.getText().trim();
        String ck = txtChuyenKhoa.getText().trim();
        String sdt = txtSdtBS.getText().trim();
        String email = txtEmailBS.getText().trim();
        if (ten.isEmpty() || ck.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập đủ Họ tên, Chuyên khoa và Số ĐT bác sĩ.");
            return;
        }
        if (!XuatPhieuUtil.hopLeSoDienThoai(sdt)) {
            JOptionPane.showMessageDialog(this, "Số điện thoại bác sĩ không hợp lệ.");
            return;
        }
        if (!XuatPhieuUtil.hopLeEmail(email)) {
            JOptionPane.showMessageDialog(this, "Địa chỉ Email không đúng định dạng.");
            return;
        }
        if (isUpdate && selMaBS == null) { JOptionPane.showMessageDialog(this, "Hãy chọn bác sĩ cần sửa."); return; }
        String sql = isUpdate
                ? "UPDATE dbo.BacSi SET HoTen=?, ChuyenKhoa=?, SoDienThoai=?, Email=?, TrangThai=? WHERE MaBS=?"
                : "INSERT INTO dbo.BacSi (HoTen, ChuyenKhoa, SoDienThoai, Email, TrangThai) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, ten);
            ps.setNString(2, ck);
            ps.setString(3, sdt);
            ps.setString(4, nullIfEmpty(email));
            ps.setNString(5, str(cboTrangThaiBS.getSelectedItem()));
            if (isUpdate) ps.setInt(6, selMaBS);
            ps.executeUpdate();
            taiBacSi();
            JOptionPane.showMessageDialog(this, "Lưu bác sĩ thành công!");
        } catch (SQLException ex) {
            baoLoi("Lỗi lưu bác sĩ (kiểm tra trùng SĐT)", ex);
        }
    }

    private void luuDichVu(boolean isUpdate) {
        String loai = str(cboLoaiDV.getSelectedItem());
        if (txtTenDV.getText().trim().isEmpty() || txtDvtDV.getText().trim().isEmpty() || txtDonGiaDV.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập đủ Tên, Đơn vị tính và Đơn giá.");
            return;
        }
        if (isUpdate && selMaDV == null) { JOptionPane.showMessageDialog(this, "Hãy chọn dịch vụ/thuốc cần sửa."); return; }
        BigDecimal gia;
        Integer ton = null;
        LocalDate hsd = null;
        try {
            gia = XuatPhieuUtil.parseTien(txtDonGiaDV.getText());
            if (gia.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
            if ("Thuốc".equals(loai)) {
                ton = Integer.parseInt(txtTonKhoDV.getText().trim().isEmpty() ? "0" : txtTonKhoDV.getText().trim());
                if (ton < 0) throw new NumberFormatException();
                if (!txtHsdDV.getText().trim().isEmpty()) {
                    hsd = LocalDate.parse(txtHsdDV.getText().trim(), FMT_DATE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Đơn giá / Tồn kho phải là số không âm hợp lệ.");
            return;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hạn sử dụng phải theo dạng dd/MM/yyyy.");
            return;
        }
        boolean active = !"Ngừng kinh doanh".equals(cboTrangThaiDV.getSelectedItem());
        String sql = isUpdate
                ? "UPDATE dbo.DichVuThuoc SET TenDV=?, Loai=?, DonViTinh=?, DonGia=?, SoLuongTon=?, HanSuDung=?, TrangThai=?, MoTa=? WHERE MaDV=?"
                : "INSERT INTO dbo.DichVuThuoc (TenDV, Loai, DonViTinh, DonGia, SoLuongTon, HanSuDung, TrangThai, MoTa) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, txtTenDV.getText().trim());
            ps.setNString(2, loai);
            ps.setNString(3, txtDvtDV.getText().trim());
            ps.setBigDecimal(4, gia);
            if (ton == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, ton);
            if (hsd == null) ps.setNull(6, Types.DATE); else ps.setDate(6, Date.valueOf(hsd));
            ps.setBoolean(7, active);
            ps.setNString(8, nullIfEmpty(txtMoTaDV.getText()));
            if (isUpdate) ps.setInt(9, selMaDV);
            ps.executeUpdate();
            taiDichVu();
            if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
            capNhatBadgeSidebar();
            JOptionPane.showMessageDialog(this, "Lưu dịch vụ/thuốc thành công!");
        } catch (SQLException ex) {
            baoLoi("Lỗi lưu dịch vụ/thuốc (kiểm tra trùng tên cùng loại)", ex);
        }
    }

    private void xoaHoacAnDichVu() {
        if (selMaDV == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn dịch vụ/thuốc cần xóa.");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            int usedCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM dbo.ChiTietPhieuKham WHERE MaDV=?) + (SELECT COUNT(*) FROM dbo.PhieuNhapThuoc WHERE MaDV=?)")) {
                ps.setInt(1, selMaDV);
                ps.setInt(2, selMaDV);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) usedCount = rs.getInt(1);
                }
            }
            if (usedCount > 0) {
                int ans = JOptionPane.showConfirmDialog(this,
                        "Mục \"" + txtTenDV.getText().trim() + "\" đã phát sinh giao dịch nên không thể xóa vĩnh viễn.\n"
                                + "Bạn có muốn chuyển sang trạng thái 'Ngừng kinh doanh' (ẩn khỏi kê đơn & cảnh báo)?",
                        "Chuyển sang Ngừng kinh doanh?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (ans != JOptionPane.YES_OPTION) return;
                try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET TrangThai = 0 WHERE MaDV = ?")) {
                    ps.setInt(1, selMaDV);
                    ps.executeUpdate();
                }
            } else {
                if (JOptionPane.showConfirmDialog(this,
                        "Xác nhận xóa vĩnh viễn \"" + txtTenDV.getText().trim() + "\" (Mã #" + selMaDV + ")?",
                        "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.DichVuThuoc WHERE MaDV = ?")) {
                    ps.setInt(1, selMaDV);
                    ps.executeUpdate();
                }
                selMaDV = null;
            }
            taiDichVu();
            if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
            capNhatBadgeSidebar();
        } catch (SQLException ex) {
            baoLoi("Lỗi xóa / ngừng kinh doanh dịch vụ", ex);
        }
    }

    private void luuLichHen(boolean isUpdate) {
        ComboItem tc = (ComboItem) cboThuCungLH.getSelectedItem();
        ComboItem bs = (ComboItem) cboBacSiLH.getSelectedItem();
        if (tc == null || txtLyDoLH.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Thú cưng và nhập Lý do khám.");
            return;
        }
        if (isUpdate && selMaLH == null) { JOptionPane.showMessageDialog(this, "Hãy chọn lịch hẹn cần sửa."); return; }
        LocalDateTime tg;
        try { tg = LocalDateTime.parse(txtThoiGianLH.getText().trim(), FMT_DT); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, "Thời gian phải theo dạng dd/MM/yyyy HH:mm"); return; }

        if (!isUpdate && tg.isBefore(LocalDateTime.now().minusMinutes(5))) {
            int ans = JOptionPane.showConfirmDialog(this,
                    "Thời gian hẹn (" + FMT_DT.format(tg) + ") đã ở trong quá khứ.\nBạn vẫn muốn đặt lịch hẹn này chứ?",
                    "Cảnh báo thời gian hẹn", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ans != JOptionPane.YES_OPTION) return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Kiểm tra trùng lịch bác sĩ trong khoảng +/- 30 phút
            if (bs != null && !"Đã hủy".equals(cboTrangThaiLH.getSelectedItem())) {
                String sqlDup = """
                        SELECT TOP 1 MaLH, ThoiGianHen FROM dbo.LichHen
                        WHERE MaBS = ? AND TrangThai IN (N'Chờ khám', N'Đang khám')
                          AND ABS(DATEDIFF(MINUTE, ThoiGianHen, ?)) < 30
                          AND (? IS NULL OR MaLH <> ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlDup)) {
                    ps.setInt(1, bs.id());
                    ps.setTimestamp(2, Timestamp.valueOf(tg));
                    if (isUpdate) {
                        ps.setInt(3, selMaLH);
                        ps.setInt(4, selMaLH);
                    } else {
                        ps.setNull(3, Types.INTEGER);
                        ps.setNull(4, Types.INTEGER);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int ans = JOptionPane.showConfirmDialog(this,
                                    "Bác sĩ đã có Lịch hẹn #" + rs.getInt("MaLH") + " vào lúc "
                                            + FMT_DT.format(rs.getTimestamp("ThoiGianHen").toLocalDateTime())
                                            + " (cách nhau dưới 30 phút).\nBạn vẫn muốn lưu lịch này?",
                                    "Cảnh báo trùng lịch bác sĩ", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                            if (ans != JOptionPane.YES_OPTION) return;
                        }
                    }
                }
            }

            String sql = isUpdate
                    ? "UPDATE dbo.LichHen SET MaTC=?, MaBS=?, ThoiGianHen=?, LyDoKham=?, TrangThai=?, GhiChu=? WHERE MaLH=?"
                    : "INSERT INTO dbo.LichHen (MaTC, MaBS, ThoiGianHen, LyDoKham, TrangThai, GhiChu) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, tc.id());
                if (bs == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, bs.id());
                ps.setTimestamp(3, Timestamp.valueOf(tg));
                ps.setNString(4, txtLyDoLH.getText().trim());
                ps.setNString(5, str(cboTrangThaiLH.getSelectedItem()));
                ps.setNString(6, nullIfEmpty(txtGhiChuLH.getText()));
                if (isUpdate) ps.setInt(7, selMaLH);
                ps.executeUpdate();
            }
            taiLichHen();
            capNhatBadgeSidebar();
            JOptionPane.showMessageDialog(this, "Lưu lịch hẹn thành công!");
        } catch (SQLException ex) {
            baoLoi("Lỗi lưu lịch hẹn", ex);
        }
    }

    private void luuPhieuKham(boolean isUpdate) {
        ComboItem tc = (ComboItem) cboThuCungPK.getSelectedItem();
        ComboItem bs = (ComboItem) cboBacSiPK.getSelectedItem();
        if (tc == null || bs == null || txtTrieuChung.getText().trim().isEmpty() || txtChanDoan.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ Thú cưng, Bác sĩ, Triệu chứng và Chẩn đoán.");
            return;
        }
        if (isUpdate && selMaPK == null) { JOptionPane.showMessageDialog(this, "Hãy chọn phiếu khám cần cập nhật."); return; }

        BigDecimal cn = null;
        if (!txtCanNangPK.getText().trim().isEmpty()) {
            try {
                cn = new BigDecimal(txtCanNangPK.getText().trim().replace(",", "."));
                if (cn.compareTo(BigDecimal.ZERO) <= 0 || cn.compareTo(new BigDecimal("999.99")) > 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Cân nặng phải nằm trong khoảng 0.01 - 999.99 kg (vd: 4.5).");
                return;
            }
        }
        BigDecimal nd = null;
        if (!txtNhietDoPK.getText().trim().isEmpty()) {
            try {
                nd = new BigDecimal(txtNhietDoPK.getText().trim().replace(",", "."));
                if (nd.doubleValue() < 30.0 || nd.doubleValue() > 45.0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Nhiệt độ phải nằm trong khoảng 30.0 - 45.0 °C (vd: 38.5).");
                return;
            }
        }
        LocalDate tk = null;
        if (!txtTaiKham.getText().trim().isEmpty()) {
            try { tk = LocalDate.parse(txtTaiKham.getText().trim(), FMT_DATE); }
            catch (Exception e) { JOptionPane.showMessageDialog(this, "Ngày tái khám phải theo dạng dd/MM/yyyy"); return; }
            if (!isUpdate && tk.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Ngày tái khám không thể nhỏ hơn ngày hôm nay.");
                return;
            }
        }

        String trangThaiPK = str(cboTrangThaiPK.getSelectedItem());
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int savedMaPK = isUpdate ? selMaPK : -1;
                Integer oldMaTC = null;
                if (isUpdate) {
                    try (PreparedStatement psOldTC = conn.prepareStatement("SELECT MaTC FROM dbo.PhieuKham WHERE MaPK = ?")) {
                        psOldTC.setInt(1, selMaPK);
                        try (ResultSet rsOld = psOldTC.executeQuery()) {
                            if (rsOld.next()) oldMaTC = rsOld.getInt(1);
                        }
                    }
                    if (oldMaTC != null && oldMaTC != tc.id()) {
                        if (laHoaDonDaThanhToan(conn, selMaPK)) {
                            throw new SQLException("Phiếu khám này đã thanh toán hóa đơn, không thể đổi sang thú cưng khác.");
                        }
                        try (PreparedStatement psUpdHdKh = conn.prepareStatement(
                                "UPDATE hd SET hd.MaKH = tc.MaKH FROM dbo.HoaDon hd INNER JOIN dbo.ThuCung tc ON tc.MaTC = ? WHERE hd.MaPK = ?")) {
                            psUpdHdKh.setInt(1, tc.id());
                            psUpdHdKh.setInt(2, selMaPK);
                            psUpdHdKh.executeUpdate();
                        }
                    }
                    String sqlUpd = "UPDATE dbo.PhieuKham SET MaTC=?, MaBS=?, CanNangLucKham=?, NhietDo=?, TrieuChung=?, ChanDoan=?, PhacDoDieuTri=?, NgayTaiKham=?, TrangThai=? WHERE MaPK=?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                        ps.setInt(1, tc.id());
                        ps.setInt(2, bs.id());
                        if (cn == null) ps.setNull(3, Types.DECIMAL); else ps.setBigDecimal(3, cn);
                        if (nd == null) ps.setNull(4, Types.DECIMAL); else ps.setBigDecimal(4, nd);
                        ps.setNString(5, txtTrieuChung.getText().trim());
                        ps.setNString(6, txtChanDoan.getText().trim());
                        ps.setNString(7, nullIfEmpty(txtPhacDo.getText()));
                        if (tk == null) ps.setNull(8, Types.DATE); else ps.setDate(8, Date.valueOf(tk));
                        ps.setNString(9, trangThaiPK);
                        ps.setInt(10, selMaPK);
                        ps.executeUpdate();
                    }
                    // Đồng bộ trạng thái Lịch hẹn liên kết nếu có
                    if ("Hoàn tất".equals(trangThaiPK)) {
                        try (PreparedStatement psLH = conn.prepareStatement(
                                "UPDATE lh SET lh.TrangThai = N'Hoàn thành' FROM dbo.LichHen lh INNER JOIN dbo.PhieuKham pk ON lh.MaLH = pk.MaLH WHERE pk.MaPK = ?")) {
                            psLH.setInt(1, selMaPK);
                            psLH.executeUpdate();
                        }
                    }
                } else {
                    String sqlIns = "INSERT INTO dbo.PhieuKham (MaLH, MaTC, MaBS, NgayKham, CanNangLucKham, NhietDo, TrieuChung, ChanDoan, PhacDoDieuTri, NgayTaiKham, TrangThai) VALUES (?,?,?,SYSDATETIME(),?,?,?,?,?,?,?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                        if (pendingMaLH == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, pendingMaLH);
                        ps.setInt(2, tc.id());
                        ps.setInt(3, bs.id());
                        if (cn == null) ps.setNull(4, Types.DECIMAL); else ps.setBigDecimal(4, cn);
                        if (nd == null) ps.setNull(5, Types.DECIMAL); else ps.setBigDecimal(5, nd);
                        ps.setNString(6, txtTrieuChung.getText().trim());
                        ps.setNString(7, txtChanDoan.getText().trim());
                        ps.setNString(8, nullIfEmpty(txtPhacDo.getText()));
                        if (tk == null) ps.setNull(9, Types.DATE); else ps.setDate(9, Date.valueOf(tk));
                        ps.setNString(10, trangThaiPK);
                        ps.executeUpdate();
                        try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) savedMaPK = k.getInt(1); }
                    }
                    if (pendingMaLH != null) {
                        String ttLH = "Hoàn tất".equals(trangThaiPK) ? "Hoàn thành" : "Đang khám";
                        try (PreparedStatement psLH = conn.prepareStatement("UPDATE dbo.LichHen SET TrangThai = ? WHERE MaLH = ?")) {
                            psLH.setNString(1, ttLH);
                            psLH.setInt(2, pendingMaLH);
                            psLH.executeUpdate();
                        }
                    }
                }

                // Đồng bộ ThuCung.CanNang theo lần khám gần nhất (không ghi đè bởi phiếu khám cũ)
                dongBoCanNangThuCung(conn, tc.id());
                if (oldMaTC != null && oldMaTC != tc.id()) {
                    dongBoCanNangThuCung(conn, oldMaTC);
                }

                // Tự động tạo lịch hẹn tái khám lúc 09:00 nếu có ngày tái khám
                boolean taoLichTaiKham = false;
                if (tk != null && !tk.isBefore(LocalDate.now()) && chkTuTaoTaiKham != null && chkTuTaoTaiKham.isSelected()) {
                    String sqlCheckLH = """
                            SELECT COUNT(*) FROM dbo.LichHen
                            WHERE MaTC = ? AND CAST(ThoiGianHen AS DATE) = ? AND TrangThai IN (N'Chờ khám', N'Đang khám')
                            """;
                    int cntLH = 0;
                    try (PreparedStatement psChk = conn.prepareStatement(sqlCheckLH)) {
                        psChk.setInt(1, tc.id());
                        psChk.setDate(2, Date.valueOf(tk));
                        try (ResultSet rsChk = psChk.executeQuery()) { if (rsChk.next()) cntLH = rsChk.getInt(1); }
                    }
                    if (cntLH == 0) {
                        try (PreparedStatement psNewLH = conn.prepareStatement(
                                "INSERT INTO dbo.LichHen (MaTC, MaBS, ThoiGianHen, LyDoKham, TrangThai, GhiChu) VALUES (?,?,?, ?, N'Chờ khám', ?)")) {
                            psNewLH.setInt(1, tc.id());
                            psNewLH.setInt(2, bs.id());
                            psNewLH.setTimestamp(3, Timestamp.valueOf(tk.atTime(9, 0)));
                            psNewLH.setNString(4, "Tái khám: " + txtChanDoan.getText().trim());
                            psNewLH.setNString(5, "Tự động đặt từ Phiếu khám #" + savedMaPK);
                            psNewLH.executeUpdate();
                            taoLichTaiKham = true;
                        }
                    }
                }

                conn.commit();
                pendingMaLH = null;
                selMaPK = savedMaPK;
                taiPhieuKham();
                taiThuCung();
                taiLichHen();
                capNhatBadgeSidebar();
                JOptionPane.showMessageDialog(this, "Lưu phiếu khám #" + savedMaPK + " thành công!"
                        + (taoLichTaiKham ? ("\nĐã tự động tạo lịch hẹn tái khám ngày " + FMT_DATE.format(tk) + " lúc 09:00.") : ""));
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi lưu phiếu khám (kiểm tra lịch hẹn đã lập phiếu chưa)", ex);
        }
    }

    private void xoaPhieuKham() {
        if (selMaPK == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn phiếu khám cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa Phiếu khám #" + selMaPK + " và hoàn trả số lượng thuốc đã kê về kho?",
                "Xác nhận xóa phiếu khám", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCheck = conn.prepareStatement("SELECT MaHD FROM dbo.HoaDon WHERE MaPK = ?")) {
                    psCheck.setInt(1, selMaPK);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Phiếu khám này đã lập Hóa đơn #" + rs.getInt(1) + ", không thể xóa.");
                        }
                    }
                }

                // Hoàn tồn kho toàn bộ thuốc đã kê trong phiếu trước khi xóa
                try (PreparedStatement psGetThuoc = conn.prepareStatement(
                        "SELECT ct.MaDV, ct.SoLuong FROM dbo.ChiTietPhieuKham ct INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV = dv.MaDV WHERE ct.MaPK = ? AND dv.Loai = N'Thuốc'")) {
                    psGetThuoc.setInt(1, selMaPK);
                    try (ResultSet rs = psGetThuoc.executeQuery()) {
                        while (rs.next()) {
                            try (PreparedStatement psRest = conn.prepareStatement(
                                    "UPDATE dbo.DichVuThuoc SET SoLuongTon = ISNULL(SoLuongTon, 0) + ? WHERE MaDV = ?")) {
                                psRest.setInt(1, rs.getInt("SoLuong"));
                                psRest.setInt(2, rs.getInt("MaDV"));
                                psRest.executeUpdate();
                            }
                        }
                    }
                }

                Integer linkedMaLH = null;
                Integer linkedMaTC = null;
                try (PreparedStatement psLH = conn.prepareStatement("SELECT MaLH, MaTC FROM dbo.PhieuKham WHERE MaPK = ?")) {
                    psLH.setInt(1, selMaPK);
                    try (ResultSet rs = psLH.executeQuery()) {
                        if (rs.next()) {
                            int v = rs.getInt(1);
                            if (!rs.wasNull()) linkedMaLH = v;
                            int tcVal = rs.getInt(2);
                            if (!rs.wasNull()) linkedMaTC = tcVal;
                        }
                    }
                }

                try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM dbo.PhieuKham WHERE MaPK = ?")) {
                    psDel.setInt(1, selMaPK);
                    psDel.executeUpdate();
                }

                if (linkedMaTC != null) {
                    dongBoCanNangThuCung(conn, linkedMaTC);
                }

                if (linkedMaLH != null) {
                    try (PreparedStatement psRev = conn.prepareStatement("UPDATE dbo.LichHen SET TrangThai = N'Chờ khám' WHERE MaLH = ?")) {
                        psRev.setInt(1, linkedMaLH);
                        psRev.executeUpdate();
                    }
                }

                conn.commit();
                lamMoiFormPK();
                taiPhieuKham();
                taiThuCung();
                taiDichVu();
                if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
                taiLichHen();
                capNhatBadgeSidebar();
                JOptionPane.showMessageDialog(this, "Đã xóa phiếu khám và hoàn lại tồn kho thuốc.");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Không thể xóa phiếu khám", ex);
        }
    }

    private void themChiTietDon() {
        if (selMaPK == null) { JOptionPane.showMessageDialog(this, "Hãy chọn một phiếu khám ở bảng trên trước."); return; }
        ComboItem dv = (ComboItem) cboDichVuPK.getSelectedItem();
        if (dv == null) return;
        int sl = (Integer) spnSoLuong.getValue();

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (laHoaDonDaThanhToan(conn, selMaPK)) {
                    throw new SQLException("Phiếu khám #" + selMaPK + " đã được thanh toán hóa đơn, không thể chỉnh sửa đơn thuốc.");
                }
                String tenDV, loai;
                BigDecimal gia;
                Integer ton;
                Date hsd;
                boolean active;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT TenDV, Loai, DonGia, SoLuongTon, HanSuDung, TrangThai FROM dbo.DichVuThuoc WHERE MaDV = ?")) {
                    ps.setInt(1, dv.id());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Không tìm thấy dịch vụ/thuốc.");
                        tenDV = rs.getNString("TenDV");
                        loai = rs.getNString("Loai");
                        gia = rs.getBigDecimal("DonGia");
                        int t = rs.getInt("SoLuongTon");
                        ton = rs.wasNull() ? null : t;
                        hsd = rs.getDate("HanSuDung");
                        active = rs.getBoolean("TrangThai");
                    }
                }
                if (!active) {
                    throw new SQLException("\"" + tenDV + "\" đã ngừng kinh doanh, không thể kê đơn.");
                }
                if ("Thuốc".equalsIgnoreCase(loai)) {
                    if (!xacNhanHanSuDungThuoc(hsd, tenDV)) {
                        conn.rollback();
                        return;
                    }
                    if (ton == null || ton < sl) {
                        throw new SQLException("Tồn kho thuốc \"" + tenDV + "\" không đủ (còn " + (ton == null ? 0 : ton) + ").");
                    }
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET SoLuongTon = SoLuongTon - ? WHERE MaDV = ?")) {
                        ps.setInt(1, sl); ps.setInt(2, dv.id()); ps.executeUpdate();
                    }
                }
                Integer maCTCu = null;
                try (PreparedStatement ps = conn.prepareStatement("SELECT MaCT FROM dbo.ChiTietPhieuKham WHERE MaPK=? AND MaDV=?")) {
                    ps.setInt(1, selMaPK); ps.setInt(2, dv.id());
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) maCTCu = rs.getInt(1); }
                }
                if (maCTCu != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE dbo.ChiTietPhieuKham SET SoLuong = SoLuong + ?, LieuDungGhiChu = COALESCE(?, LieuDungGhiChu) WHERE MaCT=?")) {
                        ps.setInt(1, sl); ps.setNString(2, nullIfEmpty(txtLieuDung.getText())); ps.setInt(3, maCTCu); ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO dbo.ChiTietPhieuKham (MaPK, MaDV, SoLuong, DonGia, LieuDungGhiChu) VALUES (?,?,?,?,?)")) {
                        ps.setInt(1, selMaPK); ps.setInt(2, dv.id()); ps.setInt(3, sl); ps.setBigDecimal(4, gia); ps.setNString(5, nullIfEmpty(txtLieuDung.getText()));
                        ps.executeUpdate();
                    }
                }
                dongBoHoaDonNeuCo(conn, selMaPK);
                conn.commit();
                txtLieuDung.setText("");
                spnSoLuong.setValue(1);
                taiChiTietPhieuKham(selMaPK);
                taiDichVu();
                if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
                capNhatBadgeSidebar();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Không thể thêm vào đơn", ex);
        }
    }

    private void capNhatChiTietDon() {
        if (selMaPK == null || selMaCT == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng chi tiết ở bảng dưới để cập nhật.");
            return;
        }
        int newSl = (Integer) spnSoLuong.getValue();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (laHoaDonDaThanhToan(conn, selMaPK)) {
                    throw new SQLException("Phiếu khám #" + selMaPK + " đã được thanh toán hóa đơn, không thể chỉnh sửa đơn thuốc.");
                }
                int maDV, oldSl;
                String loai, tenDV;
                Integer ton;
                Date hsd;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT ct.MaDV, ct.SoLuong, dv.Loai, dv.TenDV, dv.SoLuongTon, dv.HanSuDung FROM dbo.ChiTietPhieuKham ct INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV = dv.MaDV WHERE ct.MaCT = ?")) {
                    ps.setInt(1, selMaCT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { conn.rollback(); return; }
                        maDV = rs.getInt("MaDV");
                        oldSl = rs.getInt("SoLuong");
                        loai = rs.getNString("Loai");
                        tenDV = rs.getNString("TenDV");
                        int t = rs.getInt("SoLuongTon");
                        ton = rs.wasNull() ? null : t;
                        hsd = rs.getDate("HanSuDung");
                    }
                }
                int diff = newSl - oldSl;
                if ("Thuốc".equalsIgnoreCase(loai) && diff != 0) {
                    if (diff > 0) {
                        if (!xacNhanHanSuDungThuoc(hsd, tenDV)) {
                            conn.rollback();
                            return;
                        }
                        if (ton == null || ton < diff) {
                            throw new SQLException("Tồn kho không đủ để tăng thêm " + diff + " (còn " + (ton == null ? 0 : ton) + ").");
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET SoLuongTon = SoLuongTon - ? WHERE MaDV = ?")) {
                        ps.setInt(1, diff);
                        ps.setInt(2, maDV);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.ChiTietPhieuKham SET SoLuong = ?, LieuDungGhiChu = ? WHERE MaCT = ?")) {
                    ps.setInt(1, newSl);
                    ps.setNString(2, nullIfEmpty(txtLieuDung.getText()));
                    ps.setInt(3, selMaCT);
                    ps.executeUpdate();
                }
                dongBoHoaDonNeuCo(conn, selMaPK);
                conn.commit();
                taiChiTietPhieuKham(selMaPK);
                taiDichVu();
                if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
                capNhatBadgeSidebar();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi cập nhật dòng chi tiết", ex);
        }
    }

    private void xoaChiTietDon() {
        int viewRow = tblCT.getSelectedRow();
        if (viewRow < 0 || selMaPK == null) { JOptionPane.showMessageDialog(this, "Chọn dòng chi tiết cần xóa."); return; }
        int r = tblCT.convertRowIndexToModel(viewRow);
        int maCT = (Integer) modelCT.getValueAt(r, 0);
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (laHoaDonDaThanhToan(conn, selMaPK)) {
                    throw new SQLException("Phiếu khám #" + selMaPK + " đã được thanh toán hóa đơn, không thể xóa dịch vụ/thuốc.");
                }
                int maDV, sl; String loai;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT ct.MaDV, ct.SoLuong, dv.Loai FROM dbo.ChiTietPhieuKham ct INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV=dv.MaDV WHERE ct.MaCT=?")) {
                    ps.setInt(1, maCT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { conn.rollback(); return; }
                        maDV = rs.getInt(1); sl = rs.getInt(2); loai = rs.getNString(3);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.ChiTietPhieuKham WHERE MaCT=?")) {
                    ps.setInt(1, maCT); ps.executeUpdate();
                }
                if ("Thuốc".equalsIgnoreCase(loai)) {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET SoLuongTon = SoLuongTon + ? WHERE MaDV=?")) {
                        ps.setInt(1, sl); ps.setInt(2, maDV); ps.executeUpdate();
                    }
                }
                dongBoHoaDonNeuCo(conn, selMaPK);
                conn.commit();
                txtLieuDung.setText("");
                spnSoLuong.setValue(1);
                taiChiTietPhieuKham(selMaPK);
                taiDichVu();
                if (khoThuocPanel != null) khoThuocPanel.taiDuLieu();
                capNhatBadgeSidebar();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi xóa chi tiết đơn", ex);
        }
    }

    private void lapHoaDonNhanhTuPhieuKham() {
        if (selMaPK == null) { JOptionPane.showMessageDialog(this, "Hãy chọn một phiếu khám."); return; }
        taoHoaDonChoMaPK(selMaPK);
    }

    private void taoHoaDonTuCombo() {
        ComboItem pk = (ComboItem) cboPhieuKhamHD.getSelectedItem();
        if (pk == null) { JOptionPane.showMessageDialog(this, "Không có phiếu khám nào chưa lập hóa đơn."); return; }
        taoHoaDonChoMaPK(pk.id());
    }

    private void taoHoaDonChoMaPK(int maPK) {
        try (Connection conn = DBConnection.getConnection()) {
            int maKH;
            BigDecimal tong;
            int soDongCT;
            try (PreparedStatement ps = conn.prepareStatement("""
                    SELECT tc.MaKH,
                           (SELECT COUNT(*) FROM dbo.ChiTietPhieuKham WHERE MaPK = pk.MaPK) AS SoDong,
                           (SELECT ISNULL(SUM(ThanhTien), 0) FROM dbo.ChiTietPhieuKham WHERE MaPK = pk.MaPK) AS Tong
                    FROM dbo.PhieuKham pk INNER JOIN dbo.ThuCung tc ON pk.MaTC = tc.MaTC
                    WHERE pk.MaPK = ?
                    """)) {
                ps.setInt(1, maPK);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    maKH = rs.getInt("MaKH");
                    soDongCT = rs.getInt("SoDong");
                    tong = rs.getBigDecimal("Tong");
                }
            }
            if (soDongCT == 0) {
                JOptionPane.showMessageDialog(this,
                        "Phiếu khám #" + maPK + " chưa có dịch vụ hoặc thuốc nào.\nVui lòng kê ít nhất 1 mục trước khi lập hóa đơn.",
                        "Chưa thể lập hóa đơn", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int newId = -1;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO dbo.HoaDon (MaPK, MaKH, MaTK, NgayLap, TongTien, GiamGia, PhuongThucTT, TrangThai) VALUES (?,?,?,SYSDATETIME(),?,0,N'Tiền mặt',N'Chưa thanh toán')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, maPK); ps.setInt(2, maKH); ps.setInt(3, currentMaTK); ps.setBigDecimal(4, tong);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) newId = k.getInt(1); }
            }
            selMaHD = newId;
            if (modelHD != null) taiHoaDon();
            capNhatBadgeSidebar();
            JOptionPane.showMessageDialog(this, "Đã lập Hóa đơn #" + newId + " cho Phiếu khám #" + maPK + "!");
        } catch (SQLException ex) {
            baoLoi("Không tạo được hóa đơn (có thể phiếu này đã lập hóa đơn)", ex);
        }
    }

    private boolean capNhatHoaDon(boolean danhDauDaThanhToan) {
        if (selMaHD == null) { JOptionPane.showMessageDialog(this, "Hãy chọn hóa đơn cần cập nhật."); return false; }
        BigDecimal giam;
        try {
            String raw = txtGiamGiaHD.getText().trim().replace(".", "").replace(",", "");
            giam = new BigDecimal(raw.isEmpty() ? "0" : raw);
            if (giam.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giảm giá phải là số không âm.");
            return false;
        }
        String targetTT = danhDauDaThanhToan ? "Đã thanh toán" : str(cboTrangThaiHD.getSelectedItem());
        try (Connection conn = DBConnection.getConnection()) {
            BigDecimal tongTienDB = BigDecimal.ZERO;
            String curTT = "";
            BigDecimal curGiam = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement("SELECT TongTien, GiamGia, TrangThai FROM dbo.HoaDon WHERE MaHD = ?")) {
                ps.setInt(1, selMaHD);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    tongTienDB = rs.getBigDecimal("TongTien");
                    curGiam = rs.getBigDecimal("GiamGia");
                    curTT = rs.getNString("TrangThai");
                }
            }
            if (!"Đã thanh toán".equals(curTT)) {
                try (CallableStatement cs = conn.prepareCall("{call dbo.sp_CapNhatTongTienHoaDon(?)}")) {
                    cs.setInt(1, selMaHD); cs.execute();
                }
                try (PreparedStatement ps = conn.prepareStatement("SELECT TongTien FROM dbo.HoaDon WHERE MaHD = ?")) {
                    ps.setInt(1, selMaHD);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) tongTienDB = rs.getBigDecimal("TongTien");
                    }
                }
            }
            if ("Đã hủy".equals(curTT) && danhDauDaThanhToan) {
                JOptionPane.showMessageDialog(this,
                        "Hóa đơn #" + selMaHD + " hiện đang ở trạng thái 'Đã hủy'.\nNếu muốn thu tiền lại, hãy đổi Trạng thái về 'Chưa thanh toán' rồi lưu trước.",
                        "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ("Đã thanh toán".equals(curTT) && !"Đã thanh toán".equals(targetTT)) {
                JOptionPane.showMessageDialog(this,
                        "Hóa đơn đã thanh toán không được phép đổi sang trạng thái \"" + targetTT + "\".",
                        "Đã chốt thanh toán", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if ("Đã thanh toán".equals(curTT) && giam.compareTo(curGiam) != 0) {
                JOptionPane.showMessageDialog(this,
                        "Hóa đơn đã thanh toán không được phép thay đổi số tiền Giảm giá.",
                        "Đã chốt thanh toán", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            if (giam.compareTo(tongTienDB) > 0) {
                JOptionPane.showMessageDialog(this,
                        "Giảm giá (" + XuatPhieuUtil.formatTien(giam) + ") không được lớn hơn Tổng tiền ("
                                + XuatPhieuUtil.formatTien(tongTienDB) + ").",
                        "Giảm giá không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.HoaDon SET GiamGia=?, PhuongThucTT=?, TrangThai=?, GhiChu=? WHERE MaHD=?")) {
                ps.setBigDecimal(1, giam);
                ps.setNString(2, str(cboPtttHD.getSelectedItem()));
                ps.setNString(3, targetTT);
                ps.setNString(4, nullIfEmpty(txtGhiChuHD.getText()));
                ps.setInt(5, selMaHD);
                ps.executeUpdate();
            }
            taiHoaDon();
            bieuDoPanel.taiDuLieu();
            capNhatBadgeSidebar();
            JOptionPane.showMessageDialog(this, "Cập nhật Hóa đơn #" + selMaHD + " (" + targetTT + ") thành công!");
            return true;
        } catch (SQLException ex) {
            baoLoi("Lỗi cập nhật hóa đơn", ex);
            return false;
        }
    }

    private void inDonThuoc() {
        int viewRow = tblPK.getSelectedRow();
        if (viewRow < 0 || selMaPK == null) { JOptionPane.showMessageDialog(this, "Chọn phiếu khám cần in."); return; }
        int r = tblPK.convertRowIndexToModel(viewRow);
        StringBuilder rows = new StringBuilder();
        for (int i = 0; i < modelCT.getRowCount(); i++) {
            rows.append("<tr><td style='text-align:center'>").append(i + 1).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelCT.getValueAt(i, 1)))).append("</td>")
                    .append("<td style='text-align:center'>").append(modelCT.getValueAt(i, 3)).append(" ").append(XuatPhieuUtil.escapeHtml(str(modelCT.getValueAt(i, 4)))).append("</td>")
                    .append("<td style='text-align:right'>").append(XuatPhieuUtil.escapeHtml(str(modelCT.getValueAt(i, 6)))).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelCT.getValueAt(i, 7)))).append("</td></tr>");
        }
        String html = """
                <html><head><meta charset='UTF-8'><style>
                body{font-family:'Segoe UI',Arial;font-size:13px;margin:18px;}
                h2{color:#0f766e;text-align:center;}
                table{width:100%;border-collapse:collapse;margin-top:8px;}
                th{background:#0f766e;color:white;padding:6px;border:1px solid #ccc;}
                td{padding:6px;border:1px solid #ccc;}
                </style></head><body>
                <h2>PHIẾU KHÁM BỆNH &amp; ĐƠN THUỐC - PETCARE</h2>
                <p><b>Mã phiếu:</b> #""" + selMaPK + " | <b>Ngày khám:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 1))) + "</p>"
                + "<p><b>Thú cưng:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 2)))
                + " | <b>Chủ nuôi:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 3)))
                + " | <b>Bác sĩ:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 4))) + "</p>"
                + "<p><b>Cân nặng:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 5))) + " kg"
                + " | <b>Nhiệt độ:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 6))) + " °C</p>"
                + "<p><b>Triệu chứng:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 7))) + "<br>"
                + "<b>Chẩn đoán:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 8))) + "<br>"
                + "<b>Phác đồ:</b> " + XuatPhieuUtil.escapeHtml(str(modelPK.getValueAt(r, 9))) + "</p>"
                + "<table><tr><th>STT</th><th>Dịch vụ / Thuốc</th><th>SL</th><th>Thành tiền</th><th>Liều dùng</th></tr>"
                + rows + "</table>"
                + "<h3 style='text-align:right;color:#0f766e'>" + XuatPhieuUtil.escapeHtml(lblTongChiPhiPK.getText()) + "</h3>"
                + "</body></html>";
        XuatPhieuUtil.moXemTruocVaIn(this, "In Đơn thuốc #" + selMaPK, html, "DonThuoc_PK" + selMaPK);
    }

    private void inHoaDon() {
        int viewRow = tblHD.getSelectedRow();
        if (viewRow < 0 || selMaHD == null) { JOptionPane.showMessageDialog(this, "Chọn hóa đơn cần in."); return; }
        int r = tblHD.convertRowIndexToModel(viewRow);
        int maPK = (Integer) modelHD.getValueAt(r, 1);
        StringBuilder rows = new StringBuilder();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT dv.TenDV, ct.SoLuong, dv.DonViTinh, ct.DonGia, ct.ThanhTien FROM dbo.ChiTietPhieuKham ct INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV=dv.MaDV WHERE ct.MaPK=?")) {
            ps.setInt(1, maPK);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    rows.append("<tr><td style='text-align:center'>").append(idx++).append("</td>")
                            .append("<td>").append(XuatPhieuUtil.escapeHtml(rs.getNString("TenDV"))).append("</td>")
                            .append("<td style='text-align:center'>").append(rs.getInt("SoLuong")).append(" ").append(XuatPhieuUtil.escapeHtml(rs.getNString("DonViTinh"))).append("</td>")
                            .append("<td style='text-align:right'>").append(XuatPhieuUtil.formatTien(rs.getBigDecimal("DonGia"))).append("</td>")
                            .append("<td style='text-align:right'>").append(XuatPhieuUtil.formatTien(rs.getBigDecimal("ThanhTien"))).append("</td></tr>");
                }
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi đọc chi tiết hóa đơn", ex);
            return;
        }
        String html = """
                <html><head><meta charset='UTF-8'><style>
                body{font-family:'Segoe UI',Arial;font-size:13px;margin:18px;}
                h2{color:#0f766e;text-align:center;}
                table{width:100%;border-collapse:collapse;margin-top:8px;}
                th{background:#0f766e;color:white;padding:6px;border:1px solid #ccc;}
                td{padding:6px;border:1px solid #ccc;}
                </style></head><body>
                <h2>HÓA ĐƠN THANH TOÁN - PHÒNG KHÁM THÚ Y PETCARE</h2>
                <p><b>Số HĐ:</b> HD#""" + selMaHD + " (PK#" + maPK + ") | <b>Ngày lập:</b> " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 2))) + "</p>"
                + "<p><b>Khách hàng:</b> " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 3)))
                + " | <b>Thú cưng:</b> " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 4))) + "</p>"
                + "<p><b>Phương thức:</b> " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 8)))
                + " | <b>Trạng thái:</b> " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 9))) + "</p>"
                + "<table><tr><th>STT</th><th>Hạng mục</th><th>SL</th><th>Đơn giá</th><th>Thành tiền</th></tr>" + rows + "</table>"
                + "<p style='text-align:right'>Tổng tiền: <b>" + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 5))) + "</b><br>"
                + "Giảm giá: <b>" + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 6))) + "</b><br>"
                + "<span style='font-size:15px;color:#0f766e'><b>THÀNH TIỀN: " + XuatPhieuUtil.escapeHtml(str(modelHD.getValueAt(r, 7))) + "</b></span></p>"
                + "</body></html>";
        XuatPhieuUtil.moXemTruocVaIn(this, "In Hóa đơn HD#" + selMaHD, html, "HoaDon_HD" + selMaHD);
    }

    private void moQuanLyTaiKhoan() {
        JDialog dlg = new JDialog(this, "Quản lý Tài khoản Nhân sự (Admin)", JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(12, 12));
        dlg.getContentPane().setBackground(XuatPhieuUtil.COLOR_BG);

        DefaultTableModel mTK = taoModel("Mã TK", "Tên đăng nhập", "Họ tên hiển thị", "Vai trò", "Bác sĩ liên kết", "Trạng thái");
        JTable tTK = taoBang(mTK);
        XuatPhieuUtil.cauHinhCot(tTK,
                new int[]{62, 120, 175, 85, 165, 110},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER},
                true);
        tTK.getColumnModel().getColumn(5).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());

        JTextField txtUserTK = XuatPhieuUtil.taoOInput(15, "vd: bs_tuan");
        JTextField txtHoTenTK = XuatPhieuUtil.taoOInput(15, "Họ tên hiển thị...");
        JPasswordField txtPassTK = XuatPhieuUtil.taoOPassword(15, "Để trống nếu giữ MK cũ");
        JComboBox<String> cboRoleTK = new JComboBox<>(new String[]{"BacSi", "LeTan", "Admin"});
        XuatPhieuUtil.lamDepCombo(cboRoleTK);
        JComboBox<ComboItem> cboBsTK = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboBsTK);
        JCheckBox chkHoatDongTK = new JCheckBox("Đang hoạt động", true);
        chkHoatDongTK.setBackground(Color.WHITE);
        chkHoatDongTK.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);

        final Integer[] selTkId = {null};
        final Map<Integer, Integer> tkBsMap = new HashMap<>();

        Runnable loadTK = () -> {
            mTK.setRowCount(0);
            tkBsMap.clear();
            cboBsTK.removeAllItems();
            cboBsTK.addItem(new ComboItem(0, "— Không gắn bác sĩ —"));
            try (Connection conn = DBConnection.getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT MaBS, HoTen FROM dbo.BacSi ORDER BY MaBS ASC");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        cboBsTK.addItem(new ComboItem(rs.getInt("MaBS"), rs.getInt("MaBS") + " - " + rs.getNString("HoTen")));
                    }
                }
                String sql = """
                        SELECT tk.MaTK, tk.TenDangNhap, tk.HoTenHienThi, tk.VaiTro, tk.MaBS, bs.HoTen AS TenBS, tk.TrangThai
                        FROM dbo.TaiKhoan tk
                        LEFT JOIN dbo.BacSi bs ON tk.MaBS = bs.MaBS
                        ORDER BY tk.MaTK ASC
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt("MaTK");
                        int maBS = rs.getInt("MaBS");
                        if (!rs.wasNull()) tkBsMap.put(id, maBS);
                        String tenBS = rs.getNString("TenBS");
                        mTK.addRow(new Object[]{
                                id,
                                rs.getString("TenDangNhap"),
                                rs.getNString("HoTenHienThi"),
                                rs.getNString("VaiTro"),
                                tenBS == null ? "—" : tenBS,
                                rs.getBoolean("TrangThai") ? "Hoạt động" : "Đã khóa"
                        });
                    }
                }
            } catch (SQLException ex) {
                baoLoi("Lỗi tải danh sách tài khoản", ex);
            }
        };

        tTK.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tTK.getSelectedRow() >= 0) {
                int r = tTK.convertRowIndexToModel(tTK.getSelectedRow());
                selTkId[0] = (Integer) mTK.getValueAt(r, 0);
                txtUserTK.setText(str(mTK.getValueAt(r, 1)));
                txtUserTK.setEnabled(false);
                txtHoTenTK.setText(str(mTK.getValueAt(r, 2)));
                cboRoleTK.setSelectedItem(str(mTK.getValueAt(r, 3)));
                Integer maBS = tkBsMap.get(selTkId[0]);
                chonComboTheoId(cboBsTK, maBS == null ? 0 : maBS);
                chkHoatDongTK.setSelected("Hoạt động".equals(mTK.getValueAt(r, 5)));
                txtPassTK.setText("");
            }
        });

        cboRoleTK.addActionListener(e -> cboBsTK.setEnabled("BacSi".equals(cboRoleTK.getSelectedItem())));

        JPanel fTK = new JPanel();
        fTK.setBackground(Color.WHITE);
        fTK.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        fTK.setLayout(new BoxLayout(fTK, BoxLayout.Y_AXIS));
        fTK.add(taoFieldKhoi("Tên đăng nhập (*):", txtUserTK));
        fTK.add(Box.createVerticalStrut(6));
        fTK.add(taoFieldKhoi("Họ tên hiển thị (*):", txtHoTenTK));
        fTK.add(Box.createVerticalStrut(6));
        fTK.add(taoFieldKhoi("Mật khẩu (tối thiểu 4 ký tự):", txtPassTK));
        fTK.add(Box.createVerticalStrut(6));
        fTK.add(taoFieldKhoi("Vai trò (*):", cboRoleTK));
        fTK.add(Box.createVerticalStrut(6));
        fTK.add(taoFieldKhoi("Liên kết hồ sơ Bác sĩ:", cboBsTK));
        fTK.add(Box.createVerticalStrut(6));
        chkHoatDongTK.setAlignmentX(LEFT_ALIGNMENT);
        fTK.add(chkHoatDongTK);
        fTK.add(Box.createVerticalStrut(12));

        JButton btnThemTK = XuatPhieuUtil.taoNut("Tạo mới", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaTK = XuatPhieuUtil.taoNut("Cập nhật", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnMoiTK = XuatPhieuUtil.taoNutVien("Mới");
        JPanel pBtnTK = XuatPhieuUtil.taoHangNutDeu(1, 3, btnThemTK, btnSuaTK, btnMoiTK);
        pBtnTK.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        fTK.add(pBtnTK);

        btnMoiTK.addActionListener(e -> {
            selTkId[0] = null;
            tTK.clearSelection();
            txtUserTK.setText("");
            txtUserTK.setEnabled(true);
            txtHoTenTK.setText("");
            txtPassTK.setText("");
            cboRoleTK.setSelectedIndex(0);
            cboBsTK.setSelectedIndex(0);
            chkHoatDongTK.setSelected(true);
        });

        btnThemTK.addActionListener(e -> {
            String u = txtUserTK.getText().trim();
            String h = txtHoTenTK.getText().trim();
            String pw = new String(txtPassTK.getPassword());
            String role = str(cboRoleTK.getSelectedItem());
            ComboItem bsItem = (ComboItem) cboBsTK.getSelectedItem();
            if (u.isEmpty() || h.isEmpty() || pw.length() < 4) {
                JOptionPane.showMessageDialog(dlg, "Nhập Tên đăng nhập, Họ tên hiển thị và Mật khẩu tối thiểu 4 ký tự.");
                return;
            }
            String sql = "INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhauHash, HoTenHienThi, VaiTro, MaBS, TrangThai) VALUES (?,?,?,?,?,?)";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u);
                ps.setString(2, DBConnection.sha256(pw));
                ps.setNString(3, h);
                ps.setNString(4, role);
                if ("BacSi".equals(role) && bsItem != null && bsItem.id() > 0) ps.setInt(5, bsItem.id()); else ps.setNull(5, Types.INTEGER);
                ps.setBoolean(6, chkHoatDongTK.isSelected());
                ps.executeUpdate();
                loadTK.run();
                btnMoiTK.doClick();
                JOptionPane.showMessageDialog(dlg, "Tạo tài khoản \"" + u + "\" thành công!");
            } catch (SQLException ex) {
                baoLoi("Không tạo được tài khoản (kiểm tra trùng Tên đăng nhập hoặc Bác sĩ đã có TK)", ex);
            }
        });

        btnSuaTK.addActionListener(e -> {
            if (selTkId[0] == null) { JOptionPane.showMessageDialog(dlg, "Hãy chọn tài khoản cần cập nhật."); return; }
            if (selTkId[0] == currentMaTK && !chkHoatDongTK.isSelected()) {
                JOptionPane.showMessageDialog(dlg, "Không thể tự khóa tài khoản Admin đang đăng nhập!");
                chkHoatDongTK.setSelected(true);
                return;
            }
            String h = txtHoTenTK.getText().trim();
            String pw = new String(txtPassTK.getPassword());
            String role = str(cboRoleTK.getSelectedItem());
            if (selTkId[0] == currentMaTK && !"Admin".equals(role)) {
                JOptionPane.showMessageDialog(dlg, "Không thể tự hạ quyền Admin của tài khoản đang đăng nhập!");
                cboRoleTK.setSelectedItem("Admin");
                return;
            }
            ComboItem bsItem = (ComboItem) cboBsTK.getSelectedItem();
            if (h.isEmpty() || (!pw.isEmpty() && pw.length() < 4)) {
                JOptionPane.showMessageDialog(dlg, "Họ tên không được trống; mật khẩu mới (nếu đổi) tối thiểu 4 ký tự.");
                return;
            }
            try (Connection conn = DBConnection.getConnection()) {
                String sql = pw.isEmpty()
                        ? "UPDATE dbo.TaiKhoan SET HoTenHienThi=?, VaiTro=?, MaBS=?, TrangThai=? WHERE MaTK=?"
                        : "UPDATE dbo.TaiKhoan SET HoTenHienThi=?, VaiTro=?, MaBS=?, TrangThai=?, MatKhauHash=? WHERE MaTK=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setNString(1, h);
                    ps.setNString(2, role);
                    if ("BacSi".equals(role) && bsItem != null && bsItem.id() > 0) ps.setInt(3, bsItem.id()); else ps.setNull(3, Types.INTEGER);
                    ps.setBoolean(4, chkHoatDongTK.isSelected());
                    if (pw.isEmpty()) {
                        ps.setInt(5, selTkId[0]);
                    } else {
                        ps.setString(5, DBConnection.sha256(pw));
                        ps.setInt(6, selTkId[0]);
                    }
                    ps.executeUpdate();
                }
                loadTK.run();
                JOptionPane.showMessageDialog(dlg, "Cập nhật tài khoản thành công!");
            } catch (SQLException ex) {
                baoLoi("Lỗi cập nhật tài khoản", ex);
            }
        });

        loadTK.run();

        JPanel pMain = new JPanel(new BorderLayout(12, 0));
        pMain.setOpaque(false);
        pMain.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pMain.add(XuatPhieuUtil.taoCard("Danh sách Tài khoản", taoScroll(tTK)), BorderLayout.CENTER);
        pMain.add(XuatPhieuUtil.taoCard("Thông tin Tài khoản", XuatPhieuUtil.taoPanelFormScroll(fTK, 310)), BorderLayout.EAST);
        dlg.add(pMain, BorderLayout.CENTER);

        JPanel pFoot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        pFoot.setBackground(XuatPhieuUtil.COLOR_BG);
        JButton btnDong = XuatPhieuUtil.taoNutVien("Đóng", "clear");
        btnDong.addActionListener(e -> dlg.dispose());
        pFoot.add(btnDong);
        dlg.add(pFoot, BorderLayout.SOUTH);

        dlg.setPreferredSize(new Dimension(1020, 560));
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void doiMatKhau() {
        JPasswordField pOld = XuatPhieuUtil.taoOPassword(18, "Nhập mật khẩu cũ...");
        JPasswordField pNew = XuatPhieuUtil.taoOPassword(18, "Mật khẩu mới (tối thiểu 4 ký tự)");
        JPanel p = new JPanel(new GridLayout(4, 1, 4, 4));
        p.add(new JLabel("Mật khẩu hiện tại:"));
        p.add(pOld);
        p.add(new JLabel("Mật khẩu mới:"));
        p.add(pNew);
        if (JOptionPane.showConfirmDialog(this, p, "Đổi mật khẩu tài khoản", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String oldP = new String(pOld.getPassword()), newP = new String(pNew.getPassword());
        if (newP.length() < 4) { JOptionPane.showMessageDialog(this, "Mật khẩu mới tối thiểu 4 ký tự."); return; }
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT MatKhauHash FROM dbo.TaiKhoan WHERE MaTK=?")) {
                ps.setInt(1, currentMaTK);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !DBConnection.checkPassword(oldP, rs.getString(1))) {
                        JOptionPane.showMessageDialog(this, "Mật khẩu cũ không đúng!"); return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.TaiKhoan SET MatKhauHash=? WHERE MaTK=?")) {
                ps.setString(1, DBConnection.sha256(newP)); ps.setInt(2, currentMaTK); ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
        } catch (SQLException ex) {
            baoLoi("Lỗi đổi mật khẩu", ex);
        }
    }

    /* ========================================================================
       NÚT SIDEBAR TÙY BIẾN & HÀM TIỆN ÍCH
       ======================================================================== */
    private static class SidebarItemButton extends JButton {
        private final String iconName;
        private boolean active = false;
        private boolean hovered = false;
        private int badgeCount = 0;
        private Color badgeColor = XuatPhieuUtil.COLOR_WARNING;

        SidebarItemButton(String text, String iconName) {
            super(text);
            this.iconName = iconName;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(new Color(226, 232, 240));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(224, 40));
            setPreferredSize(new Dimension(224, 40));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 12));
            setIconTextGap(10);
            capNhatIcon();

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            capNhatIcon();
            repaint();
        }

        void setBadge(int count, Color color) {
            this.badgeCount = count;
            this.badgeColor = color;
            repaint();
        }

        private void capNhatIcon() {
            setIcon(XuatPhieuUtil.taoIcon(iconName, 16,
                    active ? XuatPhieuUtil.COLOR_SIDEBAR_ACCENT : new Color(180, 200, 198)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY);
                g2.fillRoundRect(0, 0, w, h, 9, 9);
                g2.setColor(XuatPhieuUtil.COLOR_SIDEBAR_ACCENT);
                g2.fillRoundRect(0, 8, 4, h - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(XuatPhieuUtil.COLOR_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, w, h, 9, 9);
            }
            g2.dispose();
            super.paintComponent(g);

            if (badgeCount > 0) {
                Graphics2D gb = (Graphics2D) g.create();
                gb.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gb.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                String s = badgeCount > 99 ? "99+" : String.valueOf(badgeCount);
                gb.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = gb.getFontMetrics();
                int pw = Math.max(20, fm.stringWidth(s) + 12);
                int ph = 18;
                int px = w - pw - 8;
                int py = (h - ph) / 2;
                gb.setColor(active ? new Color(255, 255, 255, 48) : badgeColor);
                gb.fillRoundRect(px, py, pw, ph, 12, 12);
                gb.setColor(Color.WHITE);
                gb.drawString(s, px + (pw - fm.stringWidth(s)) / 2, py + (ph - fm.getHeight()) / 2 + fm.getAscent());
                gb.dispose();
            }
        }
    }

    private JPanel taoFieldKhoi(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JLabel lbl = new JLabel(label);
        lbl.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lbl.setForeground(XuatPhieuUtil.COLOR_TEXT);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private String layChuCaiDau(String hoTen) {
        if (hoTen == null || hoTen.trim().isEmpty()) return "U";
        String[] parts = hoTen.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private String hienThiVaiTro(String role) {
        if ("Admin".equalsIgnoreCase(role)) return "Quản trị viên";
        if ("BacSi".equalsIgnoreCase(role)) return "Bác sĩ thú y";
        if ("LeTan".equalsIgnoreCase(role)) return "Lễ tân";
        return role;
    }

    private JPanel bocSplit(Component top, Component bottom, double weight) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(XuatPhieuUtil.COLOR_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        sp.setResizeWeight(weight);
        sp.setDividerSize(8);
        sp.setBorder(null);
        sp.setOpaque(false);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    private JScrollPane taoScroll(JTable table) {
        return XuatPhieuUtil.lamDepScroll(new JScrollPane(table), true);
    }

    private void dongBoCanNangThuCung(Connection conn, int maTC) throws SQLException {
        try (PreparedStatement psSync = conn.prepareStatement("""
                UPDATE dbo.ThuCung
                SET CanNang = (SELECT TOP 1 CanNangLucKham FROM dbo.PhieuKham WHERE MaTC = ? AND CanNangLucKham IS NOT NULL ORDER BY NgayKham DESC, MaPK DESC)
                WHERE MaTC = ? AND EXISTS (SELECT 1 FROM dbo.PhieuKham WHERE MaTC = ? AND CanNangLucKham IS NOT NULL)
                """)) {
            psSync.setInt(1, maTC);
            psSync.setInt(2, maTC);
            psSync.setInt(3, maTC);
            psSync.executeUpdate();
        }
    }

    private boolean laHoaDonDaThanhToan(Connection conn, int maPK) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT TrangThai FROM dbo.HoaDon WHERE MaPK = ?")) {
            ps.setInt(1, maPK);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && "Đã thanh toán".equals(rs.getNString(1));
            }
        }
    }

    private void dongBoHoaDonNeuCo(Connection conn, int maPK) throws SQLException {
        Integer maHD = null;
        try (PreparedStatement ps = conn.prepareStatement("SELECT MaHD FROM dbo.HoaDon WHERE MaPK=?")) {
            ps.setInt(1, maPK);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) maHD = rs.getInt(1); }
        }
        if (maHD != null) {
            BigDecimal tongMoi = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement("SELECT ISNULL(SUM(ThanhTien), 0) FROM dbo.ChiTietPhieuKham WHERE MaPK=?")) {
                ps.setInt(1, maPK);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) tongMoi = rs.getBigDecimal(1); }
            }
            try (PreparedStatement psClamp = conn.prepareStatement(
                    "UPDATE dbo.HoaDon SET GiamGia = CASE WHEN GiamGia > ? THEN ? ELSE GiamGia END WHERE MaHD = ?")) {
                psClamp.setBigDecimal(1, tongMoi);
                psClamp.setBigDecimal(2, tongMoi);
                psClamp.setInt(3, maHD);
                psClamp.executeUpdate();
            }
            try (CallableStatement cs = conn.prepareCall("{call dbo.sp_CapNhatTongTienHoaDon(?)}")) {
                cs.setInt(1, maHD); cs.execute();
            }
        }
    }

    private void xoaTheoId(String sql, Integer id, Runnable onDone) {
        if (id == null) { JOptionPane.showMessageDialog(this, "Hãy chọn dòng cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa mã #" + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            onDone.run();
            capNhatBadgeSidebar();
        } catch (SQLException ex) {
            baoLoi("Không thể xóa vì đang có dữ liệu liên kết", ex);
        }
    }

    private DefaultTableModel taoModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /* ========================================================================
       TIỆN ÍCH TÁC NGHIỆP THỰC TẾ: PHÍM TẮT, ĐIỀU HƯỚNG NHANH, QR THANH TOÁN
       ======================================================================== */
    private void caiDatPhimTat() {
        JComponent root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refreshAll");
        root.getActionMap().put("refreshAll", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { chonTrang(currentCardKey); }
        });
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusSearch");
        root.getActionMap().put("focusSearch", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { focusTimKiemTheoTrang(); }
        });
    }

    private void focusTimKiemTheoTrang() {
        JTextField target = switch (currentCardKey) {
            case "khachhang" -> txtTimKH;
            case "bacsi" -> txtTimDV;
            case "lichhen" -> txtTimLH;
            case "phieukham" -> txtTimPK;
            case "hoadon" -> txtTimHD;
            default -> null;
        };
        if ("khothuoc".equals(currentCardKey) && khoThuocPanel != null) {
            khoThuocPanel.focusTimKiem();
        } else if (target != null) {
            target.requestFocusInWindow();
            target.selectAll();
        }
    }

    private boolean xacNhanHanSuDungThuoc(Date hsd, String tenDV) throws SQLException {
        if (hsd == null) return true;
        LocalDate d = hsd.toLocalDate();
        LocalDate today = LocalDate.now();
        if (d.isBefore(today)) {
            throw new SQLException("Thuốc \"" + tenDV + "\" đã hết hạn sử dụng ("
                    + FMT_DATE.format(d) + "), không được phép kê đơn!");
        }
        if (!d.isAfter(today.plusDays(30))) {
            int ans = JOptionPane.showConfirmDialog(this,
                    "Cảnh báo: Thuốc \"" + tenDV + "\" sắp hết hạn sử dụng (HSD: " + FMT_DATE.format(d) + ").\nBạn vẫn muốn kê đơn thuốc này?",
                    "Cảnh báo cận hạn sử dụng", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            return ans == JOptionPane.YES_OPTION;
        }
        return true;
    }

    private void datLichNhanhTuThuCung() {
        if (selMaTC == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thú cưng trong bảng để đặt lịch hẹn.");
            return;
        }
        int maTC = selMaTC;
        String tenTC = "";
        int row = tblTC.getSelectedRow();
        if (row >= 0) tenTC = str(modelTC.getValueAt(tblTC.convertRowIndexToModel(row), 3));
        chonTrang("lichhen");
        selMaLH = null;
        tblLH.clearSelection();
        chonHoacThemThuCung(cboThuCungLH, maTC, tenTC);
        txtThoiGianLH.setText(FMT_DT.format(LocalDateTime.now().plusHours(1)));
        cboTrangThaiLH.setSelectedIndex(0);
        if (currentMaBS != null) chonComboTheoId(cboBacSiLH, currentMaBS);
        txtLyDoLH.requestFocusInWindow();
    }

    private void khamNgayTuThuCung() {
        if (selMaTC == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một thú cưng trong bảng để mở phiếu khám.");
            return;
        }
        int maTC = selMaTC;
        String tenTC = "";
        String canNang = "";
        int row = tblTC.getSelectedRow();
        if (row >= 0) {
            int mr = tblTC.convertRowIndexToModel(row);
            tenTC = str(modelTC.getValueAt(mr, 3));
            canNang = str(modelTC.getValueAt(mr, 8));
        }
        chonTrang("phieukham");
        lamMoiFormPK();
        chonHoacThemThuCung(cboThuCungPK, maTC, tenTC);
        if (!canNang.isEmpty()) txtCanNangPK.setText(canNang);
        txtTrieuChung.requestFocusInWindow();
    }

    private void moHoSoTuPhieuKham() {
        ComboItem tc = (ComboItem) cboThuCungPK.getSelectedItem();
        if (tc == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phiếu khám hoặc thú cưng.");
            return;
        }
        new HoSoThuCungUI(this, tc.id()).setVisible(true);
    }

    private void goiYCanNangThuCung() {
        ComboItem tc = (ComboItem) cboThuCungPK.getSelectedItem();
        if (tc == null) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT CanNang FROM dbo.ThuCung WHERE MaTC = ?")) {
            ps.setInt(1, tc.id());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal(1) != null) {
                    txtCanNangPK.setText(rs.getBigDecimal(1).toPlainString());
                }
            }
        } catch (SQLException ignored) {
        }
    }

    private void capNhatTrangThaiLichNhanh(String newStatus) {
        int viewRow = tblLH.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lịch hẹn trong bảng.");
            return;
        }
        int maLH = (Integer) modelLH.getValueAt(tblLH.convertRowIndexToModel(viewRow), 0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE dbo.LichHen SET TrangThai = ? WHERE MaLH = ?")) {
            ps.setNString(1, newStatus);
            ps.setInt(2, maLH);
            ps.executeUpdate();
            selMaLH = maLH;
            taiLichHen();
            capNhatBadgeSidebar();
        } catch (SQLException ex) {
            baoLoi("Không thể đổi trạng thái lịch hẹn", ex);
        }
    }

    private void themKhachVaThuNhanh() {
        JTextField fTenKH = XuatPhieuUtil.taoOInput(16, "Họ tên chủ nuôi...");
        JTextField fSdt = XuatPhieuUtil.taoOInput(14, "Số ĐT (9-15 số)...");
        JTextField fTenTC = XuatPhieuUtil.taoOInput(16, "Tên thú cưng...");
        JComboBox<String> fLoai = new JComboBox<>(new String[]{"Chó", "Mèo", "Thỏ", "Hamster", "Khác"});
        fLoai.setEditable(true);
        XuatPhieuUtil.lamDepCombo(fLoai);
        JTextField fCanNang = XuatPhieuUtil.taoOInput(8, "vd: 3.5");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = gbc();
        themDong(p, g, 0, "Chủ nuôi (*):", fTenKH);
        themDong(p, g, 1, "Số ĐT (*):", fSdt);
        themDong(p, g, 2, "Tên thú cưng (*):", fTenTC);
        themDong(p, g, 3, "Loài (*):", fLoai);
        themDong(p, g, 4, "Cân nặng (kg):", fCanNang);

        int res = JOptionPane.showConfirmDialog(this, p, "Tiếp nhận nhanh Khách hàng & Thú cưng",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String tenKH = fTenKH.getText().trim();
        String sdt = fSdt.getText().trim();
        String tenTC = fTenTC.getText().trim();
        String loai = str(fLoai.getSelectedItem()).trim();
        if (tenKH.isEmpty() || sdt.isEmpty() || tenTC.isEmpty() || loai.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ Chủ nuôi, Số ĐT, Tên thú cưng và Loài!");
            return;
        }
        if (!XuatPhieuUtil.hopLeSoDienThoai(sdt)) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ (cần 9-15 chữ số).");
            return;
        }
        BigDecimal cn = null;
        if (!fCanNang.getText().trim().isEmpty()) {
            try {
                cn = new BigDecimal(fCanNang.getText().trim().replace(",", "."));
                if (cn.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cân nặng phải là số > 0.");
                return;
            }
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int maKH = -1;
                try (PreparedStatement psDup = conn.prepareStatement("SELECT MaKH, HoTen FROM dbo.KhachHang WHERE SoDienThoai = ?")) {
                    psDup.setString(1, sdt);
                    try (ResultSet rs = psDup.executeQuery()) {
                        if (rs.next()) {
                            int useExisting = JOptionPane.showConfirmDialog(this,
                                    "SĐT " + sdt + " đã thuộc khách \"" + rs.getNString("HoTen") + "\".\n"
                                            + "Thêm thú cưng \"" + tenTC + "\" cho khách hàng này?",
                                    "Khách hàng đã tồn tại", JOptionPane.YES_NO_OPTION);
                            if (useExisting != JOptionPane.YES_OPTION) { conn.rollback(); return; }
                            maKH = rs.getInt("MaKH");
                        }
                    }
                }
                if (maKH < 0) {
                    try (PreparedStatement psKH = conn.prepareStatement(
                            "INSERT INTO dbo.KhachHang (HoTen, SoDienThoai) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        psKH.setNString(1, tenKH);
                        psKH.setString(2, sdt);
                        psKH.executeUpdate();
                        try (ResultSet k = psKH.getGeneratedKeys()) { if (k.next()) maKH = k.getInt(1); }
                    }
                }
                int maTC = -1;
                try (PreparedStatement psTC = conn.prepareStatement(
                        "INSERT INTO dbo.ThuCung (MaKH, TenTC, Loai, CanNang) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    psTC.setInt(1, maKH);
                    psTC.setNString(2, tenTC);
                    psTC.setNString(3, loai);
                    if (cn == null) psTC.setNull(4, Types.DECIMAL); else psTC.setBigDecimal(4, cn);
                    psTC.executeUpdate();
                    try (ResultSet k = psTC.getGeneratedKeys()) { if (k.next()) maTC = k.getInt(1); }
                }
                conn.commit();
                taiKhachHang();
                taiThuCung();
                if (maTC > 0) chonComboTheoId(cboThuCungLH, maTC);
                JOptionPane.showMessageDialog(this, "Đã tiếp nhận \"" + tenTC + "\" và chọn sẵn để đặt lịch!");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Không thể tạo nhanh khách & thú cưng", ex);
        }
    }

    private void moDialogQRThanhToan() {
        if (selMaHD == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một hóa đơn trên bảng trước khi mở mã QR thanh toán.");
            return;
        }
        cboPtttHD.setSelectedItem("Chuyển khoản");
        capNhatTomTatHoaDon();
        String soTienText = lblHdCanThu.getText();
        String memo = "PETCARE HD" + selMaHD;
        String payload = "VIETQR|MBBANK|0988999666|" + soTienText + "|" + memo;

        JDialog dlg = new JDialog(this, "Thanh toán VietQR - Hóa đơn #" + selMaHD, true);
        dlg.setLayout(new BorderLayout(12, 12));
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel pCenter = new JPanel();
        pCenter.setBackground(Color.WHITE);
        pCenter.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        pCenter.setLayout(new BoxLayout(pCenter, BoxLayout.Y_AXIS));

        JLabel lTitle = new JLabel("QUÉT MÃ QR CHUYỂN KHOẢN");
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lTitle.setForeground(XuatPhieuUtil.COLOR_PRIMARY_DARK);
        lTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lQr = new JLabel(XuatPhieuUtil.taoIconQR(payload, 210));
        lQr.setBorder(BorderFactory.createLineBorder(XuatPhieuUtil.COLOR_BORDER, 2));
        lQr.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lAmount = new JLabel("Số tiền: " + soTienText);
        lAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lAmount.setForeground(XuatPhieuUtil.COLOR_PRIMARY);
        lAmount.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lBank = new JLabel("<html><center>Ngân hàng: <b>MB Bank</b> • STK: <b>0988 999 666</b><br>Chủ TK: <b>PHONG KHAM THU Y PETCARE</b><br>Nội dung CK: <b>" + memo + "</b></center></html>");
        lBank.setFont(XuatPhieuUtil.FONT_BODY);
        lBank.setForeground(XuatPhieuUtil.COLOR_TEXT);
        lBank.setAlignmentX(Component.CENTER_ALIGNMENT);

        pCenter.add(lTitle);
        pCenter.add(Box.createVerticalStrut(10));
        pCenter.add(lQr);
        pCenter.add(Box.createVerticalStrut(12));
        pCenter.add(lAmount);
        pCenter.add(Box.createVerticalStrut(8));
        pCenter.add(lBank);
        dlg.add(pCenter, BorderLayout.CENTER);

        JPanel pBot = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pBot.setBackground(XuatPhieuUtil.COLOR_BG);
        JButton btnConfirmPrint = XuatPhieuUtil.taoNut("Đã nhận tiền & In Hóa đơn", XuatPhieuUtil.COLOR_SUCCESS, "check");
        JButton btnClose = XuatPhieuUtil.taoNutVien("Đóng");
        btnConfirmPrint.addActionListener(e -> {
            dlg.dispose();
            if (capNhatHoaDon(true)) {
                inHoaDon();
            }
        });
        btnClose.addActionListener(e -> dlg.dispose());
        pBot.add(btnConfirmPrint);
        pBot.add(btnClose);
        dlg.add(pBot, BorderLayout.SOUTH);

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private JTable taoBang(DefaultTableModel m) {
        JTable t = new JTable(m);
        XuatPhieuUtil.lamDepBang(t);
        t.setAutoCreateRowSorter(true);
        return t;
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void themDong(JPanel p, GridBagConstraints g, int row, String label, Component comp) {
        g.gridwidth = 1; g.gridx = 0; g.gridy = row; g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lbl.setForeground(XuatPhieuUtil.COLOR_TEXT);
        p.add(lbl, g);
        g.gridx = 1; g.weightx = 1;
        p.add(comp, g);
    }

    private void chonComboTheoId(JComboBox<ComboItem> cbo, int id) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).id() == id) { cbo.setSelectedIndex(i); return; }
        }
    }

    private void chonHoacThemBacSi(JComboBox<ComboItem> cbo, int maBS, String tenBS) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).id() == maBS) { cbo.setSelectedIndex(i); return; }
        }
        ComboItem extra = new ComboItem(maBS, maBS + " - " + tenBS + " (Nghỉ)");
        cbo.addItem(extra);
        cbo.setSelectedItem(extra);
    }

    private void chonHoacThemThuCung(JComboBox<ComboItem> cbo, int maTC, String tenTC) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).id() == maTC) { cbo.setSelectedIndex(i); return; }
        }
        ComboItem extra = new ComboItem(maTC, "#" + maTC + " " + tenTC);
        cbo.addItem(extra);
        cbo.setSelectedItem(extra);
    }

    private void chonDongTheoId(JTable tbl, DefaultTableModel model, Integer targetId) {
        if (targetId == null) return;
        for (int r = 0; r < model.getRowCount(); r++) {
            if (targetId.equals(model.getValueAt(r, 0))) {
                int viewRow = tbl.convertRowIndexToView(r);
                if (viewRow >= 0) tbl.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    private String str(Object o) { return o == null ? "" : o.toString(); }
    private String nullIfEmpty(String s) { return (s == null || s.trim().isEmpty()) ? null : s.trim(); }
    private void baoLoi(String title, Exception ex) {
        JOptionPane.showMessageDialog(this, title + ":\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
