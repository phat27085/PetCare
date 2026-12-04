package Quanlyphongkhamthuy;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Màn hình Dashboard hiện đại:
 * - 4 thẻ KPI có biểu tượng vector & nhấp chuột điều hướng trực tiếp
 * - Biểu đồ cột Doanh thu (mốc trục làm tròn đẹp + hover xem chi tiết) & Biểu đồ Donut loài thú cưng
 * - Bảng Top Dịch vụ/Thuốc & Cảnh báo thuốc tồn thấp / sắp hết hạn kèm Pill Badge trạng thái.
 */
public class BieuDoPanel extends JPanel {

    private JLabel lblKhachThuCung, lblLichHen, lblDoanhThu, lblThuocSapHet, lblCapNhatLuc;
    private BieuDoCotDoanhThu bieuDoCot;
    private BieuDoTronThuCung bieuDoTron;
    private DefaultTableModel modelTop, modelTonThap;
    private JTable tblTop, tblTonThap;
    private Consumer<String> onNavigate;

    private final List<String> dsThang = new ArrayList<>();
    private final List<BigDecimal> dsTienThang = new ArrayList<>();
    private final List<String> dsLoai = new ArrayList<>();
    private final List<Integer> dsSoLuongLoai = new ArrayList<>();

    public BieuDoPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(XuatPhieuUtil.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        addControls();
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    private void addControls() {
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setOpaque(false);

        JPanel pTitleWrap = new JPanel();
        pTitleWrap.setOpaque(false);
        pTitleWrap.setLayout(new BoxLayout(pTitleWrap, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Tổng Quan Hoạt Động Phòng Khám");
        lblTitle.setFont(XuatPhieuUtil.FONT_H1);
        lblTitle.setForeground(XuatPhieuUtil.COLOR_TEXT);
        lblCapNhatLuc = new JLabel("Dữ liệu trực tiếp từ SQL Server • Nhấn vào thẻ KPI để mở nhanh phân hệ");
        lblCapNhatLuc.setFont(XuatPhieuUtil.FONT_SMALL);
        lblCapNhatLuc.setForeground(XuatPhieuUtil.COLOR_MUTED);
        pTitleWrap.add(lblTitle);
        pTitleWrap.add(Box.createVerticalStrut(2));
        pTitleWrap.add(lblCapNhatLuc);
        pTop.add(pTitleWrap, BorderLayout.WEST);

        JPanel pBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pBtn.setOpaque(false);
        JButton btnLamMoi = XuatPhieuUtil.taoNutVien("Làm mới", "refresh");
        JButton btnBaoCaoWord = XuatPhieuUtil.taoNut("Xem / In Báo cáo Word", XuatPhieuUtil.COLOR_ACCENT, "print");
        JButton btnXuatCsv = XuatPhieuUtil.taoNut("Xuất Top Dịch vụ (CSV)", XuatPhieuUtil.COLOR_SUCCESS, "export");

        btnLamMoi.addActionListener(e -> taiDuLieu());
        btnBaoCaoWord.addActionListener(e -> xuatBaoCaoTongHop());
        btnXuatCsv.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblTop, "BaoCao_TopDichVuThuoc"));

        pBtn.add(btnLamMoi);
        pBtn.add(btnBaoCaoWord);
        pBtn.add(btnXuatCsv);
        pTop.add(pBtn, BorderLayout.EAST);
        add(pTop, BorderLayout.NORTH);

        JPanel pCenter = new JPanel(new BorderLayout(12, 12));
        pCenter.setOpaque(false);

        // 4 thẻ KPI bo tròn có icon tròn và tương tác hover + click chuyển trang
        JPanel pKpi = new JPanel(new GridLayout(1, 4, 12, 0));
        pKpi.setOpaque(false);
        lblKhachThuCung = new JLabel("0 KH / 0 TC");
        lblLichHen = new JLabel("0 lịch");
        lblDoanhThu = new JLabel("0 đ");
        lblThuocSapHet = new JLabel("0 cảnh báo");

        pKpi.add(taoTheKpi("KHÁCH HÀNG & THÚ CƯNG", lblKhachThuCung, "Đang quản lý tại phòng khám",
                XuatPhieuUtil.COLOR_PRIMARY, "users", "khachhang"));
        pKpi.add(taoTheKpi("LỊCH HẸN CHỜ KHÁM", lblLichHen, "Trạng thái chờ & đang khám",
                XuatPhieuUtil.COLOR_ACCENT, "calendar", "lichhen"));
        pKpi.add(taoTheKpi("DOANH THU ĐÃ THU", lblDoanhThu, "Tổng hóa đơn đã thanh toán",
                XuatPhieuUtil.COLOR_SUCCESS, "money", "hoadon"));
        pKpi.add(taoTheKpi("CẢNH BÁO KHO THUỐC", lblThuocSapHet, "Sắp hết hạn / tồn kho thấp",
                XuatPhieuUtil.COLOR_WARNING, "alert", "khothuoc"));
        pCenter.add(pKpi, BorderLayout.NORTH);

        // 2 hàng nội dung: Biểu đồ + Bảng thống kê
        JPanel pGrid = new JPanel(new GridLayout(2, 1, 0, 12));
        pGrid.setOpaque(false);

        JPanel pCharts = new JPanel(new GridLayout(1, 2, 12, 0));
        pCharts.setOpaque(false);
        bieuDoCot = new BieuDoCotDoanhThu();
        bieuDoTron = new BieuDoTronThuCung();
        pCharts.add(XuatPhieuUtil.taoCard("Doanh thu thực thu theo tháng", "Di chuột vào cột để xem chi tiết", null, bieuDoCot));
        pCharts.add(XuatPhieuUtil.taoCard("Tỷ lệ Thú cưng theo loài", "Phân bố hồ sơ đang quản lý", null, bieuDoTron));
        pGrid.add(pCharts);

        JPanel pTables = new JPanel(new GridLayout(1, 2, 12, 0));
        pTables.setOpaque(false);

        modelTop = new DefaultTableModel(new String[]{"Dịch vụ / Thuốc", "Loại", "Tổng SL", "Doanh thu"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTop = new JTable(modelTop);
        XuatPhieuUtil.lamDepBang(tblTop);
        XuatPhieuUtil.cauHinhCot(tblTop,
                new int[]{210, 94, 82, 114},
                new int[]{SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.RIGHT},
                false);
        tblTop.getColumnModel().getColumn(1).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        JScrollPane scTop = XuatPhieuUtil.lamDepScroll(new JScrollPane(tblTop), false);

        modelTonThap = new DefaultTableModel(new String[]{"Mã", "Tên thuốc", "Tồn", "Hạn sử dụng", "Cảnh báo"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTonThap = new JTable(modelTonThap);
        XuatPhieuUtil.lamDepBang(tblTonThap);
        XuatPhieuUtil.cauHinhCot(tblTonThap,
                new int[]{46, 168, 56, 94, 198},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER},
                true);
        tblTonThap.getColumnModel().getColumn(4).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        JScrollPane scTon = XuatPhieuUtil.lamDepScroll(new JScrollPane(tblTonThap), false);

        pTables.add(XuatPhieuUtil.taoCard("Top Dịch vụ & Thuốc theo doanh thu", scTop));
        pTables.add(XuatPhieuUtil.taoCard("Cảnh báo tồn thấp (≤10) & hạn sử dụng (≤30 ngày)", scTon));
        pGrid.add(pTables);

        pCenter.add(pGrid, BorderLayout.CENTER);
        add(pCenter, BorderLayout.CENTER);
    }

    private JPanel taoTheKpi(String tieuDe, JLabel lblGiaTri, String phuDe, Color mau, String iconName, String targetKey) {
        JPanel card = new JPanel(new BorderLayout(10, 0)) {
            private boolean hovered = false;

            {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) {
                        if (onNavigate != null) onNavigate.accept(targetKey);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(new Color(15, 23, 42, hovered ? 22 : 12));
                g2.fillRoundRect(1, 2, w - 2, h - 2, 12, 12);

                g2.setColor(hovered ? XuatPhieuUtil.phaMau(Color.WHITE, mau, 0.05f) : Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 2, 12, 12);

                // Thanh điểm nhấn bo góc bên trái
                g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - 2, 12, 12));
                g2.setColor(mau);
                g2.fillRect(0, 0, 5, h);
                g2.setClip(null);

                g2.setColor(hovered ? XuatPhieuUtil.phaMau(XuatPhieuUtil.COLOR_BORDER, mau, 0.45f) : XuatPhieuUtil.COLOR_BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 2, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(13, 18, 13, 14));

        JPanel pLeft = new JPanel();
        pLeft.setOpaque(false);
        pLeft.setLayout(new BoxLayout(pLeft, BoxLayout.Y_AXIS));

        JLabel lTitle = new JLabel(tieuDe);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lTitle.setForeground(XuatPhieuUtil.COLOR_MUTED);

        lblGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblGiaTri.setForeground(XuatPhieuUtil.COLOR_TEXT);

        JLabel lSub = new JLabel(phuDe);
        lSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lSub.setForeground(XuatPhieuUtil.COLOR_MUTED);

        pLeft.add(lTitle);
        pLeft.add(Box.createVerticalStrut(4));
        pLeft.add(lblGiaTri);
        pLeft.add(Box.createVerticalStrut(3));
        pLeft.add(lSub);

        JPanel pIconBadge = new JPanel() {
            private final Icon ic = XuatPhieuUtil.taoIcon(iconName, 20, mau);

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = 42;
                int ix = (getWidth() - s) / 2;
                int iy = (getHeight() - s) / 2;
                g2.setColor(new Color(mau.getRed(), mau.getGreen(), mau.getBlue(), 28));
                g2.fillOval(ix, iy, s, s);
                ic.paintIcon(this, g2, ix + (s - ic.getIconWidth()) / 2, iy + (s - ic.getIconHeight()) / 2);
                g2.dispose();
            }
        };
        pIconBadge.setOpaque(false);
        pIconBadge.setPreferredSize(new Dimension(46, 46));

        card.add(pLeft, BorderLayout.CENTER);
        card.add(pIconBadge, BorderLayout.EAST);
        return card;
    }

    public void taiDuLieu() {
        try (Connection conn = DBConnection.getConnection()) {
            String sqlKpi = """
                    SELECT
                        (SELECT COUNT(*) FROM dbo.KhachHang) AS TongKH,
                        (SELECT COUNT(*) FROM dbo.ThuCung) AS TongTC,
                        (SELECT COUNT(*) FROM dbo.LichHen WHERE TrangThai IN (N'Chờ khám', N'Đang khám')) AS LichCho,
                        (SELECT ISNULL(SUM(ThanhToan), 0) FROM dbo.HoaDon WHERE TrangThai = N'Đã thanh toán') AS DoanhThu,
                        (SELECT COUNT(*) FROM dbo.vw_ThuocCanhBao) AS ThuocCanhBao
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlKpi);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblKhachThuCung.setText(rs.getInt("TongKH") + " KH / " + rs.getInt("TongTC") + " TC");
                    lblLichHen.setText(rs.getInt("LichCho") + " lịch");
                    lblDoanhThu.setText(XuatPhieuUtil.formatTien(rs.getBigDecimal("DoanhThu")));
                    int cb = rs.getInt("ThuocCanhBao");
                    lblThuocSapHet.setText(cb + " cảnh báo");
                    lblThuocSapHet.setForeground(cb > 0 ? XuatPhieuUtil.COLOR_WARNING : XuatPhieuUtil.COLOR_SUCCESS);
                }
            }

            dsThang.clear();
            dsTienThang.clear();
            String sqlDt = "SELECT Nam, Thang, DoanhThuThucThu FROM (SELECT TOP 12 Nam, Thang, DoanhThuThucThu FROM dbo.vw_DoanhThuTheoThang ORDER BY Nam DESC, Thang DESC) t ORDER BY Nam ASC, Thang ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlDt);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsThang.add(String.format("%02d/%d", rs.getInt("Thang"), rs.getInt("Nam")));
                    dsTienThang.add(rs.getBigDecimal("DoanhThuThucThu"));
                }
            }
            bieuDoCot.repaint();

            dsLoai.clear();
            dsSoLuongLoai.clear();
            String sqlLoai = "SELECT Loai, SoLuong FROM dbo.vw_ThongKeLoaiThuCung ORDER BY SoLuong DESC";
            try (PreparedStatement ps = conn.prepareStatement(sqlLoai);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsLoai.add(rs.getNString("Loai"));
                    dsSoLuongLoai.add(rs.getInt("SoLuong"));
                }
            }
            bieuDoTron.repaint();

            modelTop.setRowCount(0);
            String sqlTop = """
                    SELECT TOP 10 TenDV, Loai, DonViTinh, ISNULL(TongSoLuong,0) AS SL, ISNULL(TongDoanhThu,0) AS DT
                    FROM dbo.vw_ThongKeDichVuThuoc
                    WHERE ISNULL(TongSoLuong, 0) > 0
                    ORDER BY TongDoanhThu DESC
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlTop);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelTop.addRow(new Object[]{
                            rs.getNString("TenDV"),
                            rs.getNString("Loai"),
                            rs.getInt("SL") + " " + rs.getNString("DonViTinh"),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("DT"))
                    });
                }
            }

            modelTonThap.setRowCount(0);
            DateTimeFormatter fmtDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String sqlTon = "SELECT MaDV, TenDV, SoLuongTon, HanSuDung, MucCanhBao FROM dbo.vw_ThuocCanhBao ORDER BY HanSuDung ASC, SoLuongTon ASC";
            try (PreparedStatement ps = conn.prepareStatement(sqlTon);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date hsd = rs.getDate("HanSuDung");
                    modelTonThap.addRow(new Object[]{
                            rs.getInt("MaDV"),
                            rs.getNString("TenDV"),
                            rs.getInt("SoLuongTon"),
                            hsd == null ? "—" : fmtDate.format(hsd.toLocalDate()),
                            rs.getNString("MucCanhBao")
                    });
                }
            }

            lblCapNhatLuc.setText("Cập nhật lúc "
                    + DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy").format(LocalDateTime.now())
                    + " • Nhấp vào thẻ KPI để chuyển nhanh phân hệ");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu Dashboard:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuatBaoCaoTongHop() {
        StringBuilder sbThang = new StringBuilder();
        for (int i = 0; i < dsThang.size(); i++) {
            sbThang.append("<tr><td style='text-align:center'>").append(dsThang.get(i))
                    .append("</td><td style='text-align:right'><b>")
                    .append(XuatPhieuUtil.formatTien(dsTienThang.get(i))).append("</b></td></tr>");
        }
        StringBuilder sbTop = new StringBuilder();
        for (int r = 0; r < modelTop.getRowCount(); r++) {
            sbTop.append("<tr><td>").append(XuatPhieuUtil.escapeHtml(String.valueOf(modelTop.getValueAt(r, 0))))
                    .append("</td><td style='text-align:center'>").append(XuatPhieuUtil.escapeHtml(String.valueOf(modelTop.getValueAt(r, 1))))
                    .append("</td><td style='text-align:center'>").append(XuatPhieuUtil.escapeHtml(String.valueOf(modelTop.getValueAt(r, 2))))
                    .append("</td><td style='text-align:right'>").append(XuatPhieuUtil.escapeHtml(String.valueOf(modelTop.getValueAt(r, 3))))
                    .append("</td></tr>");
        }
        String now = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(LocalDateTime.now());
        String html = """
                <html><head><meta charset='UTF-8'><style>
                body{font-family:'Segoe UI',Arial;font-size:13px;margin:18px;}
                h2{color:#0f766e;text-align:center;}
                table{width:100%;border-collapse:collapse;margin-top:8px;}
                th{background:#0f766e;color:white;padding:6px;border:1px solid #ccc;}
                td{padding:6px;border:1px solid #ccc;}
                </style></head><body>
                <h2>BÁO CÁO HOẠT ĐỘNG &amp; DOANH THU PHÒNG KHÁM THÚ Y</h2>
                <p style='text-align:center'>Ngày lập: """ + now + "</p>"
                + "<p><b>Khách hàng &amp; Thú cưng:</b> " + XuatPhieuUtil.escapeHtml(lblKhachThuCung.getText())
                + " | <b>Lịch hẹn chờ:</b> " + XuatPhieuUtil.escapeHtml(lblLichHen.getText())
                + " | <b>Tổng doanh thu đã thu:</b> " + XuatPhieuUtil.escapeHtml(lblDoanhThu.getText()) + "</p>"
                + "<h3>1. Doanh thu thực thu theo tháng</h3>"
                + "<table><tr><th>Tháng</th><th>Doanh thu thực thu</th></tr>" + sbThang + "</table>"
                + "<h3>2. Top Dịch vụ &amp; Thuốc</h3>"
                + "<table><tr><th>Tên dịch vụ / thuốc</th><th>Loại</th><th>Tổng SL</th><th>Doanh thu</th></tr>" + sbTop + "</table>"
                + "</body></html>";

        XuatPhieuUtil.moXemTruocVaIn(this, "Báo cáo tổng hợp phòng khám thú y", html, "BaoCao_PhongKhamThuY");
    }

    private class BieuDoCotDoanhThu extends JPanel {
        private int hoveredIndex = -1;
        private int lastLeft, lastTop, lastCw, lastCh;
        private double lastMax = 100000;

        BieuDoCotDoanhThu() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 210));
            setToolTipText("");

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int found = -1;
                    int n = dsThang.size();
                    if (n > 0 && lastCw > 0) {
                        int slot = lastCw / n;
                        int barW = Math.min(54, Math.max(22, slot - 20));
                        for (int i = 0; i < n; i++) {
                            int x = lastLeft + i * slot + (slot - barW) / 2;
                            if (e.getX() >= x && e.getX() <= x + barW
                                    && e.getY() >= lastTop && e.getY() <= lastTop + lastCh) {
                                found = i;
                                break;
                            }
                        }
                    }
                    if (found != hoveredIndex) {
                        hoveredIndex = found;
                        if (hoveredIndex >= 0) {
                            setToolTipText("Tháng " + dsThang.get(hoveredIndex) + ": "
                                    + XuatPhieuUtil.formatTien(dsTienThang.get(hoveredIndex)));
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoveredIndex = -1;
                    setToolTipText(null);
                    repaint();
                }
            });
        }

        private double tinhTranDep(double rawMax) {
            double v = Math.max(200000, rawMax * 1.12);
            double step = 200000;
            if (v > 2000000) step = 500000;
            if (v > 5000000) step = 1000000;
            return Math.ceil(v / step) * step;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            if (dsThang.isEmpty()) {
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                g2.setFont(XuatPhieuUtil.FONT_BODY);
                g2.drawString("Chưa có dữ liệu doanh thu đã thanh toán", 30, h / 2);
                g2.dispose();
                return;
            }
            int left = 66, right = 22, top = 28, bottom = 36;
            int cw = Math.max(10, w - left - right);
            int ch = Math.max(10, h - top - bottom);
            lastLeft = left; lastTop = top; lastCw = cw; lastCh = ch;

            double rawMax = 100000;
            for (BigDecimal bd : dsTienThang) {
                if (bd != null && bd.doubleValue() > rawMax) rawMax = bd.doubleValue();
            }
            double max = tinhTranDep(rawMax);
            lastMax = max;

            // Vẽ 4 đường lưới ngang nét đứt + nhãn trục Y làm tròn đẹp
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            BasicStroke dash = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f);
            for (int i = 0; i <= 4; i++) {
                int gy = top + ch - (ch * i / 4);
                g2.setColor(i == 0 ? XuatPhieuUtil.COLOR_INPUT_BORDER : new Color(226, 232, 240));
                g2.setStroke(i == 0 ? new BasicStroke(1.2f) : dash);
                g2.drawLine(left, gy, left + cw, gy);
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                long kVal = Math.round(max * i / 4.0 / 1000.0);
                String tick = kVal == 0 ? "0 đ" : String.format("%,dk", kVal).replace(',', '.');
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(tick, left - fm.stringWidth(tick) - 8, gy + 4);
            }

            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(XuatPhieuUtil.COLOR_INPUT_BORDER);
            g2.drawLine(left, top, left, top + ch);

            int n = dsThang.size();
            int slot = cw / n;
            int barW = Math.min(54, Math.max(22, slot - 20));

            for (int i = 0; i < n; i++) {
                double val = dsTienThang.get(i) == null ? 0 : dsTienThang.get(i).doubleValue();
                int barH = Math.max(4, (int) Math.round((val / lastMax) * (ch - 14)));
                int x = left + i * slot + (slot - barW) / 2;
                int y = top + ch - barH;
                boolean isHover = (i == hoveredIndex);

                if (isHover) {
                    g2.setColor(new Color(20, 184, 166, 30));
                    g2.fillRoundRect(x - 4, top, barW + 8, ch, 10, 10);
                }

                Color cTop = isHover ? new Color(45, 212, 191) : new Color(20, 184, 166);
                Color cBot = isHover ? XuatPhieuUtil.COLOR_PRIMARY : XuatPhieuUtil.COLOR_PRIMARY_DARK;
                g2.setPaint(new GradientPaint(x, y, cTop, x, y + barH, cBot));
                g2.fillRoundRect(x, y, barW, barH, 10, 10);
                if (barH > 10) {
                    g2.fillRect(x, y + barH - 6, barW, 6);
                }

                g2.setColor(isHover ? XuatPhieuUtil.COLOR_PRIMARY_DARK : XuatPhieuUtil.COLOR_TEXT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String valTxt = val >= 1_000_000
                        ? String.format("%.2ftr", val / 1_000_000.0).replace('.', ',')
                        : (Math.round(val / 1000.0) + "k");
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(valTxt, x + (barW - fm.stringWidth(valTxt)) / 2, Math.max(top - 4, y - 6));

                g2.setColor(isHover ? XuatPhieuUtil.COLOR_TEXT : XuatPhieuUtil.COLOR_MUTED);
                g2.setFont(new Font("Segoe UI", isHover ? Font.BOLD : Font.PLAIN, n > 8 ? 10 : 11));
                FontMetrics fmLbl = g2.getFontMetrics();
                String xLbl = dsThang.get(i);
                if (n > 8 && xLbl.length() == 7) xLbl = xLbl.substring(0, 3) + xLbl.substring(5);
                g2.drawString(xLbl, x + (barW - fmLbl.stringWidth(xLbl)) / 2, top + ch + 18);
            }
            g2.dispose();
        }
    }

    private class BieuDoTronThuCung extends JPanel {
        private final Color[] colors = {
                XuatPhieuUtil.COLOR_PRIMARY,
                XuatPhieuUtil.COLOR_ACCENT,
                XuatPhieuUtil.COLOR_WARNING,
                new Color(124, 58, 237),
                XuatPhieuUtil.COLOR_SUCCESS,
                new Color(219, 39, 119)
        };

        BieuDoTronThuCung() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 210));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int total = 0;
            for (int v : dsSoLuongLoai) total += v;
            if (total == 0) {
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                g2.setFont(XuatPhieuUtil.FONT_BODY);
                g2.drawString("Chưa có dữ liệu thú cưng", 30, getHeight() / 2);
                g2.dispose();
                return;
            }
            int d = Math.max(106, Math.min(getHeight() - 32, (int) (getWidth() * 0.42)));
            int x = 30, y = (getHeight() - d) / 2;

            // Vòng nền mềm phía sau
            g2.setColor(new Color(241, 245, 249));
            g2.fillOval(x - 4, y - 4, d + 8, d + 8);

            double start = 90;
            g2.setStroke(new BasicStroke(2.2f));
            for (int i = 0; i < dsLoai.size(); i++) {
                double sweep = -360.0 * dsSoLuongLoai.get(i) / total;
                g2.setColor(colors[i % colors.length]);
                g2.fillArc(x, y, d, d, (int) Math.round(start), (int) Math.round(sweep));
                g2.setColor(Color.WHITE);
                g2.drawArc(x, y, d, d, (int) Math.round(start), (int) Math.round(sweep));
                start += sweep;
            }

            int hole = (int) (d * 0.56);
            g2.setColor(Color.WHITE);
            g2.fillOval(x + (d - hole) / 2, y + (d - hole) / 2, hole, hole);

            g2.setColor(XuatPhieuUtil.COLOR_TEXT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            String sTotal = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(sTotal, x + (d - fm.stringWidth(sTotal)) / 2, y + d / 2 + 2);

            g2.setColor(XuatPhieuUtil.COLOR_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            String sub = "thú cưng";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(sub, x + (d - fmSub.stringWidth(sub)) / 2, y + d / 2 + 18);

            int lx = x + d + 34;
            int ly = Math.max(20, (getHeight() - dsLoai.size() * 30) / 2);
            for (int i = 0; i < dsLoai.size(); i++) {
                int rowY = ly + i * 30;
                Color c = colors[i % colors.length];
                g2.setColor(c);
                g2.fillOval(lx, rowY + 3, 12, 12);

                g2.setColor(XuatPhieuUtil.COLOR_TEXT);
                g2.setFont(XuatPhieuUtil.FONT_BOLD);
                g2.drawString(dsLoai.get(i), lx + 20, rowY + 13);

                double pct = 100.0 * dsSoLuongLoai.get(i) / total;
                String stat = String.format("%d bé (%.0f%%)", dsSoLuongLoai.get(i), pct);
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                g2.setFont(XuatPhieuUtil.FONT_SMALL);
                g2.drawString(stat, lx + 110, rowY + 13);
            }
            g2.dispose();
        }
    }
}
