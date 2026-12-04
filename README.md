# PetCare — Hệ thống Quản lý Phòng khám Thú y

Ứng dụng Desktop quản lý phòng khám thú y xây dựng bằng **Java Swing**, **JDBC** và **Microsoft SQL Server**.

## Tech Stack

- **Language & UI:** Java (JDK 21+), Java Swing (Custom Vector Icons, Charts, Pill Badges)
- **Database:** Microsoft SQL Server (3NF 11 tables, 5 Views, 1 Stored Procedure, ACID Transactions)
- **Connectivity & Security:** `mssql-jdbc`, `PreparedStatement`, SHA-256 password hashing, RBAC (3 roles)

## Tính năng chính

- **Dashboard & Thống kê:** 4 thẻ KPI điều hướng nhanh, biểu đồ cột doanh thu 12 tháng gần nhất, biểu đồ Donut tỷ lệ loài thú cưng, bảng Top dịch vụ/thuốc & cảnh báo kho.
- **Khách hàng & Thú cưng:** Quản lý chủ nuôi, thú cưng (Master–Detail), mở **Hồ sơ sức khỏe trọn đời** kèm biểu đồ biến động cân nặng qua các lần khám.
- **Lịch hẹn khám:** Đặt lịch, kiểm tra trùng lịch bác sĩ, lọc theo trạng thái/ngày, chuột phải đổi trạng thái hoặc chuyển nhanh sang Phiếu khám.
- **Phiếu khám & Kê đơn thuốc:** Ghi nhận cân nặng/nhiệt độ, triệu chứng, chẩn đoán, tự động đồng bộ cân nặng thú cưng, tự động đặt lịch tái khám, kê đơn trừ/hoàn tồn kho an toàn bằng **SQL Transaction**, cảnh báo thuốc cận/hết hạn, in đơn thuốc.
- **Kho thuốc & Hạn sử dụng:** Quản lý nhà cung cấp, phiếu nhập kho (tự cộng tồn & đồng bộ HSD), cảnh báo tồn thấp (≤ 10) / sắp hết hạn (≤ 30 ngày), tiêu hủy & mở bán lại.
- **Hóa đơn & Thanh toán:** Lập hóa đơn từ phiếu khám, tính giảm giá/tiền thối, thanh toán VietQR, in hóa đơn & xuất CSV (UTF-8 BOM) / Word (`.doc`).
- **Phân quyền RBAC:** `Admin` (toàn quyền + quản lý tài khoản), `BacSi` (khám, kê đơn, kho thuốc), `LeTan` (tiếp nhận, lịch hẹn, hóa đơn).

## Cấu trúc thư mục

```text
├── src/Quanlyphongkhamthuy/
│   ├── QuanLyPhongKhamTest.java   # Entry point
│   ├── DangNhapUI.java            # Màn hình đăng nhập (SHA-256)
│   ├── QuanLyPhongKhamUI.java     # Giao diện chính & các phân hệ nghiệp vụ
│   ├── BieuDoPanel.java           # Dashboard & biểu đồ doanh thu/thú cưng
│   ├── HoSoThuCungUI.java         # Hồ sơ sức khỏe trọn đời & biểu đồ cân nặng
│   ├── KhoThuocPanel.java         # Quản lý NCC, nhập kho & cảnh báo HSD
│   ├── DBConnection.java          # Kết nối SQL Server & tiện ích SHA-256
│   └── XuatPhieuUtil.java         # Design System, xuất CSV/Word/In & QR
├── QuanLyPhongKhamThuY.sql        # Script khởi tạo CSDL & dữ liệu mẫu
├── db.properties.example          # Mẫu file cấu hình kết nối SQL Server
└── .gitignore
```

## Cài đặt & Chạy local

1. Clone repo:
   ```bash
   git clone https://github.com/phat27085/PetCare.git
   ```
2. Mở **SQL Server Management Studio (SSMS)** và chạy file `QuanLyPhongKhamThuY.sql` để tạo database `QuanLyPhongKhamThuY` kèm dữ liệu mẫu.
3. Tạo file `db.properties` ở thư mục gốc từ `db.properties.example` và điền thông tin SQL Server của bạn.
4. Thêm driver `mssql-jdbc` vào thư viện dự án trong **Apache NetBeans** (hoặc classpath) và chạy `QuanLyPhongKhamTest.java`.

**Tài khoản đăng nhập mẫu:**
- `admin` / `123456` (Quản trị viên)
- `bs_minh` / `123456` (Bác sĩ)
- `letan_hoa` / `123456` (Lễ tân)

## Tác giả

Nguyễn Trần Tấn Phát — [@phat27085](https://github.com/phat27085)
