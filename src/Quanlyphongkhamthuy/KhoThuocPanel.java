package Quanlyphongkhamthuy;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Phân hệ Quản lý Kho thuốc, Nhà cung cấp, Phiếu nhập kho (tự cộng tồn + cập nhật HSD)
 * và Cảnh báo thuốc sắp hết hạn / tồn kho thấp với giao diện trực quan & tìm kiếm nhanh.
 */
public class KhoThuocPanel extends JPanel {

    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private record ComboItem(int id, String label) {
        @Override public String toString() { return label; }
    }

    private final int currentMaTK;
    private Runnable onDataChanged;

    // Nhà cung cấp
    private DefaultTableModel modelNCC;
    private JTable tblNCC;
    private JTextField txtTenNCC, txtSdtNCC, txtEmailNCC, txtDiaChiNCC;
    private Integer selMaNCC = null;

    // Cảnh báo HSD & Tồn thấp
    private DefaultTableModel modelCanhBao;
    private JTable tblCanhBao;
    private JLabel lblBadgeCanhBao;
    private JComboBox<String> cboCheDoKho;
    private Integer selMaDVCanhBao = null;
    private String selTenDVCanhBao = "";
    private String selMucCanhBao = "";

    // Phiếu nhập thuốc
    private DefaultTableModel modelPN;
    private JTable tblPN;
    private TableRowSorter<DefaultTableModel> sorterPN;
    private JTextField txtTimPN;
    private JComboBox<ComboItem> cboNccPN, cboThuocPN;
    private JSpinner spnSlNhap;
    private JTextField txtGiaNhap, txtSoLo, txtHsdPN, txtGhiChuPN;
    private JLabel lblDuKienTien;
    private Integer selMaPN = null;
    private final Map<Integer, int[]> pnRefs = new HashMap<>(); // MaPN -> {MaNCC, MaDV, SoLuongNhap}

    public KhoThuocPanel(int currentMaTK) {
        this.currentMaTK = currentMaTK;
        setLayout(new BorderLayout(12, 12));
        setBackground(XuatPhieuUtil.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        addControls();
    }

    public void setOnDataChanged(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
    }

    private void addControls() {
        // Nửa trên: Trái = Nhà cung cấp, Phải = Cảnh báo hết hạn / tồn thấp
        JPanel bodyNCC = new JPanel(new BorderLayout(10, 8));
        bodyNCC.setBackground(Color.WHITE);
        bodyNCC.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        modelNCC = new DefaultTableModel(new String[]{"Mã", "Tên nhà cung cấp", "SĐT", "Email", "Địa chỉ"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblNCC = new JTable(modelNCC);
        XuatPhieuUtil.lamDepBang(tblNCC);
        XuatPhieuUtil.cauHinhCot(tblNCC,
                new int[]{46, 175, 102, 145, 190},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT},
                true);
        tblNCC.setAutoCreateRowSorter(true);
        tblNCC.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblNCC.getSelectedRow() >= 0) {
                int r = tblNCC.convertRowIndexToModel(tblNCC.getSelectedRow());
                selMaNCC = (Integer) modelNCC.getValueAt(r, 0);
                txtTenNCC.setText(str(modelNCC.getValueAt(r, 1)));
                txtSdtNCC.setText(str(modelNCC.getValueAt(r, 2)));
                txtEmailNCC.setText(str(modelNCC.getValueAt(r, 3)));
                txtDiaChiNCC.setText(str(modelNCC.getValueAt(r, 4)));
            }
        });
        bodyNCC.add(XuatPhieuUtil.lamDepScroll(new JScrollPane(tblNCC), true), BorderLayout.CENTER);

        JPanel formNCC = new JPanel(new GridBagLayout());
        formNCC.setBackground(Color.WHITE);
        GridBagConstraints g1 = gbc();
        txtTenNCC = XuatPhieuUtil.taoOInput(14, "Tên công ty dược...");
        txtSdtNCC = XuatPhieuUtil.taoOInput(14, "Số điện thoại...");
        txtEmailNCC = XuatPhieuUtil.taoOInput(14, "Email liên hệ...");
        txtDiaChiNCC = XuatPhieuUtil.taoOInput(14, "Địa chỉ NCC...");
        themDong(formNCC, g1, 0, "Tên NCC (*):", txtTenNCC);
        themDong(formNCC, g1, 1, "Số ĐT (*):", txtSdtNCC);
        themDong(formNCC, g1, 2, "Email:", txtEmailNCC);
        themDong(formNCC, g1, 3, "Địa chỉ:", txtDiaChiNCC);

        JButton btnThemNCC = XuatPhieuUtil.taoNut("Thêm", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaNCC = XuatPhieuUtil.taoNut("Sửa", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnXoaNCC = XuatPhieuUtil.taoNut("Xóa", XuatPhieuUtil.COLOR_DANGER, "trash");
        JButton btnMoiNCC = XuatPhieuUtil.taoNutVien("Mới");
        btnThemNCC.addActionListener(e -> luuNCC(false));
        btnSuaNCC.addActionListener(e -> luuNCC(true));
        btnXoaNCC.addActionListener(e -> xoaNCC());
        btnMoiNCC.addActionListener(e -> {
            selMaNCC = null;
            txtTenNCC.setText("");
            txtSdtNCC.setText("");
            txtEmailNCC.setText("");
            txtDiaChiNCC.setText("");
            tblNCC.clearSelection();
        });
        JPanel bNCC = XuatPhieuUtil.taoHangNutDeu(2, 2, btnThemNCC, btnSuaNCC, btnXoaNCC, btnMoiNCC);
        g1.gridx = 0; g1.gridy = 4; g1.gridwidth = 2;
        formNCC.add(bNCC, g1);
        bodyNCC.add(XuatPhieuUtil.taoPanelFormScroll(formNCC, 295), BorderLayout.EAST);

        // Bảng cảnh báo HSD & tồn kho
        JPanel bodyCB = new JPanel(new BorderLayout(8, 8));
        bodyCB.setBackground(Color.WHITE);
        bodyCB.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        modelCanhBao = new DefaultTableModel(new String[]{"Mã", "Tên thuốc", "Tồn", "Hạn sử dụng", "Mức cảnh báo"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCanhBao = new JTable(modelCanhBao);
        XuatPhieuUtil.lamDepBang(tblCanhBao);
        XuatPhieuUtil.cauHinhCot(tblCanhBao,
                new int[]{44, 146, 48, 92, 158},
                new int[]{SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER},
                true);
        tblCanhBao.getColumnModel().getColumn(4).setCellRenderer(XuatPhieuUtil.taoBadgeRenderer());
        tblCanhBao.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCanhBao.getSelectedRow() >= 0) {
                int r = tblCanhBao.convertRowIndexToModel(tblCanhBao.getSelectedRow());
                selMaDVCanhBao = (Integer) modelCanhBao.getValueAt(r, 0);
                selTenDVCanhBao = str(modelCanhBao.getValueAt(r, 1));
                selMucCanhBao = str(modelCanhBao.getValueAt(r, 4));
                chonHoacThemCombo(cboThuocPN, selMaDVCanhBao, selTenDVCanhBao + " [Ngừng KD]");
            }
        });
        tblCanhBao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selMaDVCanhBao != null) {
                    chonHoacThemCombo(cboThuocPN, selMaDVCanhBao, selTenDVCanhBao + " [Ngừng KD]");
                    txtGiaNhap.requestFocus();
                }
            }
        });
        bodyCB.add(XuatPhieuUtil.lamDepScroll(new JScrollPane(tblCanhBao), true), BorderLayout.CENTER);

        JPanel botCB = new JPanel(new BorderLayout(6, 0));
        botCB.setOpaque(false);
        cboCheDoKho = new JComboBox<>(new String[]{"Tất cả tồn kho thuốc", "Chỉ thuốc cảnh báo"});
        XuatPhieuUtil.lamDepCombo(cboCheDoKho);
        cboCheDoKho.setPreferredSize(new Dimension(164, 30));
        cboCheDoKho.addActionListener(e -> taiCanhBao());
        JPanel pCbBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pCbBtns.setOpaque(false);
        JButton btnMoBanLai = XuatPhieuUtil.taoNutSoft("Mở bán lại", XuatPhieuUtil.COLOR_SUCCESS, new Color(220, 252, 231), "check");
        btnMoBanLai.setToolTipText("Kích hoạt lại thuốc đang Ngừng kinh doanh");
        btnMoBanLai.addActionListener(e -> moBanLaiThuoc());
        JButton btnTieuHuy = XuatPhieuUtil.taoNut("Tiêu hủy", XuatPhieuUtil.COLOR_DANGER, "trash");
        btnTieuHuy.setToolTipText("Tiêu hủy tồn kho về 0 và ngừng dùng thuốc đang chọn");
        btnTieuHuy.addActionListener(e -> tieuHuyThuocHetHan());
        pCbBtns.add(btnMoBanLai);
        pCbBtns.add(btnTieuHuy);
        botCB.add(cboCheDoKho, BorderLayout.WEST);
        botCB.add(pCbBtns, BorderLayout.EAST);
        bodyCB.add(botCB, BorderLayout.SOUTH);

        lblBadgeCanhBao = XuatPhieuUtil.taoBadgeNhan("0 cảnh báo", new Color(180, 83, 9), new Color(254, 243, 199));

        JSplitPane splitTop = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                XuatPhieuUtil.taoCard("1. Nhà cung cấp thuốc", bodyNCC),
                XuatPhieuUtil.taoCard("2. Tồn kho & Cảnh báo hết hạn", null, lblBadgeCanhBao, bodyCB));
        splitTop.setResizeWeight(0.58);
        splitTop.setDividerSize(8);
        splitTop.setBorder(null);
        splitTop.setOpaque(false);

        // Nửa dưới: Phiếu nhập kho thuốc
        JPanel bodyPN = new JPanel(new BorderLayout(12, 8));
        bodyPN.setBackground(Color.WHITE);
        bodyPN.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel pnlPNLeft = new JPanel(new BorderLayout(0, 8));
        pnlPNLeft.setOpaque(false);

        JPanel topPN = new JPanel(new BorderLayout(8, 0));
        topPN.setOpaque(false);

        JPanel topPNLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        topPNLeft.setOpaque(false);
        txtTimPN = XuatPhieuUtil.taoOInput(14, "Tìm thuốc, NCC, số lô...");
        txtTimPN.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { locPhieuNhap(); }
        });
        topPNLeft.add(new JLabel(XuatPhieuUtil.taoIcon("search", 15, XuatPhieuUtil.COLOR_MUTED)));
        topPNLeft.add(txtTimPN);

        JPanel topPNRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        topPNRight.setOpaque(false);
        JButton btnInPN = XuatPhieuUtil.taoNut("Xem / In Phiếu", XuatPhieuUtil.COLOR_ACCENT, "print");
        JButton btnCsvPN = XuatPhieuUtil.taoNut("Xuất CSV", XuatPhieuUtil.COLOR_SUCCESS, "export");
        JButton btnXoaPN = XuatPhieuUtil.taoNut("Xóa phiếu (hoàn tồn)", XuatPhieuUtil.COLOR_DANGER, "trash");
        btnInPN.addActionListener(e -> inPhieuNhap());
        btnCsvPN.addActionListener(e -> XuatPhieuUtil.xuatCsvTuBang(this, tblPN, "LichSu_NhapKhoThuoc"));
        btnXoaPN.addActionListener(e -> xoaPhieuNhap());
        topPNRight.add(btnInPN);
        topPNRight.add(btnCsvPN);
        topPNRight.add(btnXoaPN);

        topPN.add(topPNLeft, BorderLayout.WEST);
        topPN.add(topPNRight, BorderLayout.EAST);
        pnlPNLeft.add(topPN, BorderLayout.NORTH);

        modelPN = new DefaultTableModel(
                new String[]{"Mã PN", "Ngày nhập", "Nhà cung cấp", "Tên thuốc", "SL nhập", "Tồn kho", "Giá nhập", "Thành tiền", "Số lô", "Hạn sử dụng", "Người nhập", "Ghi chú"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPN = new JTable(modelPN);
        XuatPhieuUtil.lamDepBang(tblPN);
        XuatPhieuUtil.cauHinhCot(tblPN,
                new int[]{62, 114, 134, 144, 70, 66, 90, 98, 86, 86, 110, 140},
                new int[]{SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT,
                        SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.RIGHT, SwingConstants.CENTER,
                        SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT},
                true);
        sorterPN = new TableRowSorter<>(modelPN);
        tblPN.setRowSorter(sorterPN);
        tblPN.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPN.getSelectedRow() >= 0) {
                int r = tblPN.convertRowIndexToModel(tblPN.getSelectedRow());
                selMaPN = (Integer) modelPN.getValueAt(r, 0);
                int[] ref = pnRefs.get(selMaPN);
                if (ref != null) {
                    chonHoacThemCombo(cboNccPN, ref[0], str(modelPN.getValueAt(r, 2)) + " [Ngừng HT]");
                    chonHoacThemCombo(cboThuocPN, ref[1], str(modelPN.getValueAt(r, 3)) + " [Ngừng KD]");
                    spnSlNhap.setValue(ref[2]);
                }
                txtGiaNhap.setText(str(modelPN.getValueAt(r, 6)).replaceAll("[^0-9]", ""));
                txtSoLo.setText(str(modelPN.getValueAt(r, 8)));
                txtHsdPN.setText(str(modelPN.getValueAt(r, 9)));
                txtGhiChuPN.setText(str(modelPN.getValueAt(r, 11)));
                capNhatDuKienTien();
            }
        });
        pnlPNLeft.add(XuatPhieuUtil.lamDepScroll(new JScrollPane(tblPN), true), BorderLayout.CENTER);
        bodyPN.add(pnlPNLeft, BorderLayout.CENTER);

        // Form nhập kho ghép cặp gọn để không bao giờ cắt nút ở màn hình 1280x760
        JPanel formPN = new JPanel();
        formPN.setBackground(Color.WHITE);
        formPN.setLayout(new BoxLayout(formPN, BoxLayout.Y_AXIS));

        cboNccPN = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboNccPN);
        cboThuocPN = new JComboBox<>();
        XuatPhieuUtil.lamDepCombo(cboThuocPN);
        cboThuocPN.addActionListener(e -> {
            if (selMaPN == null) goiYGiaNhapGanNhat();
        });
        spnSlNhap = new JSpinner(new SpinnerNumberModel(10, 1, 9999, 1));
        XuatPhieuUtil.lamDepSpinner(spnSlNhap);
        txtGiaNhap = XuatPhieuUtil.taoOInput(10, "vd: 120000");
        txtSoLo = XuatPhieuUtil.taoOInput(10, "vd: LOT-01");
        txtHsdPN = XuatPhieuUtil.taoOInput(10, "dd/MM/yyyy");
        txtHsdPN.setText(FMT_DATE.format(LocalDate.now().plusMonths(12)));
        txtGhiChuPN = XuatPhieuUtil.taoOInput(16, "Ghi chú lô nhập...");

        spnSlNhap.addChangeListener(e -> capNhatDuKienTien());
        txtGiaNhap.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { capNhatDuKienTien(); }
        });

        formPN.add(taoFieldBlock("Nhà cung cấp (*):", cboNccPN));
        formPN.add(Box.createVerticalStrut(2));

        JPanel pThuocPick = new JPanel(new BorderLayout(6, 0));
        pThuocPick.setOpaque(false);
        pThuocPick.add(cboThuocPN, BorderLayout.CENTER);
        JButton btnThemThuocNhanh = XuatPhieuUtil.taoNutSoft("Mới", XuatPhieuUtil.COLOR_PRIMARY_DARK, XuatPhieuUtil.COLOR_PRIMARY_LIGHT, "plus");
        btnThemThuocNhanh.setToolTipText("Thêm nhanh thuốc mới vào danh mục để nhập kho");
        btnThemThuocNhanh.setPreferredSize(new Dimension(78, 30));
        btnThemThuocNhanh.addActionListener(e -> themThuocNhanh());
        pThuocPick.add(btnThemThuocNhanh, BorderLayout.EAST);
        formPN.add(taoFieldBlock("Thuốc nhập (*):", pThuocPick));
        formPN.add(Box.createVerticalStrut(2));

        JPanel rowSlGia = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        rowSlGia.setOpaque(false);
        rowSlGia.setAlignmentX(LEFT_ALIGNMENT);
        rowSlGia.add(taoFieldBlock("Số lượng (*):", spnSlNhap));
        rowSlGia.add(taoFieldBlock("Giá nhập VNĐ (*):", txtGiaNhap));
        formPN.add(rowSlGia);
        formPN.add(Box.createVerticalStrut(2));

        JPanel rowLoHsd = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        rowLoHsd.setOpaque(false);
        rowLoHsd.setAlignmentX(LEFT_ALIGNMENT);
        rowLoHsd.add(taoFieldBlock("Số lô:", txtSoLo));
        rowLoHsd.add(taoFieldBlock("Hạn SD (dd/MM/yyyy) (*):", txtHsdPN));
        formPN.add(rowLoHsd);
        formPN.add(Box.createVerticalStrut(2));

        formPN.add(taoFieldBlock("Ghi chú:", txtGhiChuPN));
        formPN.add(Box.createVerticalStrut(4));

        // Hộp hiển thị thành tiền dự kiến
        JPanel pSumBox = new JPanel(new BorderLayout()) {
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
        pSumBox.setOpaque(false);
        pSumBox.setAlignmentX(LEFT_ALIGNMENT);
        pSumBox.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        pSumBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lSumTitle = new JLabel("Thành tiền dự kiến:");
        lSumTitle.setFont(XuatPhieuUtil.FONT_SMALL);
        lSumTitle.setForeground(XuatPhieuUtil.COLOR_MUTED);
        lblDuKienTien = new JLabel("0 đ");
        lblDuKienTien.setFont(XuatPhieuUtil.FONT_BOLD);
        lblDuKienTien.setForeground(XuatPhieuUtil.COLOR_PRIMARY_DARK);
        pSumBox.add(lSumTitle, BorderLayout.WEST);
        pSumBox.add(lblDuKienTien, BorderLayout.EAST);
        formPN.add(pSumBox);
        formPN.add(Box.createVerticalStrut(4));

        JButton btnNhapKho = XuatPhieuUtil.taoNut("Nhập kho", XuatPhieuUtil.COLOR_PRIMARY, "plus");
        JButton btnSuaPN = XuatPhieuUtil.taoNut("Cập nhật", XuatPhieuUtil.COLOR_ACCENT, "edit");
        JButton btnMoiPN = XuatPhieuUtil.taoNutVien("Mới");
        btnNhapKho.addActionListener(e -> nhapKhoThuoc());
        btnSuaPN.addActionListener(e -> capNhatPhieuNhap());
        btnMoiPN.addActionListener(e -> lamMoiFormPN());
        JPanel pBtnPN = XuatPhieuUtil.taoHangNutDeu(1, 3, btnNhapKho, btnSuaPN, btnMoiPN);
        pBtnPN.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        formPN.add(pBtnPN);

        bodyPN.add(XuatPhieuUtil.taoPanelFormScroll(formPN, 355), BorderLayout.EAST);

        JSplitPane splitMain = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                splitTop,
                XuatPhieuUtil.taoCard("3. Lập Phiếu nhập kho & Cập nhật Hạn sử dụng", "Chọn dòng để sửa hoặc nhập lô mới (tự cộng tồn & cập nhật HSD)", null, bodyPN));
        splitMain.setResizeWeight(0.37);
        splitMain.setDividerSize(8);
        splitMain.setBorder(null);
        splitMain.setOpaque(false);
        add(splitMain, BorderLayout.CENTER);
    }

    private JPanel taoFieldBlock(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel lbl = new JLabel(label);
        lbl.setFont(XuatPhieuUtil.FONT_SMALL_BOLD);
        lbl.setForeground(XuatPhieuUtil.COLOR_TEXT);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void capNhatDuKienTien() {
        try {
            int sl = (Integer) spnSlNhap.getValue();
            String raw = txtGiaNhap.getText().trim().replace(".", "").replace(",", "");
            if (raw.isEmpty()) {
                lblDuKienTien.setText("0 đ");
                return;
            }
            BigDecimal gia = new BigDecimal(raw);
            lblDuKienTien.setText(XuatPhieuUtil.formatTien(gia.multiply(BigDecimal.valueOf(sl))));
        } catch (Exception ignored) {
            lblDuKienTien.setText("0 đ");
        }
    }

    private void locPhieuNhap() {
        String kw = txtTimPN.getText().trim();
        if (kw.isEmpty()) {
            sorterPN.setRowFilter(null);
        } else {
            sorterPN.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(kw)));
        }
    }

    public void focusTimKiem() {
        if (txtTimPN != null) {
            txtTimPN.requestFocusInWindow();
            txtTimPN.selectAll();
        }
    }

    public void taiDuLieu() {
        taiNhaCungCap();
        taiThuocCombo();
        taiCanhBao();
        taiPhieuNhap();
    }

    private void taiNhaCungCap() {
        Integer prevId = selMaNCC;
        String sql = "SELECT MaNCC, TenNCC, SoDienThoai, Email, DiaChi FROM dbo.NhaCungCap WHERE TrangThai = 1 ORDER BY MaNCC ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaNCC = null;
            modelNCC.setRowCount(0);
            cboNccPN.removeAllItems();
            while (rs.next()) {
                int id = rs.getInt("MaNCC");
                String ten = rs.getNString("TenNCC");
                modelNCC.addRow(new Object[]{id, ten, rs.getString("SoDienThoai"), str(rs.getString("Email")), str(rs.getNString("DiaChi"))});
                cboNccPN.addItem(new ComboItem(id, id + " - " + ten));
            }
            chonDongTheoId(tblNCC, modelNCC, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải Nhà cung cấp", ex);
        }
    }

    private void taiThuocCombo() {
        String sql = "SELECT MaDV, TenDV, DonViTinh, SoLuongTon FROM dbo.DichVuThuoc WHERE Loai = N'Thuốc' AND TrangThai = 1 ORDER BY TenDV ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            cboThuocPN.removeAllItems();
            while (rs.next()) {
                int id = rs.getInt("MaDV");
                cboThuocPN.addItem(new ComboItem(id,
                        rs.getNString("TenDV") + " (Tồn: " + rs.getInt("SoLuongTon") + " " + rs.getNString("DonViTinh") + ")"));
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi tải danh sách thuốc", ex);
        }
    }

    private void taiCanhBao() {
        boolean chiCanhBao = cboCheDoKho != null && "Chỉ thuốc cảnh báo".equals(cboCheDoKho.getSelectedItem());
        String sql = chiCanhBao
                ? "SELECT MaDV, TenDV, SoLuongTon, HanSuDung, MucCanhBao FROM dbo.vw_ThuocCanhBao ORDER BY HanSuDung ASC, SoLuongTon ASC"
                : """
                  SELECT MaDV, TenDV, ISNULL(SoLuongTon, 0) AS SoLuongTon, HanSuDung,
                         CASE
                             WHEN TrangThai = 0 THEN N'Ngừng kinh doanh'
                             WHEN HanSuDung IS NOT NULL AND HanSuDung < CAST(GETDATE() AS DATE) THEN N'Đã hết hạn'
                             WHEN HanSuDung IS NOT NULL AND HanSuDung <= DATEADD(DAY, 30, CAST(GETDATE() AS DATE)) AND ISNULL(SoLuongTon, 0) <= 10 THEN N'Sắp hết hạn & Tồn thấp'
                             WHEN HanSuDung IS NOT NULL AND HanSuDung <= DATEADD(DAY, 30, CAST(GETDATE() AS DATE)) THEN N'Sắp hết hạn'
                             WHEN ISNULL(SoLuongTon, 0) <= 10 THEN N'Tồn kho thấp'
                             ELSE N'Còn hàng'
                         END AS MucCanhBao
                  FROM dbo.DichVuThuoc
                  WHERE Loai = N'Thuốc'
                  ORDER BY TrangThai DESC, ISNULL(SoLuongTon, 0) ASC, TenDV ASC
                  """;
        try (Connection conn = DBConnection.getConnection()) {
            selMaDVCanhBao = null;
            selTenDVCanhBao = "";
            selMucCanhBao = "";
            modelCanhBao.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date hsd = rs.getDate("HanSuDung");
                    modelCanhBao.addRow(new Object[]{
                            rs.getInt("MaDV"),
                            rs.getNString("TenDV"),
                            rs.getInt("SoLuongTon"),
                            hsd == null ? "—" : FMT_DATE.format(hsd.toLocalDate()),
                            rs.getNString("MucCanhBao")
                    });
                }
            }
            int soCanhBao = 0;
            try (PreparedStatement psCnt = conn.prepareStatement("SELECT COUNT(*) FROM dbo.vw_ThuocCanhBao");
                 ResultSet rsCnt = psCnt.executeQuery()) {
                if (rsCnt.next()) soCanhBao = rsCnt.getInt(1);
            }
            lblBadgeCanhBao.setText(soCanhBao + " cảnh báo");
        } catch (SQLException ex) {
            baoLoi("Lỗi tải danh sách tồn kho & cảnh báo thuốc", ex);
        }
    }

    private void taiPhieuNhap() {
        Integer prevId = selMaPN;
        String sql = """
                SELECT pn.MaPN, pn.MaNCC, pn.MaDV, pn.NgayNhap, ncc.TenNCC, dv.TenDV, pn.SoLuongNhap, dv.DonViTinh,
                       ISNULL(dv.SoLuongTon, 0) AS TonHienTai,
                       pn.GiaNhap, pn.ThanhTien, pn.SoLo, pn.HanSuDung, ISNULL(tk.HoTenHienThi, N'Hệ thống') AS NguoiNhap, pn.GhiChu
                FROM dbo.PhieuNhapThuoc pn
                INNER JOIN dbo.NhaCungCap ncc ON pn.MaNCC = ncc.MaNCC
                INNER JOIN dbo.DichVuThuoc dv ON pn.MaDV = dv.MaDV
                LEFT JOIN dbo.TaiKhoan tk ON pn.MaTK = tk.MaTK
                ORDER BY pn.NgayNhap DESC, pn.MaPN DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            selMaPN = null;
            modelPN.setRowCount(0);
            pnRefs.clear();
            while (rs.next()) {
                int maPN = rs.getInt("MaPN");
                int slNhap = rs.getInt("SoLuongNhap");
                pnRefs.put(maPN, new int[]{rs.getInt("MaNCC"), rs.getInt("MaDV"), slNhap});
                Timestamp nn = rs.getTimestamp("NgayNhap");
                Date hsd = rs.getDate("HanSuDung");
                String dvt = rs.getNString("DonViTinh");
                modelPN.addRow(new Object[]{
                        maPN,
                        nn == null ? "" : FMT_DT.format(nn.toLocalDateTime()),
                        rs.getNString("TenNCC"),
                        rs.getNString("TenDV"),
                        slNhap + " " + dvt,
                        rs.getInt("TonHienTai") + " " + dvt,
                        XuatPhieuUtil.formatTien(rs.getBigDecimal("GiaNhap")),
                        XuatPhieuUtil.formatTien(rs.getBigDecimal("ThanhTien")),
                        str(rs.getString("SoLo")),
                        hsd == null ? "" : FMT_DATE.format(hsd.toLocalDate()),
                        rs.getNString("NguoiNhap"),
                        str(rs.getNString("GhiChu"))
                });
            }
            chonDongTheoId(tblPN, modelPN, prevId);
        } catch (SQLException ex) {
            baoLoi("Lỗi tải lịch sử nhập kho", ex);
        }
    }

    private void luuNCC(boolean isUpdate) {
        String ten = txtTenNCC.getText().trim();
        String sdt = txtSdtNCC.getText().trim();
        String email = txtEmailNCC.getText().trim();
        if (ten.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên nhà cung cấp và Số điện thoại.");
            return;
        }
        if (!XuatPhieuUtil.hopLeSoDienThoai(sdt)) {
            JOptionPane.showMessageDialog(this, "Số điện thoại nhà cung cấp không hợp lệ (9-15 chữ số).");
            return;
        }
        if (!XuatPhieuUtil.hopLeEmail(email)) {
            JOptionPane.showMessageDialog(this, "Địa chỉ Email không đúng định dạng.");
            return;
        }
        if (isUpdate && selMaNCC == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn nhà cung cấp cần sửa.");
            return;
        }
        String sql = isUpdate
                ? "UPDATE dbo.NhaCungCap SET TenNCC=?, SoDienThoai=?, Email=?, DiaChi=? WHERE MaNCC=?"
                : "INSERT INTO dbo.NhaCungCap (TenNCC, SoDienThoai, Email, DiaChi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, ten);
            ps.setString(2, sdt);
            ps.setString(3, nullIfEmpty(email));
            ps.setNString(4, nullIfEmpty(txtDiaChiNCC.getText()));
            if (isUpdate) ps.setInt(5, selMaNCC);
            ps.executeUpdate();
            taiNhaCungCap();
            JOptionPane.showMessageDialog(this, "Lưu nhà cung cấp thành công!");
        } catch (SQLException ex) {
            baoLoi("Không lưu được nhà cung cấp (kiểm tra trùng tên NCC)", ex);
        }
    }

    private void xoaNCC() {
        if (selMaNCC == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn nhà cung cấp cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa nhà cung cấp \"" + txtTenNCC.getText().trim() + "\" (Mã #" + selMaNCC + ")?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.NhaCungCap WHERE MaNCC = ?")) {
            ps.setInt(1, selMaNCC);
            ps.executeUpdate();
            selMaNCC = null;
            txtTenNCC.setText("");
            txtSdtNCC.setText("");
            txtEmailNCC.setText("");
            txtDiaChiNCC.setText("");
            taiNhaCungCap();
        } catch (SQLException ex) {
            baoLoi("Không thể xóa nhà cung cấp đã có phiếu nhập kho", ex);
        }
    }

    private void nhapKhoThuoc() {
        ComboItem ncc = (ComboItem) cboNccPN.getSelectedItem();
        ComboItem thuoc = (ComboItem) cboThuocPN.getSelectedItem();
        if (ncc == null || thuoc == null || txtGiaNhap.getText().trim().isEmpty() || txtHsdPN.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhà cung cấp, Thuốc, Giá nhập và Hạn sử dụng.");
            return;
        }
        int sl = (Integer) spnSlNhap.getValue();
        BigDecimal giaNhap;
        try {
            giaNhap = new BigDecimal(txtGiaNhap.getText().trim().replace(".", "").replace(",", ""));
            if (giaNhap.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá nhập phải là số không âm.");
            return;
        }
        LocalDate hsd;
        try {
            hsd = LocalDate.parse(txtHsdPN.getText().trim(), FMT_DATE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hạn sử dụng phải đúng định dạng dd/MM/yyyy.");
            return;
        }
        if (hsd.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "Không thể nhập lô thuốc có Hạn sử dụng (" + FMT_DATE.format(hsd) + ") đã hết hạn!",
                    "Hạn sử dụng không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (!xacNhanGiaNhapHopLe(conn, thuoc.id(), giaNhap)) return;
            conn.setAutoCommit(false);
            try {
                String sqlIns = """
                        INSERT INTO dbo.PhieuNhapThuoc (MaNCC, MaDV, MaTK, NgayNhap, SoLuongNhap, GiaNhap, SoLo, HanSuDung, GhiChu)
                        VALUES (?, ?, ?, SYSDATETIME(), ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlIns)) {
                    ps.setInt(1, ncc.id());
                    ps.setInt(2, thuoc.id());
                    ps.setInt(3, currentMaTK);
                    ps.setInt(4, sl);
                    ps.setBigDecimal(5, giaNhap);
                    ps.setString(6, nullIfEmpty(txtSoLo.getText()));
                    ps.setDate(7, Date.valueOf(hsd));
                    ps.setNString(8, nullIfEmpty(txtGhiChuPN.getText()));
                    ps.executeUpdate();
                }

                String sqlUpd = "UPDATE dbo.DichVuThuoc SET SoLuongTon = ISNULL(SoLuongTon, 0) + ?, HanSuDung = ?, TrangThai = 1 WHERE MaDV = ? AND Loai = N'Thuốc'";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                    ps.setInt(1, sl);
                    ps.setDate(2, Date.valueOf(hsd));
                    ps.setInt(3, thuoc.id());
                    ps.executeUpdate();
                }

                conn.commit();
                txtGiaNhap.setText("");
                txtSoLo.setText("");
                txtGhiChuPN.setText("");
                capNhatDuKienTien();
                taiDuLieu();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Nhập kho thành công! Đã cộng +" + sl + " vào tồn kho và cập nhật Hạn sử dụng.");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi nhập kho thuốc", ex);
        }
    }

    private void capNhatPhieuNhap() {
        if (selMaPN == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một phiếu nhập trong bảng trước khi cập nhật.");
            return;
        }
        ComboItem ncc = (ComboItem) cboNccPN.getSelectedItem();
        ComboItem thuoc = (ComboItem) cboThuocPN.getSelectedItem();
        if (ncc == null || thuoc == null || txtGiaNhap.getText().trim().isEmpty() || txtHsdPN.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Nhà cung cấp, Thuốc, Giá nhập và Hạn sử dụng.");
            return;
        }
        int newSl = (Integer) spnSlNhap.getValue();
        BigDecimal giaNhap;
        try {
            giaNhap = new BigDecimal(txtGiaNhap.getText().trim().replace(".", "").replace(",", ""));
            if (giaNhap.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá nhập phải là số không âm.");
            return;
        }
        LocalDate hsd;
        try {
            hsd = LocalDate.parse(txtHsdPN.getText().trim(), FMT_DATE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hạn sử dụng phải đúng định dạng dd/MM/yyyy.");
            return;
        }
        if (hsd.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "Không thể nhập lô thuốc có Hạn sử dụng (" + FMT_DATE.format(hsd) + ") đã hết hạn!",
                    "Hạn sử dụng không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (!xacNhanGiaNhapHopLe(conn, thuoc.id(), giaNhap)) return;
            conn.setAutoCommit(false);
            try {
                int oldMaDV, oldSl;
                try (PreparedStatement ps = conn.prepareStatement("SELECT MaDV, SoLuongNhap FROM dbo.PhieuNhapThuoc WHERE MaPN = ?")) {
                    ps.setInt(1, selMaPN);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return;
                        }
                        oldMaDV = rs.getInt("MaDV");
                        oldSl = rs.getInt("SoLuongNhap");
                    }
                }

                if (oldMaDV == thuoc.id()) {
                    int diff = newSl - oldSl;
                    int tonHienTai = layTonKho(conn, oldMaDV);
                    if (tonHienTai + diff < 0) {
                        throw new SQLException("Không thể giảm số lượng nhập xuống " + newSl
                                + " vì đã sử dụng " + (oldSl - tonHienTai) + " đơn vị.");
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE dbo.DichVuThuoc SET SoLuongTon = ISNULL(SoLuongTon, 0) + ?, HanSuDung = ?, TrangThai = CASE WHEN ISNULL(SoLuongTon, 0) + ? > 0 THEN 1 ELSE TrangThai END WHERE MaDV = ?")) {
                        ps.setInt(1, diff);
                        ps.setDate(2, Date.valueOf(hsd));
                        ps.setInt(3, diff);
                        ps.setInt(4, thuoc.id());
                        ps.executeUpdate();
                    }
                } else {
                    int tonCu = layTonKho(conn, oldMaDV);
                    if (tonCu < oldSl) {
                        throw new SQLException("Không thể đổi sang thuốc khác vì thuốc cũ chỉ còn tồn " + tonCu
                                + " (nhỏ hơn số lượng đã nhập " + oldSl + ").");
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE dbo.DichVuThuoc SET SoLuongTon = SoLuongTon - ? WHERE MaDV = ?")) {
                        ps.setInt(1, oldSl);
                        ps.setInt(2, oldMaDV);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE dbo.DichVuThuoc SET SoLuongTon = ISNULL(SoLuongTon, 0) + ?, HanSuDung = ?, TrangThai = 1 WHERE MaDV = ?")) {
                        ps.setInt(1, newSl);
                        ps.setDate(2, Date.valueOf(hsd));
                        ps.setInt(3, thuoc.id());
                        ps.executeUpdate();
                    }
                }

                String sqlUpdPN = """
                        UPDATE dbo.PhieuNhapThuoc
                        SET MaNCC = ?, MaDV = ?, SoLuongNhap = ?, GiaNhap = ?, SoLo = ?, HanSuDung = ?, GhiChu = ?
                        WHERE MaPN = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdPN)) {
                    ps.setInt(1, ncc.id());
                    ps.setInt(2, thuoc.id());
                    ps.setInt(3, newSl);
                    ps.setBigDecimal(4, giaNhap);
                    ps.setString(5, nullIfEmpty(txtSoLo.getText()));
                    ps.setDate(6, Date.valueOf(hsd));
                    ps.setNString(7, nullIfEmpty(txtGhiChuPN.getText()));
                    ps.setInt(8, selMaPN);
                    ps.executeUpdate();
                }
                if (oldMaDV != thuoc.id()) {
                    dongBoHanSuDung(conn, oldMaDV);
                }

                conn.commit();
                taiDuLieu();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Cập nhật phiếu nhập #" + selMaPN + " thành công!");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi cập nhật phiếu nhập", ex);
        }
    }

    private void dongBoHanSuDung(Connection conn, int maDV) throws SQLException {
        String sql = """
                UPDATE dbo.DichVuThuoc
                SET HanSuDung = (
                    SELECT TOP 1 HanSuDung FROM dbo.PhieuNhapThuoc
                    WHERE MaDV = ? ORDER BY NgayNhap DESC, MaPN DESC
                )
                WHERE MaDV = ? AND EXISTS (SELECT 1 FROM dbo.PhieuNhapThuoc WHERE MaDV = ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDV);
            ps.setInt(2, maDV);
            ps.setInt(3, maDV);
            ps.executeUpdate();
        }
    }

    private int layTonKho(Connection conn, int maDV) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT ISNULL(SoLuongTon, 0) FROM dbo.DichVuThuoc WHERE MaDV = ?")) {
            ps.setInt(1, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private boolean xacNhanGiaNhapHopLe(Connection conn, int maDV, BigDecimal giaNhap) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT TenDV, DonGia FROM dbo.DichVuThuoc WHERE MaDV = ?")) {
            ps.setInt(1, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal giaBan = rs.getBigDecimal("DonGia");
                    if (giaBan != null && giaBan.compareTo(BigDecimal.ZERO) > 0 && giaNhap.compareTo(giaBan) >= 0) {
                        int ok = JOptionPane.showConfirmDialog(this,
                                "Cảnh báo: Giá nhập (" + XuatPhieuUtil.formatTien(giaNhap) + ") đang >= Giá bán hiện tại ("
                                        + XuatPhieuUtil.formatTien(giaBan) + ") của \"" + rs.getNString("TenDV") + "\".\n"
                                        + "Bạn có chắc chắn muốn tiếp tục với mức giá nhập này?",
                                "Kiểm tra giá nhập", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        return ok == JOptionPane.YES_OPTION;
                    }
                }
            }
        }
        return true;
    }

    private void goiYGiaNhapGanNhat() {
        ComboItem thuoc = (ComboItem) cboThuocPN.getSelectedItem();
        if (thuoc == null) return;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT TOP 1 GiaNhap FROM dbo.PhieuNhapThuoc WHERE MaDV = ? ORDER BY NgayNhap DESC, MaPN DESC")) {
            ps.setInt(1, thuoc.id());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtGiaNhap.setText(rs.getBigDecimal(1).toPlainString());
                } else {
                    txtGiaNhap.setText("");
                }
                capNhatDuKienTien();
            }
        } catch (SQLException ignored) {
        }
    }

    private void themThuocNhanh() {
        JTextField txtTen = XuatPhieuUtil.taoOInput(20, "vd: Thuốc tẩy giun Drontal...");
        JTextField txtDvt = XuatPhieuUtil.taoOInput(12, "vd: Viên, Lọ, Gói, Vỉ...");
        JTextField txtGiaBan = XuatPhieuUtil.taoOInput(12, "vd: 50000");
        JTextField txtMoTa = XuatPhieuUtil.taoOInput(20, "Công dụng / ghi chú...");

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = gbc();
        themDong(p, g, 0, "Tên thuốc (*):", txtTen);
        themDong(p, g, 1, "Đơn vị tính (*):", txtDvt);
        themDong(p, g, 2, "Giá bán VNĐ (*):", txtGiaBan);
        themDong(p, g, 3, "Mô tả:", txtMoTa);

        int res = JOptionPane.showConfirmDialog(this, p, "Thêm nhanh Thuốc mới vào danh mục",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String ten = txtTen.getText().trim();
        String dvt = txtDvt.getText().trim();
        String giaRaw = txtGiaBan.getText().trim();
        String moTa = txtMoTa.getText().trim();
        if (ten.isEmpty() || dvt.isEmpty() || giaRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Tên thuốc, Đơn vị tính và Giá bán!");
            return;
        }
        BigDecimal giaBan = null;
        try {
            giaBan = XuatPhieuUtil.parseTien(giaRaw);
        } catch (NumberFormatException ignored) { }
        if (giaBan == null || giaBan.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this, "Giá bán VNĐ không hợp lệ (phải là số > 0)!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sqlCheck = "SELECT TOP 1 MaDV, TrangThai FROM dbo.DichVuThuoc WHERE LOWER(TenDV) = LOWER(?) AND Loai = N'Thuốc'";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setNString(1, ten);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        int existingId = rs.getInt("MaDV");
                        boolean active = rs.getInt("TrangThai") == 1;
                        if (active) {
                            chonComboTheoId(cboThuocPN, existingId);
                            JOptionPane.showMessageDialog(this, "Thuốc \"" + ten + "\" đã có sẵn trong danh mục và đã được chọn sẵn.");
                            return;
                        }
                        int reactivate = JOptionPane.showConfirmDialog(this,
                                "Thuốc \"" + ten + "\" từng tồn tại và đang ở trạng thái Ngừng kinh doanh.\nKích hoạt lại để nhập lô mới?",
                                "Kích hoạt lại thuốc", JOptionPane.YES_NO_OPTION);
                        if (reactivate != JOptionPane.YES_OPTION) return;
                        try (PreparedStatement psAct = conn.prepareStatement(
                                "UPDATE dbo.DichVuThuoc SET TrangThai = 1, DonViTinh = ?, DonGia = ?, MoTa = ? WHERE MaDV = ?")) {
                            psAct.setNString(1, dvt);
                            psAct.setBigDecimal(2, giaBan);
                            psAct.setNString(3, moTa);
                            psAct.setInt(4, existingId);
                            psAct.executeUpdate();
                        }
                        taiThuocCombo();
                        chonComboTheoId(cboThuocPN, existingId);
                        if (onDataChanged != null) onDataChanged.run();
                        JOptionPane.showMessageDialog(this, "Đã kích hoạt lại thuốc \"" + ten + "\"!");
                        return;
                    }
                }
            }

            String sqlIns = "INSERT INTO dbo.DichVuThuoc (TenDV, Loai, DonViTinh, DonGia, SoLuongTon, HanSuDung, MoTa, TrangThai) VALUES (?, N'Thuốc', ?, ?, 0, NULL, ?, 1)";
            int newId = -1;
            try (PreparedStatement psIns = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                psIns.setNString(1, ten);
                psIns.setNString(2, dvt);
                psIns.setBigDecimal(3, giaBan);
                psIns.setNString(4, moTa);
                psIns.executeUpdate();
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) newId = keys.getInt(1);
                }
            }
            taiThuocCombo();
            if (newId > 0) chonComboTheoId(cboThuocPN, newId);
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Đã thêm thuốc mới \"" + ten + "\"! Bạn có thể nhập số lượng & giá nhập ngay bây giờ.");
        } catch (SQLException ex) {
            baoLoi("Không thể thêm thuốc mới", ex);
        }
    }

    private void moBanLaiThuoc() {
        if (selMaDVCanhBao == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một thuốc đang Ngừng kinh doanh trong bảng Tồn kho để mở bán lại.");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            Date hsd = null;
            int ton = 0;
            boolean active = true;
            try (PreparedStatement ps = conn.prepareStatement("SELECT SoLuongTon, HanSuDung, TrangThai FROM dbo.DichVuThuoc WHERE MaDV = ?")) {
                ps.setInt(1, selMaDVCanhBao);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    ton = rs.getInt("SoLuongTon");
                    hsd = rs.getDate("HanSuDung");
                    active = rs.getBoolean("TrangThai");
                }
            }
            if (active) {
                JOptionPane.showMessageDialog(this, "Thuốc \"" + selTenDVCanhBao + "\" hiện đang ở trạng thái kinh doanh bình thường.");
                return;
            }
            if (hsd != null && hsd.toLocalDate().isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Thuốc \"" + selTenDVCanhBao + "\" đã hết hạn sử dụng (" + FMT_DATE.format(hsd.toLocalDate()) + ").\n"
                                + "Vui lòng lập Phiếu nhập lô mới với hạn sử dụng mới ở bảng dưới — hệ thống sẽ tự mở bán lại.",
                        "Cần nhập lô mới", JOptionPane.WARNING_MESSAGE);
                chonHoacThemCombo(cboThuocPN, selMaDVCanhBao, selTenDVCanhBao + " [Ngừng KD]");
                txtGiaNhap.requestFocus();
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET TrangThai = 1 WHERE MaDV = ?")) {
                ps.setInt(1, selMaDVCanhBao);
                ps.executeUpdate();
            }
            taiDuLieu();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Đã mở bán lại \"" + selTenDVCanhBao + "\" (Tồn hiện tại: " + ton + ").");
        } catch (SQLException ex) {
            baoLoi("Không thể mở bán lại thuốc", ex);
        }
    }

    private void tieuHuyThuocHetHan() {
        if (selMaDVCanhBao == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một thuốc trong bảng Cảnh báo để tiêu hủy / ngừng dùng.");
            return;
        }
        String extraNote = "Đã hết hạn".equals(selMucCanhBao)
                ? "Thuốc này đã hết hạn sử dụng."
                : "Lưu ý: Thuốc này đang ở trạng thái \"" + selMucCanhBao + "\" (chưa hết hạn).";
        int confirm = JOptionPane.showConfirmDialog(this,
                extraNote + "\nXác nhận tiêu hủy & ngừng sử dụng \"" + selTenDVCanhBao + "\" (Mã #" + selMaDVCanhBao + ")?\n"
                        + "• Tồn kho sẽ được đưa về 0 và ẩn khỏi danh sách cảnh báo / kê đơn.\n"
                        + "• Có thể bật lại sau tại mục Bác sĩ & Dịch vụ (bộ lọc Ngừng kinh doanh).",
                "Xác nhận tiêu hủy / ngừng dùng thuốc", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE dbo.DichVuThuoc SET SoLuongTon = 0, TrangThai = 0 WHERE MaDV = ? AND Loai = N'Thuốc'")) {
            ps.setInt(1, selMaDVCanhBao);
            ps.executeUpdate();
            selMaDVCanhBao = null;
            selTenDVCanhBao = "";
            selMucCanhBao = "";
            taiDuLieu();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Đã tiêu hủy và ẩn thuốc khỏi danh sách cảnh báo.");
        } catch (SQLException ex) {
            baoLoi("Không thể xử lý thuốc", ex);
        }
    }

    private void lamMoiFormPN() {
        selMaPN = null;
        tblPN.clearSelection();
        taiThuocCombo();
        spnSlNhap.setValue(10);
        txtSoLo.setText("");
        txtHsdPN.setText(FMT_DATE.format(LocalDate.now().plusMonths(12)));
        txtGhiChuPN.setText("");
        goiYGiaNhapGanNhat();
    }

    private void xoaPhieuNhap() {
        if (selMaPN == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn phiếu nhập cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa phiếu nhập #" + selMaPN + " và trừ lại số lượng đã nhập khỏi tồn kho?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int maDV, slNhap, tonHienTai;
                String sqlGet = """
                        SELECT pn.MaDV, pn.SoLuongNhap, ISNULL(dv.SoLuongTon, 0) AS Ton
                        FROM dbo.PhieuNhapThuoc pn
                        INNER JOIN dbo.DichVuThuoc dv ON pn.MaDV = dv.MaDV
                        WHERE pn.MaPN = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlGet)) {
                    ps.setInt(1, selMaPN);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return;
                        }
                        maDV = rs.getInt("MaDV");
                        slNhap = rs.getInt("SoLuongNhap");
                        tonHienTai = rs.getInt("Ton");
                    }
                }

                if (tonHienTai < slNhap) {
                    throw new SQLException("Không thể hoàn tồn vì tồn kho hiện tại (" + tonHienTai
                            + ") nhỏ hơn số lượng đã nhập (" + slNhap + ").");
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE dbo.DichVuThuoc SET SoLuongTon = SoLuongTon - ? WHERE MaDV = ?")) {
                    ps.setInt(1, slNhap);
                    ps.setInt(2, maDV);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.PhieuNhapThuoc WHERE MaPN = ?")) {
                    ps.setInt(1, selMaPN);
                    ps.executeUpdate();
                }
                dongBoHanSuDung(conn, maDV);

                conn.commit();
                lamMoiFormPN();
                taiDuLieu();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Đã xóa phiếu nhập và hoàn lại tồn kho.");
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            baoLoi("Không thể xóa phiếu nhập", ex);
        }
    }

    private void inPhieuNhap() {
        int viewRow = tblPN.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu nhập kho để xem/in.");
            return;
        }
        int r = tblPN.convertRowIndexToModel(viewRow);
        int maPN = (Integer) modelPN.getValueAt(r, 0);
        String html = """
                <html><head><meta charset='UTF-8'><style>
                body{font-family:'Segoe UI',Arial;font-size:13px;margin:20px;color:#1e293b;}
                h2{color:#0f766e;text-align:center;}
                table{width:100%;border-collapse:collapse;margin-top:12px;}
                th{background:#0f766e;color:white;padding:7px;border:1px solid #cbd5e1;}
                td{padding:7px;border:1px solid #cbd5e1;}
                </style></head><body>
                <h2>PHIẾU NHẬP KHO THUỐC - PHÒNG KHÁM THÚ Y PETCARE</h2>
                <p><b>Số phiếu nhập:</b> PN#""" + maPN
                + " | <b>Ngày nhập:</b> " + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 1))) + "</p>"
                + "<p><b>Nhà cung cấp:</b> " + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 2)))
                + " | <b>Người lập phiếu:</b> " + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 10))) + "</p>"
                + "<table><tr><th>Tên thuốc</th><th>Số lô</th><th>Hạn sử dụng</th><th>Số lượng</th><th>Đơn giá nhập</th><th>Thành tiền</th></tr>"
                + "<tr><td>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 3))) + "</td>"
                + "<td style='text-align:center'>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 8))) + "</td>"
                + "<td style='text-align:center'>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 9))) + "</td>"
                + "<td style='text-align:center'>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 4))) + "</td>"
                + "<td style='text-align:right'>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 6))) + "</td>"
                + "<td style='text-align:right'><b>" + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 7))) + "</b></td></tr></table>"
                + "<p><b>Ghi chú:</b> " + XuatPhieuUtil.escapeHtml(str(modelPN.getValueAt(r, 11))) + "</p>"
                + "</body></html>";

        XuatPhieuUtil.moXemTruocVaIn(this, "Phiếu nhập kho PN#" + maPN, html, "PhieuNhap_PN" + maPN);
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2, 4, 2, 4);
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
            if (cbo.getItemAt(i).id() == id) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void chonHoacThemCombo(JComboBox<ComboItem> cbo, int id, String fallbackLabel) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).id() == id) {
                cbo.setSelectedIndex(i);
                return;
            }
        }
        ComboItem extra = new ComboItem(id, fallbackLabel);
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
