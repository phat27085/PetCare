package Quanlyphongkhamthuy;

import java.awt.Color;
import java.awt.Insets;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * File chạy chính cho hệ thống Quản lý Phòng khám Thú y PetCare.
 */
public class QuanLyPhongKhamTest {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("Label.font", XuatPhieuUtil.FONT_BODY);
        UIManager.put("Button.font", XuatPhieuUtil.FONT_SMALL_BOLD);
        UIManager.put("CheckBox.font", XuatPhieuUtil.FONT_SMALL);
        UIManager.put("TextField.font", XuatPhieuUtil.FONT_BODY);
        UIManager.put("PasswordField.font", XuatPhieuUtil.FONT_BODY);
        UIManager.put("ComboBox.font", XuatPhieuUtil.FONT_BODY);
        UIManager.put("TabbedPane.font", XuatPhieuUtil.FONT_BOLD);
        UIManager.put("TabbedPane.tabInsets", new Insets(7, 14, 7, 14));
        UIManager.put("Table.font", XuatPhieuUtil.FONT_BODY);
        UIManager.put("OptionPane.messageFont", XuatPhieuUtil.FONT_BODY);
        UIManager.put("OptionPane.buttonFont", XuatPhieuUtil.FONT_SMALL_BOLD);
        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("ToolTip.font", XuatPhieuUtil.FONT_SMALL);
        UIManager.put("ToolTip.background", XuatPhieuUtil.COLOR_TEXT);
        UIManager.put("ToolTip.foreground", Color.WHITE);

        SwingUtilities.invokeLater(() -> {
            DangNhapUI ui = new DangNhapUI("Đăng nhập - Quản lý phòng khám thú y");
            ui.showWindow();
        });
    }
}
