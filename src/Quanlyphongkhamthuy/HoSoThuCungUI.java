package Quanlyphongkhamthuy;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.Path2D;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Cửa sổ Hồ sơ Sức khỏe Trọn đời của 1 Thú cưng:
 * - Thẻ đầu trang hiện đại có huy hiệu thú cưng, thanh cảnh báo dị ứng, 2 ô KPI khám & chi phí
 * - Biểu đồ đường biến động cân nặng tô vùng gradient (đệm ngang chuẩn, không chồng chữ trục Y)
 * - Bảng Lịch sử khám bệnh (cuộn ngang đầy đủ 10 cột + Pill Badge) & Chi tiết đơn thuốc
 * - Xem trước / In / Xuất Hồ sơ bệnh án ra Word (.doc).
 */
public class HoSoThuCungUI extends JDialog {

    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_SHORT = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int maTC;

    private JLabel lblTenTC, lblLoaiBadge, lblChiTietTC, lblChuNuoi, lblGhiChu, lblSoLanKham, lblTongChiPhi;
    private JPanel pAlertGhiChu;
    private BieuDoCanNang bieuDoCanNang;
    private DefaultTableModel modelLichSu, modelChiTiet;
    private JTable tblLichSu, tblChiTiet;

    private final List<String> chartLabels = new ArrayList<>();
    private final List<BigDecimal> chartWeights = new ArrayList<>();

    private String tenTC = "", loaiTC = "", giong = "", gioiTinh = "", ngaySinhStr = "",
            canNangStr = "", mauLong = "", ghiChu = "", tenChu = "", sdtChu = "", diaChiChu = "";

    public HoSoThuCungUI(Window owner, int maTC) {
        super(owner, "Hồ Sơ Sức Khỏe Trọn Đời - Thú Cưng #" + maTC, ModalityType.APPLICATION_MODAL);
        this.maTC = maTC;
        addControls();
        taiDuLieu();
        setPreferredSize(new Dimension(1140, 760));
        pack();
        setLocationRelativeTo(owner);
    }

    private void addControls() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(XuatPhieuUtil.COLOR_BG);

        // 1. Thẻ đầu trang thông tin thú cưng & chủ nuôi + 2 ô KPI mini
        JPanel pHeaderBody = new JPanel(new BorderLayout(16, 10));
        pHeaderBody.setBackground(Color.WHITE);
        pHeaderBody.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel pLeftInfo = new JPanel(new BorderLayout(14, 0));
        pLeftInfo.setOpaque(false);

        JPanel pAvatar = new JPanel() {
            private final Icon ic = XuatPhieuUtil.taoIcon("pets", 26, XuatPhieuUtil.COLOR_PRIMARY);

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_SEL_BG);
                g2.fillOval(0, 4, 54, 54);
                ic.paintIcon(this, g2, 14, 18);
                g2.dispose();
            }
        };
        pAvatar.setOpaque(false);
        pAvatar.setPreferredSize(new Dimension(56, 62));

        JPanel pTextCols = new JPanel();
        pTextCols.setOpaque(false);
        pTextCols.setLayout(new BoxLayout(pTextCols, BoxLayout.Y_AXIS));

        JPanel pNameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pNameRow.setOpaque(false);
        pNameRow.setAlignmentX(LEFT_ALIGNMENT);
        lblTenTC = new JLabel("Đang tải hồ sơ...");
        lblTenTC.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTenTC.setForeground(XuatPhieuUtil.COLOR_TEXT);
        lblLoaiBadge = XuatPhieuUtil.taoBadgeNhan("...", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_SEL_BG);
        pNameRow.add(lblTenTC);
        pNameRow.add(lblLoaiBadge);

        lblChiTietTC = new JLabel("Giống / Giới tính / Màu lông / Ngày sinh / Cân nặng");
        lblChiTietTC.setFont(XuatPhieuUtil.FONT_BODY);
        lblChiTietTC.setForeground(XuatPhieuUtil.COLOR_TEXT);
        lblChiTietTC.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        lblChiTietTC.setAlignmentX(LEFT_ALIGNMENT);

        lblChuNuoi = new JLabel("Chủ nuôi: ...");
        lblChuNuoi.setFont(XuatPhieuUtil.FONT_SMALL);
        lblChuNuoi.setForeground(XuatPhieuUtil.COLOR_MUTED);
        lblChuNuoi.setAlignmentX(LEFT_ALIGNMENT);

        pAlertGhiChu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(254, 243, 199));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(new Color(252, 211, 77));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        pAlertGhiChu.setOpaque(false);
        pAlertGhiChu.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblAlertIcon = new JLabel(XuatPhieuUtil.taoIcon("alert", 14, new Color(180, 83, 9)));
        lblGhiChu = new JLabel("Lưu ý / Dị ứng: Không có");
        lblGhiChu.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lblGhiChu.setForeground(new Color(146, 64, 14));
        pAlertGhiChu.add(lblAlertIcon);
        pAlertGhiChu.add(lblGhiChu);

        pTextCols.add(pNameRow);
        pTextCols.add(lblChiTietTC);
        pTextCols.add(lblChuNuoi);
        pTextCols.add(Box.createVerticalStrut(6));
        pTextCols.add(pAlertGhiChu);

        pLeftInfo.add(pAvatar, BorderLayout.WEST);
        pLeftInfo.add(pTextCols, BorderLayout.CENTER);

        // 2 ô KPI mini bên phải
        JPanel pRightKpi = new JPanel(new GridLayout(1, 2, 10, 0));
        pRightKpi.setOpaque(false);
        pRightKpi.setPreferredSize(new Dimension(320, 74));

        lblSoLanKham = new JLabel("0 lần");
        lblTongChiPhi = new JLabel("0 đ");
        pRightKpi.add(taoMiniStat("SỐ LẦN ĐÃ KHÁM", lblSoLanKham, XuatPhieuUtil.COLOR_PRIMARY));
        pRightKpi.add(taoMiniStat("TỔNG CHI PHÍ", lblTongChiPhi, XuatPhieuUtil.COLOR_ACCENT));

        pHeaderBody.add(pLeftInfo, BorderLayout.CENTER);
        pHeaderBody.add(pRightKpi, BorderLayout.EAST);

        JPanel pTopWrap = new JPanel(new BorderLayout());
        pTopWrap.setOpaque(false);
        pTopWrap.setBorder(BorderFactory.createEmptyBorder(12, 14, 0, 14));
        pTopWrap.add(XuatPhieuUtil.taoCard("Hồ sơ Thú cưng & Chủ nuôi", pHeaderBody), BorderLayout.CENTER);
        add(pTopWrap, BorderLayout.NORTH);

        // 2. Giữa: Biểu đồ cân nặng + Lịch sử khám bệnh / Đơn thuốc
        bieuDoCanNang = new BieuDoCanNang();
        JPanel cardChart = XuatPhieuUtil.taoCard(
                "Biểu đồ biến động Cân nặng (kg)",
                "Theo dõi qua từng lần khám lâm sàng",
                null,
                bieuDoCanNang);

        modelLichSu = new DefaultTableModel(
                new String[]{"Mã PK", "Ngày khám", "Bác sĩ", "Cân (kg)", "Nhiệt (°C)", "Triệu chứng", "Chẩn đoán", "Phác đồ", "Tái khám", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLichSu = new JTable(modelLichSu);
        XuatPhieuUtil.lamDepBang(tblLichSu);
        XuatPhieuUtil.cauHinhCot(tblLichSu,
                new int[]{64, 128, 145, 76, 80, 185, 185, 195, 96, 124},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER,
                        SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER},
                true);
        tblLichSu.getColumnModel().getColumn(9).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblLichSu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLichSu.getSelectedRow() >= 0) {
                int r = tblLichSu.convertRowIndexToModel(tblLichSu.getSelectedRow());
                int maPK = (Integer) modelLichSu.getValueAt(r, 0);
                taiChiTietLanKham(maPK);
            }
        });
        JScrollPane scLichSu = XuatPhieuUtil.lamDepScroll(new JScrollPane(tblLichSu), false);

        modelChiTiet = new DefaultTableModel(
                new String[]{"Dịch vụ / Thuốc", "Loại", "SL", "ĐVT", "Thành tiền", "Liều dùng / Ghi chú"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = new JTable(modelChiTiet);
        XuatPhieuUtil.lamDepBang(tblChiTiet);
        XuatPhieuUtil.cauHinhCot(tblChiTiet,
                new int[]{180, 90, 48, 66, 108, 175},
                new int[]{SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.LEFT},
                true);
        tblChiTiet.getColumnModel().getColumn(1).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        JScrollPane scChiTiet = XuatPhieuUtil.lamDepScroll(new JScrollPane(tblChiTiet), false);

        JSplitPane splitBottom = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                XuatPhieuUtil.taoCard("Lịch sử khám bệnh", "Chọn dòng để xem chi tiết đơn thuốc", null, scLichSu),
                XuatPhieuUtil.taoCard("Thuốc & Dịch vụ đã dùng", scChiTiet));
        splitBottom.setResizeWeight(0.60);
        splitBottom.setDividerSize(8);
        splitBottom.setBorder(null);
        splitBottom.setOpaque(false);

        JSplitPane splitMain = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cardChart, splitBottom);
        splitMain.setResizeWeight(0.40);
        splitMain.setDividerSize(8);
        splitMain.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        splitMain.setOpaque(false);
        add(splitMain, BorderLayout.CENTER);

        // 3. Footer buttons
        JPanel pFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pFooter.setBackground(XuatPhieuUtil.COLOR_BG);
        pFooter.setBorder(BorderFactory.createEmptyBorder(0, 14, 4, 14));
        JButton btnLamMoi = XuatPhieuUtil.taoNutVien("Làm mới", "refresh");
        JButton btnInHoSo = XuatPhieuUtil.taoNut("Xem / In / Xuất Hồ sơ bệnh án (Word)", XuatPhieuUtil.COLOR_ACCENT, "print");
        JButton btnDong = XuatPhieuUtil.taoNutVien("Đóng", "clear");
        btnLamMoi.addActionListener(e -> taiDuLieu());
        btnInHoSo.addActionListener(e -> xuatHoSoBenhAn());
        btnDong.addActionListener(e -> dispose());
        pFooter.add(btnLamMoi);
        pFooter.add(btnInHoSo);
        pFooter.add(btnDong);
        add(pFooter, BorderLayout.SOUTH);
    }

    private JPanel taoMiniStat(String title, JLabel valLabel, Color accent) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(XuatPhieuUtil.COLOR_ALT_ROW);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(XuatPhieuUtil.COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel lTitle = new JLabel(title);
        lTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lTitle.setForeground(XuatPhieuUtil.COLOR_MUTED);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valLabel.setForeground(accent);

        p.add(lTitle);
        p.add(Box.createVerticalStrut(4));
        p.add(valLabel);
        return p;
    }

    private void taiDuLieu() {
        try (Connection conn = DBConnection.getConnection()) {
            String sqlInfo = "SELECT * FROM dbo.vw_HoSoThuCung WHERE MaTC = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlInfo)) {
                ps.setInt(1, maTC);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tenTC = str(rs.getNString("TenTC"));
                        loaiTC = str(rs.getNString("Loai"));
                        giong = str(rs.getNString("Giong"));
                        gioiTinh = str(rs.getNString("GioiTinh"));
                        Date ns = rs.getDate("NgaySinh");
                        ngaySinhStr = ns == null ? "Chưa rõ" : FMT_DATE.format(ns.toLocalDate());
                        BigDecimal cn = rs.getBigDecimal("CanNang");
                        canNangStr = cn == null ? "Chưa rõ" : cn + " kg";
                        mauLong = str(rs.getNString("MauLong"));
                        ghiChu = str(rs.getNString("GhiChu"));
                        tenChu = str(rs.getNString("TenChuNuoi"));
                        sdtChu = str(rs.getString("SDTChuNuoi"));
                        diaChiChu = str(rs.getNString("DiaChi"));

                        lblTenTC.setText("#" + maTC + " • " + tenTC);
                        lblLoaiBadge.setText(loaiTC + (giong.isEmpty() ? "" : " - " + giong));
                        lblChiTietTC.setText("Giới tính: " + gioiTinh
                                + "   •   Màu lông: " + (mauLong.isEmpty() ? "—" : mauLong)
                                + "   •   Ngày sinh: " + ngaySinhStr
                                + "   •   Cân nặng hiện tại: " + canNangStr);
                        lblChuNuoi.setText("Chủ nuôi: " + tenChu + "  •  SĐT: " + sdtChu
                                + (diaChiChu.isEmpty() ? "" : "  •  " + diaChiChu));

                        if (ghiChu.isEmpty()) {
                            pAlertGhiChu.setVisible(false);
                        } else {
                            pAlertGhiChu.setVisible(true);
                            lblGhiChu.setText("Lưu ý / Dị ứng: " + ghiChu);
                        }
                    }
                }
            }

            String sqlStat = """
                    SELECT
                        (SELECT COUNT(*) FROM dbo.PhieuKham WHERE MaTC = ?) AS SoLanKham,
                        (SELECT ISNULL(SUM(hd.ThanhToan), 0)
                         FROM dbo.HoaDon hd
                         INNER JOIN dbo.PhieuKham pk ON hd.MaPK = pk.MaPK
                         WHERE pk.MaTC = ? AND hd.TrangThai = N'Đã thanh toán') AS TongChiPhi
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlStat)) {
                ps.setInt(1, maTC);
                ps.setInt(2, maTC);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        lblSoLanKham.setText(rs.getInt("SoLanKham") + " lần");
                        lblTongChiPhi.setText(XuatPhieuUtil.formatTien(rs.getBigDecimal("TongChiPhi")));
                    }
                }
            }

            chartLabels.clear();
            chartWeights.clear();
            modelLichSu.setRowCount(0);

            String sqlHistory = """
                    SELECT pk.MaPK, pk.NgayKham, bs.HoTen AS TenBacSi,
                           pk.CanNangLucKham, pk.NhietDo, pk.TrieuChung, pk.ChanDoan,
                           pk.PhacDoDieuTri, pk.NgayTaiKham, pk.TrangThai
                    FROM dbo.PhieuKham pk
                    INNER JOIN dbo.BacSi bs ON pk.MaBS = bs.MaBS
                    WHERE pk.MaTC = ?
                    ORDER BY pk.NgayKham ASC, pk.MaPK ASC
                    """;
            List<Object[]> rowsDesc = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlHistory)) {
                ps.setInt(1, maTC);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Timestamp nk = rs.getTimestamp("NgayKham");
                        BigDecimal cn = rs.getBigDecimal("CanNangLucKham");
                        BigDecimal nd = rs.getBigDecimal("NhietDo");
                        Date tk = rs.getDate("NgayTaiKham");

                        if (nk != null && cn != null) {
                            chartLabels.add(FMT_SHORT.format(nk.toLocalDateTime()));
                            chartWeights.add(cn);
                        }

                        rowsDesc.add(0, new Object[]{
                                rs.getInt("MaPK"),
                                nk == null ? "" : FMT_DT.format(nk.toLocalDateTime()),
                                rs.getNString("TenBacSi"),
                                cn == null ? "—" : cn.toPlainString(),
                                nd == null ? "—" : nd.toPlainString(),
                                rs.getNString("TrieuChung"),
                                rs.getNString("ChanDoan"),
                                str(rs.getNString("PhacDoDieuTri")),
                                tk == null ? "" : FMT_DATE.format(tk.toLocalDate()),
                                rs.getNString("TrangThai")
                        });
                    }
                }
            }

            for (Object[] row : rowsDesc) {
                modelLichSu.addRow(row);
            }
            bieuDoCanNang.repaint();

            if (modelLichSu.getRowCount() > 0) {
                tblLichSu.setRowSelectionInterval(0, 0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải hồ sơ sức khỏe thú cưng:\n" + ex.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taiChiTietLanKham(int maPK) {
        String sql = """
                SELECT dv.TenDV, dv.Loai, ct.SoLuong, dv.DonViTinh, ct.ThanhTien, ct.LieuDungGhiChu
                FROM dbo.ChiTietPhieuKham ct
                INNER JOIN dbo.DichVuThuoc dv ON ct.MaDV = dv.MaDV
                WHERE ct.MaPK = ?
                ORDER BY ct.MaCT ASC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPK);
            modelChiTiet.setRowCount(0);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelChiTiet.addRow(new Object[]{
                            rs.getNString("TenDV"),
                            rs.getNString("Loai"),
                            rs.getInt("SoLuong"),
                            rs.getNString("DonViTinh"),
                            XuatPhieuUtil.formatTien(rs.getBigDecimal("ThanhTien")),
                            str(rs.getNString("LieuDungGhiChu"))
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải chi tiết lần khám:\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuatHoSoBenhAn() {
        StringBuilder sbRows = new StringBuilder();
        for (int r = 0; r < modelLichSu.getRowCount(); r++) {
            sbRows.append("<tr>")
                    .append("<td style='text-align:center'>#").append(modelLichSu.getValueAt(r, 0)).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 1)))).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 2)))).append("</td>")
                    .append("<td style='text-align:center'>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 3)))).append(" / ")
                    .append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 4)))).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 5)))).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 6)))).append("</td>")
                    .append("<td>").append(XuatPhieuUtil.escapeHtml(str(modelLichSu.getValueAt(r, 7)))).append("</td>")
                    .append("</tr>");
        }
        if (modelLichSu.getRowCount() == 0) {
            sbRows.append("<tr><td colspan='7' style='text-align:center;color:#64748b'>Thú cưng chưa có lần khám nào</td></tr>");
        }

        String statStr = "Tổng số lần khám: " + lblSoLanKham.getText() + " | Tổng chi phí đã thanh toán: " + lblTongChiPhi.getText();
        String html = """
                <html><head><meta charset='UTF-8'><style>
                body{font-family:'Segoe UI',Arial;font-size:13px;margin:18px;color:#1e293b;}
                h2{color:#0f766e;text-align:center;margin-bottom:4px;}
                .sub{text-align:center;color:#64748b;margin-bottom:14px;}
                table{width:100%;border-collapse:collapse;margin-top:10px;}
                th{background:#0f766e;color:white;padding:6px;border:1px solid #cbd5e1;}
                td{padding:6px;border:1px solid #cbd5e1;vertical-align:top;}
                </style></head><body>
                <h2>HỒ SƠ SỨC KHỎE TRỌN ĐỜI THÚ CƯNG - PETCARE</h2>
                <div class='sub'>""" + XuatPhieuUtil.escapeHtml(statStr) + """
                </div>
                <p><b>Thú cưng:</b> #""" + maTC + " - " + XuatPhieuUtil.escapeHtml(tenTC)
                + " (" + XuatPhieuUtil.escapeHtml(loaiTC) + " - " + XuatPhieuUtil.escapeHtml(giong) + ")"
                + " | <b>Giới tính:</b> " + XuatPhieuUtil.escapeHtml(gioiTinh)
                + " | <b>Ngày sinh:</b> " + XuatPhieuUtil.escapeHtml(ngaySinhStr)
                + " | <b>Cân nặng hiện tại:</b> " + XuatPhieuUtil.escapeHtml(canNangStr) + "</p>"
                + "<p><b>Chủ nuôi:</b> " + XuatPhieuUtil.escapeHtml(tenChu)
                + " | <b>SĐT:</b> " + XuatPhieuUtil.escapeHtml(sdtChu)
                + " | <b>Lưu ý/Dị ứng:</b> " + XuatPhieuUtil.escapeHtml(ghiChu.isEmpty() ? "Không có" : ghiChu) + "</p>"
                + "<h3>Lịch sử khám &amp; điều trị</h3>"
                + "<table><tr><th>Mã PK</th><th>Ngày khám</th><th>Bác sĩ</th><th>Cân (kg) / Nhiệt (°C)</th><th>Triệu chứng</th><th>Chẩn đoán</th><th>Phác đồ điều trị</th></tr>"
                + sbRows + "</table></body></html>";

        XuatPhieuUtil.moXemTruocVaIn(this, "Hồ sơ bệnh án - " + tenTC, html,
                "HoSoSucKhoe_" + XuatPhieuUtil.lamSachTenFile(tenTC) + "_TC" + maTC);
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    /** Biểu đồ đường (Area + Line Chart) biến động cân nặng với vùng đệm ngang chống chồng chữ. */
    private class BieuDoCanNang extends JPanel {
        BieuDoCanNang() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(700, 195));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            if (chartWeights.isEmpty()) {
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                g2.setFont(XuatPhieuUtil.FONT_BODY);
                String msg = "Chưa có dữ liệu cân nặng trong các phiếu khám của thú cưng này";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, Math.max(20, (w - fm.stringWidth(msg)) / 2), h / 2);
                g2.dispose();
                return;
            }

            int left = 64, right = 34, top = 28, bottom = 34;
            int cw = Math.max(20, w - left - right);
            int ch = Math.max(20, h - top - bottom);

            // Khoảng đệm bên trong để nhãn điểm đầu (vd 3.60 kg) không bao giờ chạm trục Y
            int padX = Math.min(46, Math.max(26, cw / 14));
            int plotLeft = left + padX;
            int plotW = Math.max(20, cw - padX * 2);

            double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
            for (BigDecimal bd : chartWeights) {
                double v = bd.doubleValue();
                if (v < min) min = v;
                if (v > max) max = v;
            }
            double span = max - min;
            if (span < 0.5) {
                min = Math.max(0, min - 0.4);
                max = max + 0.4;
            } else {
                min = Math.max(0, min - span * 0.18);
                max = max + span * 0.20;
            }

            // Đường lưới ngang nét đứt + mốc kg
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            BasicStroke dash = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f);
            for (int i = 0; i <= 4; i++) {
                int gy = top + ch - (ch * i / 4);
                g2.setColor(i == 0 ? XuatPhieuUtil.COLOR_INPUT_BORDER : new Color(226, 232, 240));
                g2.setStroke(i == 0 ? new BasicStroke(1.2f) : dash);
                g2.drawLine(left, gy, left + cw, gy);
                double val = min + (max - min) * i / 4.0;
                String lbl = String.format("%.1f kg", val);
                g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lbl, left - fm.stringWidth(lbl) - 8, gy + 4);
            }

            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(XuatPhieuUtil.COLOR_INPUT_BORDER);
            g2.drawLine(left, top, left, top + ch);

            int n = chartWeights.size();
            int[] xs = new int[n];
            int[] ys = new int[n];

            for (int i = 0; i < n; i++) {
                double val = chartWeights.get(i).doubleValue();
                xs[i] = (n == 1) ? (plotLeft + plotW / 2) : (plotLeft + (int) Math.round((double) i * plotW / (n - 1)));
                ys[i] = top + ch - (int) Math.round(((val - min) / (max - min)) * ch);
            }

            if (n > 1) {
                // Tô vùng gradient xanh ngọc mờ bên dưới đường biểu đồ
                Path2D area = new Path2D.Double();
                area.moveTo(xs[0], top + ch);
                for (int i = 0; i < n; i++) {
                    area.lineTo(xs[i], ys[i]);
                }
                area.lineTo(xs[n - 1], top + ch);
                area.closePath();
                g2.setPaint(new GradientPaint(
                        0, top, new Color(20, 184, 166, 56),
                        0, top + ch, new Color(20, 184, 166, 4)));
                g2.fill(area);

                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(xs, ys, n);
            }

            int step = n > 9 ? (int) Math.ceil(n / 8.0) : 1;
            for (int i = 0; i < n; i++) {
                g2.setColor(new Color(20, 184, 166, 45));
                g2.fillOval(xs[i] - 9, ys[i] - 9, 18, 18);

                g2.setColor(XuatPhieuUtil.COLOR_PRIMARY);
                g2.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(xs[i] - 5, ys[i] - 5, 10, 10);

                if (i % step == 0 || i == n - 1) {
                    g2.setColor(XuatPhieuUtil.COLOR_TEXT);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    String wStr = chartWeights.get(i).toPlainString() + " kg";
                    FontMetrics fmW = g2.getFontMetrics();
                    g2.drawString(wStr, xs[i] - fmW.stringWidth(wStr) / 2, Math.max(top - 4, ys[i] - 12));

                    g2.setColor(XuatPhieuUtil.COLOR_MUTED);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    FontMetrics fmD = g2.getFontMetrics();
                    g2.drawString(chartLabels.get(i), xs[i] - fmD.stringWidth(chartLabels.get(i)) / 2, top + ch + 18);
                }
            }
            g2.dispose();
        }
    }
}
