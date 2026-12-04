/* ============================================================================
   HỆ THỐNG QUẢN LÝ PHÒNG KHÁM THÚ Y (SQL Server / SSMS)
   Database : QuanLyPhongKhamThuY
   Mục đích : Tạo cơ sở dữ liệu, 11 bảng chuẩn 3NF, ràng buộc, chỉ mục,
              View thống kê, Stored Procedure và dữ liệu mẫu cho bài tập Java.
   Cách chạy: Mở file này bằng SQL Server Management Studio (SSMS)
              đăng nhập tài khoản sa (hoặc sysadmin) và nhấn Execute (F5).
   ============================================================================ */

SET NOCOUNT ON;
GO

-- 1. Tạo cơ sở dữ liệu nếu chưa tồn tại
IF DB_ID(N'QuanLyPhongKhamThuY') IS NULL
BEGIN
    CREATE DATABASE [QuanLyPhongKhamThuY];
END
GO

USE [QuanLyPhongKhamThuY];
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

-- 2. Xóa các đối tượng cũ (theo đúng thứ tự phụ thuộc) để có thể chạy lại script sạch sẽ
IF OBJECT_ID(N'dbo.sp_CapNhatTongTienHoaDon', N'P') IS NOT NULL DROP PROCEDURE dbo.sp_CapNhatTongTienHoaDon;
IF OBJECT_ID(N'dbo.vw_ThuocCanhBao', N'V')         IS NOT NULL DROP VIEW dbo.vw_ThuocCanhBao;
IF OBJECT_ID(N'dbo.vw_ThongKeLoaiThuCung', N'V')    IS NOT NULL DROP VIEW dbo.vw_ThongKeLoaiThuCung;
IF OBJECT_ID(N'dbo.vw_ThongKeDichVuThuoc', N'V')    IS NOT NULL DROP VIEW dbo.vw_ThongKeDichVuThuoc;
IF OBJECT_ID(N'dbo.vw_DoanhThuTheoThang', N'V')     IS NOT NULL DROP VIEW dbo.vw_DoanhThuTheoThang;
IF OBJECT_ID(N'dbo.vw_HoSoThuCung', N'V')           IS NOT NULL DROP VIEW dbo.vw_HoSoThuCung;

IF OBJECT_ID(N'dbo.PhieuNhapThuoc', N'U')   IS NOT NULL DROP TABLE dbo.PhieuNhapThuoc;
IF OBJECT_ID(N'dbo.NhaCungCap', N'U')       IS NOT NULL DROP TABLE dbo.NhaCungCap;
IF OBJECT_ID(N'dbo.HoaDon', N'U')           IS NOT NULL DROP TABLE dbo.HoaDon;
IF OBJECT_ID(N'dbo.ChiTietPhieuKham', N'U') IS NOT NULL DROP TABLE dbo.ChiTietPhieuKham;
IF OBJECT_ID(N'dbo.PhieuKham', N'U')        IS NOT NULL DROP TABLE dbo.PhieuKham;
IF OBJECT_ID(N'dbo.LichHen', N'U')          IS NOT NULL DROP TABLE dbo.LichHen;
IF OBJECT_ID(N'dbo.DichVuThuoc', N'U')      IS NOT NULL DROP TABLE dbo.DichVuThuoc;
IF OBJECT_ID(N'dbo.TaiKhoan', N'U')         IS NOT NULL DROP TABLE dbo.TaiKhoan;
IF OBJECT_ID(N'dbo.ThuCung', N'U')          IS NOT NULL DROP TABLE dbo.ThuCung;
IF OBJECT_ID(N'dbo.BacSi', N'U')            IS NOT NULL DROP TABLE dbo.BacSi;
IF OBJECT_ID(N'dbo.KhachHang', N'U')        IS NOT NULL DROP TABLE dbo.KhachHang;
GO

/* ============================================================================
   3. TẠO CÁC BẢNG DỮ LIỆU
   ============================================================================ */

-- 3.1. Bảng Khách hàng (Chủ nuôi)
CREATE TABLE dbo.KhachHang (
    MaKH        INT IDENTITY(1,1) NOT NULL,
    HoTen       NVARCHAR(100)     NOT NULL,
    SoDienThoai VARCHAR(15)       NOT NULL,
    Email       VARCHAR(100)      NULL,
    DiaChi      NVARCHAR(255)     NULL,
    NgayTao     DATETIME2(0)      NOT NULL CONSTRAINT DF_KhachHang_NgayTao DEFAULT SYSDATETIME(),

    CONSTRAINT PK_KhachHang PRIMARY KEY CLUSTERED (MaKH),
    CONSTRAINT UQ_KhachHang_SoDienThoai UNIQUE (SoDienThoai)
);
GO

-- 3.2. Bảng Thú cưng
CREATE TABLE dbo.ThuCung (
    MaTC        INT IDENTITY(1,1) NOT NULL,
    MaKH        INT               NOT NULL,
    TenTC       NVARCHAR(100)     NOT NULL,
    Loai        NVARCHAR(50)      NOT NULL,
    Giong       NVARCHAR(80)      NULL,
    GioiTinh    NVARCHAR(10)      NOT NULL CONSTRAINT DF_ThuCung_GioiTinh DEFAULT N'Chưa rõ',
    NgaySinh    DATE              NULL,
    CanNang     DECIMAL(5,2)      NULL,
    MauLong     NVARCHAR(50)      NULL,
    GhiChu      NVARCHAR(255)     NULL,

    CONSTRAINT PK_ThuCung PRIMARY KEY CLUSTERED (MaTC),
    CONSTRAINT FK_ThuCung_KhachHang FOREIGN KEY (MaKH) REFERENCES dbo.KhachHang(MaKH),
    CONSTRAINT CK_ThuCung_GioiTinh CHECK (GioiTinh IN (N'Đực', N'Cái', N'Chưa rõ')),
    CONSTRAINT CK_ThuCung_CanNang  CHECK (CanNang IS NULL OR CanNang > 0)
);
GO

-- 3.3. Bảng Bác sĩ thú y
CREATE TABLE dbo.BacSi (
    MaBS        INT IDENTITY(1,1) NOT NULL,
    HoTen       NVARCHAR(100)     NOT NULL,
    ChuyenKhoa  NVARCHAR(100)     NOT NULL,
    SoDienThoai VARCHAR(15)       NOT NULL,
    Email       VARCHAR(100)      NULL,
    TrangThai   NVARCHAR(30)      NOT NULL CONSTRAINT DF_BacSi_TrangThai DEFAULT N'Đang làm việc',

    CONSTRAINT PK_BacSi PRIMARY KEY CLUSTERED (MaBS),
    CONSTRAINT UQ_BacSi_SoDienThoai UNIQUE (SoDienThoai),
    CONSTRAINT CK_BacSi_TrangThai CHECK (TrangThai IN (N'Đang làm việc', N'Tạm nghỉ', N'Đã nghỉ việc'))
);
GO

-- 3.4. Bảng Tài khoản đăng nhập (mật khẩu lưu SHA-256 hex chữ thường, khớp Java UTF-8)
CREATE TABLE dbo.TaiKhoan (
    MaTK          INT IDENTITY(1,1) NOT NULL,
    TenDangNhap   VARCHAR(50)       NOT NULL,
    MatKhauHash   VARCHAR(64)       NOT NULL,
    HoTenHienThi  NVARCHAR(100)     NOT NULL,
    VaiTro        NVARCHAR(20)      NOT NULL,
    MaBS          INT               NULL,
    TrangThai     BIT               NOT NULL CONSTRAINT DF_TaiKhoan_TrangThai DEFAULT (1),
    NgayTao       DATETIME2(0)      NOT NULL CONSTRAINT DF_TaiKhoan_NgayTao DEFAULT SYSDATETIME(),

    CONSTRAINT PK_TaiKhoan PRIMARY KEY CLUSTERED (MaTK),
    CONSTRAINT UQ_TaiKhoan_TenDangNhap UNIQUE (TenDangNhap),
    CONSTRAINT FK_TaiKhoan_BacSi FOREIGN KEY (MaBS) REFERENCES dbo.BacSi(MaBS),
    CONSTRAINT CK_TaiKhoan_VaiTro CHECK (VaiTro IN (N'Admin', N'BacSi', N'LeTan'))
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_TaiKhoan_MaBS
    ON dbo.TaiKhoan(MaBS)
    WHERE MaBS IS NOT NULL;
GO

-- 3.5. Bảng Danh mục Dịch vụ & Thuốc
CREATE TABLE dbo.DichVuThuoc (
    MaDV        INT IDENTITY(1,1) NOT NULL,
    TenDV       NVARCHAR(150)     NOT NULL,
    Loai        NVARCHAR(20)      NOT NULL,
    DonViTinh   NVARCHAR(30)      NOT NULL,
    DonGia      DECIMAL(18,0)     NOT NULL,
    SoLuongTon  INT               NULL,
    HanSuDung   DATE              NULL,
    MoTa        NVARCHAR(255)     NULL,
    TrangThai   BIT               NOT NULL CONSTRAINT DF_DichVuThuoc_TrangThai DEFAULT (1),

    CONSTRAINT PK_DichVuThuoc PRIMARY KEY CLUSTERED (MaDV),
    CONSTRAINT UQ_DichVuThuoc_TenDV_Loai UNIQUE (TenDV, Loai),
    CONSTRAINT CK_DichVuThuoc_Loai CHECK (Loai IN (N'Dịch vụ', N'Thuốc')),
    CONSTRAINT CK_DichVuThuoc_DonGia CHECK (DonGia >= 0),
    CONSTRAINT CK_DichVuThuoc_TonKho CHECK (
        (Loai = N'Dịch vụ' AND SoLuongTon IS NULL)
        OR (Loai = N'Thuốc' AND SoLuongTon IS NOT NULL AND SoLuongTon >= 0)
    )
);
GO

-- 3.6. Bảng Lịch hẹn khám
CREATE TABLE dbo.LichHen (
    MaLH        INT IDENTITY(1,1) NOT NULL,
    MaTC        INT               NOT NULL,
    MaBS        INT               NULL,
    ThoiGianHen DATETIME2(0)      NOT NULL,
    LyDoKham    NVARCHAR(255)     NOT NULL,
    TrangThai   NVARCHAR(30)      NOT NULL CONSTRAINT DF_LichHen_TrangThai DEFAULT N'Chờ khám',
    GhiChu      NVARCHAR(255)     NULL,

    CONSTRAINT PK_LichHen PRIMARY KEY CLUSTERED (MaLH),
    CONSTRAINT FK_LichHen_ThuCung FOREIGN KEY (MaTC) REFERENCES dbo.ThuCung(MaTC),
    CONSTRAINT FK_LichHen_BacSi   FOREIGN KEY (MaBS) REFERENCES dbo.BacSi(MaBS),
    CONSTRAINT CK_LichHen_TrangThai CHECK (TrangThai IN (N'Chờ khám', N'Đang khám', N'Hoàn thành', N'Đã hủy'))
);
GO

-- 3.7. Bảng Phiếu khám & Điều trị
CREATE TABLE dbo.PhieuKham (
    MaPK          INT IDENTITY(1,1) NOT NULL,
    MaLH          INT               NULL,
    MaTC          INT               NOT NULL,
    MaBS          INT               NOT NULL,
    NgayKham      DATETIME2(0)      NOT NULL CONSTRAINT DF_PhieuKham_NgayKham DEFAULT SYSDATETIME(),
    CanNangLucKham DECIMAL(5,2)     NULL,
    NhietDo       DECIMAL(4,1)      NULL,
    TrieuChung    NVARCHAR(500)     NOT NULL,
    ChanDoan      NVARCHAR(500)     NOT NULL,
    PhacDoDieuTri NVARCHAR(500)     NULL,
    NgayTaiKham   DATE              NULL,
    TrangThai     NVARCHAR(30)      NOT NULL CONSTRAINT DF_PhieuKham_TrangThai DEFAULT N'Đang điều trị',

    CONSTRAINT PK_PhieuKham PRIMARY KEY CLUSTERED (MaPK),
    CONSTRAINT FK_PhieuKham_LichHen FOREIGN KEY (MaLH) REFERENCES dbo.LichHen(MaLH),
    CONSTRAINT FK_PhieuKham_ThuCung FOREIGN KEY (MaTC) REFERENCES dbo.ThuCung(MaTC),
    CONSTRAINT FK_PhieuKham_BacSi   FOREIGN KEY (MaBS) REFERENCES dbo.BacSi(MaBS),
    CONSTRAINT CK_PhieuKham_CanNang CHECK (CanNangLucKham IS NULL OR CanNangLucKham > 0),
    CONSTRAINT CK_PhieuKham_NhietDo CHECK (NhietDo IS NULL OR (NhietDo >= 30.0 AND NhietDo <= 45.0)),
    CONSTRAINT CK_PhieuKham_TrangThai CHECK (TrangThai IN (N'Đang điều trị', N'Hoàn tất'))
);
GO

CREATE UNIQUE NONCLUSTERED INDEX UX_PhieuKham_MaLH
    ON dbo.PhieuKham(MaLH)
    WHERE MaLH IS NOT NULL;
GO

-- 3.8. Bảng Chi tiết phiếu khám (Dịch vụ đã thực hiện & Thuốc đã kê)
CREATE TABLE dbo.ChiTietPhieuKham (
    MaCT           INT IDENTITY(1,1) NOT NULL,
    MaPK           INT               NOT NULL,
    MaDV           INT               NOT NULL,
    SoLuong        INT               NOT NULL,
    DonGia         DECIMAL(18,0)     NOT NULL,
    ThanhTien      AS (CAST(SoLuong AS DECIMAL(18,0)) * DonGia) PERSISTED,
    LieuDungGhiChu NVARCHAR(255)     NULL,

    CONSTRAINT PK_ChiTietPhieuKham PRIMARY KEY CLUSTERED (MaCT),
    CONSTRAINT FK_ChiTietPK_PhieuKham   FOREIGN KEY (MaPK) REFERENCES dbo.PhieuKham(MaPK) ON DELETE CASCADE,
    CONSTRAINT FK_ChiTietPK_DichVuThuoc FOREIGN KEY (MaDV) REFERENCES dbo.DichVuThuoc(MaDV),
    CONSTRAINT UQ_ChiTietPK_MaPK_MaDV   UNIQUE (MaPK, MaDV),
    CONSTRAINT CK_ChiTietPK_SoLuong     CHECK (SoLuong > 0),
    CONSTRAINT CK_ChiTietPK_DonGia      CHECK (DonGia >= 0)
);
GO

-- 3.9. Bảng Hóa đơn thanh toán
CREATE TABLE dbo.HoaDon (
    MaHD          INT IDENTITY(1,1) NOT NULL,
    MaPK          INT               NOT NULL,
    MaKH          INT               NOT NULL,
    MaTK          INT               NULL,
    NgayLap       DATETIME2(0)      NOT NULL CONSTRAINT DF_HoaDon_NgayLap DEFAULT SYSDATETIME(),
    TongTien      DECIMAL(18,0)     NOT NULL CONSTRAINT DF_HoaDon_TongTien DEFAULT (0),
    GiamGia       DECIMAL(18,0)     NOT NULL CONSTRAINT DF_HoaDon_GiamGia DEFAULT (0),
    ThanhToan     AS (CASE WHEN TongTien >= GiamGia THEN TongTien - GiamGia ELSE CAST(0 AS DECIMAL(18,0)) END) PERSISTED,
    PhuongThucTT  NVARCHAR(30)      NOT NULL CONSTRAINT DF_HoaDon_PhuongThucTT DEFAULT N'Tiền mặt',
    TrangThai     NVARCHAR(30)      NOT NULL CONSTRAINT DF_HoaDon_TrangThai DEFAULT N'Chưa thanh toán',
    GhiChu        NVARCHAR(255)     NULL,

    CONSTRAINT PK_HoaDon PRIMARY KEY CLUSTERED (MaHD),
    CONSTRAINT UQ_HoaDon_MaPK      UNIQUE (MaPK),
    CONSTRAINT FK_HoaDon_PhieuKham FOREIGN KEY (MaPK) REFERENCES dbo.PhieuKham(MaPK),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (MaKH) REFERENCES dbo.KhachHang(MaKH),
    CONSTRAINT FK_HoaDon_TaiKhoan  FOREIGN KEY (MaTK) REFERENCES dbo.TaiKhoan(MaTK),
    CONSTRAINT CK_HoaDon_TongTien  CHECK (TongTien >= 0),
    CONSTRAINT CK_HoaDon_GiamGia   CHECK (GiamGia >= 0 AND GiamGia <= TongTien),
    CONSTRAINT CK_HoaDon_PTTT      CHECK (PhuongThucTT IN (N'Tiền mặt', N'Chuyển khoản', N'Thẻ')),
    CONSTRAINT CK_HoaDon_TrangThai CHECK (TrangThai IN (N'Chưa thanh toán', N'Đã thanh toán', N'Đã hủy'))
);
GO

-- 3.10. Bảng Nhà cung cấp thuốc
CREATE TABLE dbo.NhaCungCap (
    MaNCC       INT IDENTITY(1,1) NOT NULL,
    TenNCC      NVARCHAR(150)     NOT NULL,
    SoDienThoai VARCHAR(15)       NOT NULL,
    Email       VARCHAR(100)      NULL,
    DiaChi      NVARCHAR(255)     NULL,
    TrangThai   BIT               NOT NULL CONSTRAINT DF_NhaCungCap_TrangThai DEFAULT (1),

    CONSTRAINT PK_NhaCungCap PRIMARY KEY CLUSTERED (MaNCC),
    CONSTRAINT UQ_NhaCungCap_TenNCC UNIQUE (TenNCC)
);
GO

-- 3.11. Bảng Phiếu nhập kho thuốc & Hạn sử dụng
CREATE TABLE dbo.PhieuNhapThuoc (
    MaPN        INT IDENTITY(1,1) NOT NULL,
    MaNCC       INT               NOT NULL,
    MaDV        INT               NOT NULL,
    MaTK        INT               NULL,
    NgayNhap    DATETIME2(0)      NOT NULL CONSTRAINT DF_PhieuNhapThuoc_NgayNhap DEFAULT SYSDATETIME(),
    SoLuongNhap INT               NOT NULL,
    GiaNhap     DECIMAL(18,0)     NOT NULL,
    ThanhTien   AS (CAST(SoLuongNhap AS DECIMAL(18,0)) * GiaNhap) PERSISTED,
    SoLo        VARCHAR(50)       NULL,
    HanSuDung   DATE              NOT NULL,
    GhiChu      NVARCHAR(255)     NULL,

    CONSTRAINT PK_PhieuNhapThuoc PRIMARY KEY CLUSTERED (MaPN),
    CONSTRAINT FK_PhieuNhap_NhaCungCap FOREIGN KEY (MaNCC) REFERENCES dbo.NhaCungCap(MaNCC),
    CONSTRAINT FK_PhieuNhap_DichVuThuoc FOREIGN KEY (MaDV) REFERENCES dbo.DichVuThuoc(MaDV),
    CONSTRAINT FK_PhieuNhap_TaiKhoan   FOREIGN KEY (MaTK)  REFERENCES dbo.TaiKhoan(MaTK),
    CONSTRAINT CK_PhieuNhap_SoLuong    CHECK (SoLuongNhap > 0),
    CONSTRAINT CK_PhieuNhap_GiaNhap    CHECK (GiaNhap >= 0)
);
GO

/* ============================================================================
   4. CHỈ MỤC (INDEXES) TỐI ƯU TÌM KIẾM & THỐNG KÊ
   ============================================================================ */
CREATE NONCLUSTERED INDEX IX_ThuCung_MaKH          ON dbo.ThuCung(MaKH);
CREATE NONCLUSTERED INDEX IX_LichHen_ThoiGian      ON dbo.LichHen(ThoiGianHen, TrangThai);
CREATE NONCLUSTERED INDEX IX_PhieuKham_MaTC_Ngay   ON dbo.PhieuKham(MaTC, NgayKham DESC);
CREATE NONCLUSTERED INDEX IX_PhieuKham_MaBS_Ngay   ON dbo.PhieuKham(MaBS, NgayKham DESC);
CREATE NONCLUSTERED INDEX IX_ChiTietPK_MaDV        ON dbo.ChiTietPhieuKham(MaDV);
CREATE NONCLUSTERED INDEX IX_HoaDon_NgayLap_TT     ON dbo.HoaDon(NgayLap, TrangThai);
CREATE NONCLUSTERED INDEX IX_DichVuThuoc_Loai_TT   ON dbo.DichVuThuoc(Loai, TrangThai);
CREATE NONCLUSTERED INDEX IX_PhieuNhapThuoc_Ngay   ON dbo.PhieuNhapThuoc(NgayNhap DESC);
CREATE NONCLUSTERED INDEX IX_DichVuThuoc_HanSuDung ON dbo.DichVuThuoc(HanSuDung) WHERE Loai = N'Thuốc';
GO

/* ============================================================================
   5. VIEW & STORED PROCEDURE HỖ TRỢ TRA CỨU / THỐNG KÊ
   ============================================================================ */

-- 5.1. View hồ sơ thú cưng kèm thông tin chủ nuôi
CREATE VIEW dbo.vw_HoSoThuCung
AS
SELECT
    tc.MaTC,
    tc.TenTC,
    tc.Loai,
    tc.Giong,
    tc.GioiTinh,
    tc.NgaySinh,
    tc.CanNang,
    tc.MauLong,
    tc.GhiChu,
    kh.MaKH,
    kh.HoTen       AS TenChuNuoi,
    kh.SoDienThoai AS SDTChuNuoi,
    kh.DiaChi
FROM dbo.ThuCung AS tc
INNER JOIN dbo.KhachHang AS kh ON tc.MaKH = kh.MaKH;
GO

-- 5.2. View thống kê doanh thu theo tháng (chỉ tính hóa đơn đã thanh toán)
CREATE VIEW dbo.vw_DoanhThuTheoThang
AS
SELECT
    YEAR(hd.NgayLap)   AS Nam,
    MONTH(hd.NgayLap)  AS Thang,
    COUNT(hd.MaHD)     AS SoHoaDon,
    SUM(hd.TongTien)   AS TongTienTruocGiam,
    SUM(hd.GiamGia)    AS TongGiamGia,
    SUM(hd.ThanhToan)  AS DoanhThuThucThu
FROM dbo.HoaDon AS hd
WHERE hd.TrangThai = N'Đã thanh toán'
GROUP BY YEAR(hd.NgayLap), MONTH(hd.NgayLap);
GO

-- 5.3. View thống kê dịch vụ / thuốc được sử dụng nhiều
CREATE VIEW dbo.vw_ThongKeDichVuThuoc
AS
SELECT
    dv.MaDV,
    dv.TenDV,
    dv.Loai,
    dv.DonViTinh,
    COUNT(CASE WHEN hd.MaHD IS NOT NULL THEN ct.MaCT END)            AS SoLuotSuDung,
    ISNULL(SUM(CASE WHEN hd.MaHD IS NOT NULL THEN ct.SoLuong END), 0)   AS TongSoLuong,
    ISNULL(SUM(CASE WHEN hd.MaHD IS NOT NULL THEN ct.ThanhTien END), 0) AS TongDoanhThu
FROM dbo.DichVuThuoc AS dv
LEFT JOIN dbo.ChiTietPhieuKham AS ct ON dv.MaDV = ct.MaDV
LEFT JOIN dbo.HoaDon AS hd ON ct.MaPK = hd.MaPK AND hd.TrangThai = N'Đã thanh toán'
GROUP BY dv.MaDV, dv.TenDV, dv.Loai, dv.DonViTinh;
GO

-- 5.4. View thống kê số lượng thú cưng theo loài (dùng cho biểu đồ Dashboard)
CREATE VIEW dbo.vw_ThongKeLoaiThuCung
AS
SELECT
    tc.Loai,
    COUNT(tc.MaTC) AS SoLuong
FROM dbo.ThuCung AS tc
GROUP BY tc.Loai;
GO

-- 5.5. View cảnh báo thuốc tồn kho thấp (<= 10) hoặc sắp/đã hết hạn sử dụng (trong 30 ngày)
CREATE VIEW dbo.vw_ThuocCanhBao
AS
SELECT
    dv.MaDV,
    dv.TenDV,
    dv.DonViTinh,
    dv.SoLuongTon,
    dv.DonGia,
    dv.HanSuDung,
    CASE
        WHEN dv.HanSuDung IS NOT NULL AND dv.HanSuDung < CAST(GETDATE() AS DATE) THEN N'Đã hết hạn'
        WHEN dv.HanSuDung IS NOT NULL AND dv.HanSuDung <= DATEADD(DAY, 30, CAST(GETDATE() AS DATE)) AND dv.SoLuongTon <= 10 THEN N'Sắp hết hạn & Tồn thấp'
        WHEN dv.HanSuDung IS NOT NULL AND dv.HanSuDung <= DATEADD(DAY, 30, CAST(GETDATE() AS DATE)) THEN N'Sắp hết hạn'
        ELSE N'Tồn kho thấp'
    END AS MucCanhBao
FROM dbo.DichVuThuoc AS dv
WHERE dv.Loai = N'Thuốc'
  AND dv.TrangThai = 1
  AND (
      dv.SoLuongTon <= 10
      OR (dv.HanSuDung IS NOT NULL AND dv.HanSuDung <= DATEADD(DAY, 30, CAST(GETDATE() AS DATE)))
  );
GO

-- 5.6. Stored Procedure tính và cập nhật lại tổng tiền hóa đơn từ chi tiết phiếu khám
CREATE PROCEDURE dbo.sp_CapNhatTongTienHoaDon
    @MaHD INT
AS
BEGIN
    SET NOCOUNT ON;

    UPDATE hd
    SET hd.TongTien = ISNULL(ct.Tong, 0)
    FROM dbo.HoaDon AS hd
    OUTER APPLY (
        SELECT SUM(ThanhTien) AS Tong
        FROM dbo.ChiTietPhieuKham
        WHERE MaPK = hd.MaPK
    ) AS ct
    WHERE hd.MaHD = @MaHD;
END
GO

/* ============================================================================
   6. DỮ LIỆU MẪU (SEED DATA)
   Lưu ý tài khoản đăng nhập demo (mật khẩu lưu dạng SHA-256):
     - admin      / 123456   (Vai trò: Admin)
     - bs_minh    / 123456   (Vai trò: BacSi)
     - bs_lan     / 123456   (Vai trò: BacSi)
     - letan_hoa  / 123456   (Vai trò: LeTan)
   ============================================================================ */

-- 6.1. Khách hàng
INSERT INTO dbo.KhachHang (HoTen, SoDienThoai, Email, DiaChi) VALUES
(N'Nguyễn Văn An',   '0901234567', 'an.nguyen@gmail.com',   N'12 Lê Lợi, Quận 1, TP.HCM'),
(N'Trần Thị Bích',   '0912345678', 'bich.tran@gmail.com',   N'45 Nguyễn Trãi, Quận 5, TP.HCM'),
(N'Lê Hoàng Cường',  '0923456789', 'cuong.le@gmail.com',    N'88 Phan Xích Long, Phú Nhuận, TP.HCM'),
(N'Phạm Minh Duyên', '0934567890', 'duyen.pham@gmail.com',  N'23 Võ Văn Ngân, TP. Thủ Đức'),
(N'Võ Quốc Đạt',     '0945678901', 'dat.vo@gmail.com',      N'105 Cách Mạng Tháng 8, Quận 3, TP.HCM');
GO

-- 6.2. Thú cưng
INSERT INTO dbo.ThuCung (MaKH, TenTC, Loai, Giong, GioiTinh, NgaySinh, CanNang, MauLong, GhiChu) VALUES
(1, N'Milo',   N'Chó',     N'Poodle Tiny',      N'Đực', '2023-04-15',  4.20, N'Nâu đỏ',     N'Dị ứng nhẹ với gà'),
(1, N'Mimi',   N'Mèo',     N'Anh lông ngắn',    N'Cái', '2024-01-10',  3.50, N'Xám xanh',   N'Đã triệt sản'),
(2, N'Lucky',  N'Chó',     N'Golden Retriever', N'Đực', '2022-08-20', 26.50, N'Vàng kem',   N'Ngoan, dễ hợp tác'),
(3, N'Bơ',     N'Mèo',     N'Munchkin',         N'Đực', '2024-06-05',  2.80, N'Vàng trắng', N'Hay rụng lông'),
(4, N'Corgi',  N'Chó',     N'Pembroke Corgi',   N'Cái', '2023-11-12', 10.40, N'Vàng trắng', N'Cần theo dõi cân nặng'),
(5, N'Mun',    N'Mèo',     N'Mèo ta',           N'Cái', '2021-09-01',  4.10, N'Đen tuyền',  N'Nhát người lạ'),
(5, N'Bông',   N'Chó',     N'Phốc sóc',         N'Cái', '2024-02-18',  2.60, N'Trắng',      N'Tiêm phòng đầy đủ'),
(3, N'Bi',     N'Hamster', N'Winter White',     N'Đực', '2025-07-01',  0.08, N'Trắng xám',  N'Cần giữ ấm'),
(4, N'Bạch',   N'Thỏ',     N'Thỏ Hà Lan',       N'Cái', '2025-03-10',  1.40, N'Trắng',      N'Kiểm tra răng định kỳ');
GO

-- 6.3. Bác sĩ
INSERT INTO dbo.BacSi (HoTen, ChuyenKhoa, SoDienThoai, Email, TrangThai) VALUES
(N'BS. Đặng Quang Minh', N'Nội khoa & Tiêm phòng',   '0981112221', 'minh.bs@petclinic.vn',  N'Đang làm việc'),
(N'BS. Hoàng Ngọc Lan',  N'Ngoại khoa & Phẫu thuật', '0981112222', 'lan.bs@petclinic.vn',   N'Đang làm việc'),
(N'BS. Trịnh Hải Nam',   N'Da liễu & Ký sinh trùng', '0981112223', 'nam.bs@petclinic.vn',   N'Đang làm việc'),
(N'BS. Ngô Thanh Thảo',  N'Chẩn đoán hình ảnh',      '0981112224', 'thao.bs@petclinic.vn',  N'Tạm nghỉ');
GO

-- 6.4. Tài khoản (mật khẩu mẫu: 123456 -> SHA-256 UTF-8/ASCII hex chữ thường)
DECLARE @Hash123456 VARCHAR(64) = LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', CAST('123456' AS VARCHAR(100))), 2));

INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhauHash, HoTenHienThi, VaiTro, MaBS, TrangThai) VALUES
('admin',     @Hash123456, N'Quản trị hệ thống',   N'Admin', NULL, 1),
('bs_minh',   @Hash123456, N'BS. Đặng Quang Minh', N'BacSi', 1,    1),
('bs_lan',    @Hash123456, N'BS. Hoàng Ngọc Lan',  N'BacSi', 2,    1),
('letan_hoa', @Hash123456, N'Nguyễn Thị Hoa',      N'LeTan', NULL, 1);
GO

-- 6.5. Danh mục Dịch vụ & Thuốc (kèm Hạn sử dụng cho Thuốc)
INSERT INTO dbo.DichVuThuoc (TenDV, Loai, DonViTinh, DonGia, SoLuongTon, HanSuDung, MoTa) VALUES
(N'Khám tổng quát',              N'Dịch vụ', N'Lần',   150000, NULL, NULL,         N'Kiểm tra thân nhiệt, tim phổi, tai mắt miệng'),
(N'Tiêm vắc-xin 5 bệnh chó',     N'Dịch vụ', N'Mũi',   250000, NULL, NULL,         N'Phòng Care, Parvo, Viêm gan, Phó cúm, Ho cũi chó'),
(N'Tiêm vắc-xin 4 bệnh mèo',     N'Dịch vụ', N'Mũi',   280000, NULL, NULL,         N'Phòng giảm bạch cầu, hô hấp, Calici, Chlamydia'),
(N'Siêu âm ổ bụng',              N'Dịch vụ', N'Lần',   300000, NULL, NULL,         N'Siêu âm chẩn đoán tổng quát hoặc thai kỳ'),
(N'Xét nghiệm máu tổng quát',    N'Dịch vụ', N'Lần',   350000, NULL, NULL,         N'Công thức máu và sinh hóa cơ bản'),
(N'Vệ sinh tai & cắt móng',      N'Dịch vụ', N'Lần',    80000, NULL, NULL,         N'Chăm sóc cơ bản cho chó mèo'),
(N'NexGard trị ve rận (2-4kg)',  N'Thuốc',   N'Viên',  180000,    8, '2026-12-20', N'Viên nhai trị ve rận, bọ chét'),
(N'Amoxicillin 250mg thú y',     N'Thuốc',   N'Vỉ',     65000,   80, '2026-12-15', N'Kháng sinh phổ rộng đường uống'),
(N'Men tiêu hóa Pet-Bio',        N'Thuốc',   N'Gói',    25000,  120, '2027-09-30', N'Hỗ trợ tiêu hóa, giảm tiêu chảy'),
(N'Thuốc nhỏ tai Surolan 15ml',  N'Thuốc',   N'Lọ',    220000,    5, '2026-11-28', N'Điều trị viêm tai do nấm và vi khuẩn');
GO

-- 6.6. Lịch hẹn
INSERT INTO dbo.LichHen (MaTC, MaBS, ThoiGianHen, LyDoKham, TrangThai, GhiChu) VALUES
(1, 1, '2026-08-14 09:00:00', N'Khám sức khỏe & siêu âm',       N'Hoàn thành', N'Kiểm tra định kỳ quý 3'),
(5, 2, '2026-09-20 10:30:00', N'Khám da liễu và trị ve rận',    N'Hoàn thành', N'Ngứa vùng lưng'),
(6, 1, '2026-10-12 15:00:00', N'Tiêm vắc-xin 4 bệnh mèo',       N'Hoàn thành', N'Nhắc lịch hàng năm'),
(1, 1, '2026-11-10 09:00:00', N'Tiêm nhắc vắc-xin 5 bệnh',      N'Hoàn thành', N'Chủ nuôi đến đúng giờ'),
(2, 3, '2026-11-18 14:30:00', N'Ngứa tai, hay lắc đầu',         N'Hoàn thành', N'Kiểm tra ráy tai'),
(3, 2, '2026-11-25 10:00:00', N'Biếng ăn 2 ngày, nôn nhẹ',      N'Hoàn thành', N'Cần xét nghiệm máu'),
(4, 1, '2026-12-01 15:00:00', N'Tiêu chảy nhẹ sau đổi thức ăn', N'Hoàn thành', N'Khám nội khoa'),
(7, 3, '2026-12-02 09:30:00', N'Vệ sinh tai, cắt móng & trị ve', N'Hoàn thành', N'Khách đến buổi sáng'),
(5, 1, '2026-12-02 16:30:00', N'Khám sức khỏe định kỳ',         N'Chờ khám',   N'Kiểm tra cân nặng'),
(9, 2, '2026-12-04 10:00:00', N'Kiểm tra răng định kỳ cho thỏ', N'Chờ khám',   NULL);
GO

-- 6.7. Phiếu khám (kèm Cân nặng lúc khám & Nhiệt độ để vẽ biểu đồ sức khỏe)
INSERT INTO dbo.PhieuKham (MaLH, MaTC, MaBS, NgayKham, CanNangLucKham, NhietDo, TrieuChung, ChanDoan, PhacDoDieuTri, NgayTaiKham, TrangThai) VALUES
(1,    1, 1, '2026-08-14 09:15:00',  3.90, 38.5, N'Ăn uống bình thường, kiểm tra định kỳ',          N'Sức khỏe ổn định',            N'Siêu âm kiểm tra tổng quát, bổ sung men tiêu hóa', '2026-11-10', N'Hoàn tất'),
(2,    5, 2, '2026-09-20 10:40:00', 10.40, 38.7, N'Gãi nhiều vùng lưng, có ve bám nhẹ',             N'Nhiễm ngoại ký sinh trùng',   N'Dùng 2 viên NexGard cách nhau 30 ngày',            '2026-10-20', N'Hoàn tất'),
(3,    6, 1, '2026-10-12 15:10:00',  4.10, 38.4, N'Khỏe mạnh, thân nhiệt 38.4 độ C',                N'Đủ điều kiện tiêm phòng',     N'Tiêm vắc-xin 4 bệnh mèo, theo dõi tại phòng khám', '2027-10-12', N'Hoàn tất'),
(4,    1, 1, '2026-11-10 09:15:00',  4.20, 38.4, N'Thể trạng khỏe mạnh, ăn uống bình thường',       N'Đủ điều kiện tiêm phòng',     N'Tiêm 1 mũi 5 bệnh, theo dõi 30 phút sau tiêm',     '2027-11-10', N'Hoàn tất'),
(5,    2, 3, '2026-11-18 14:40:00',  3.50, 38.8, N'Gãi tai nhiều, có dịch nâu mùi hôi nhẹ',         N'Viêm tai ngoài do nấm/rận',   N'Vệ sinh tai sạch và nhỏ Surolan 2 lần/ngày',       '2026-11-25', N'Hoàn tất'),
(6,    3, 2, '2026-11-25 10:15:00', 26.50, 39.6, N'Bỏ ăn, mệt mỏi, sốt nhẹ 39.6 độ C',              N'Rối loạn tiêu hóa & nhiễm khuẩn nhẹ', N'Xét nghiệm máu, dùng kháng sinh và men tiêu hóa 5 ngày', '2026-12-02', N'Hoàn tất'),
(7,    4, 1, '2026-12-01 15:10:00',  2.80, 38.6, N'Đi phân lỏng 3 lần/ngày, vẫn linh hoạt',         N'Rối loạn tiêu hóa nhẹ',       N'Bổ sung men tiêu hóa, ăn thức ăn mềm 3 ngày',      '2026-12-05', N'Đang điều trị'),
(8,    7, 3, '2026-12-02 09:40:00',  2.60, 38.5, N'Lông bết nhẹ, có ve vùng cổ',                    N'Chăm sóc & phòng ve rận',     N'Vệ sinh tai cắt móng, nhai 1 viên NexGard',        '2027-01-02', N'Hoàn tất'),
(NULL, 1, 1, '2026-05-10 10:00:00',  3.60, 38.5, N'Khám sức khỏe lần đầu & tẩy giun',               N'Phát triển bình thường',      N'Tẩy giun định kỳ, bổ sung men tiêu hóa',            '2026-08-14', N'Hoàn tất'),
(NULL, 1, 3, '2026-12-01 11:20:00',  4.35, 38.3, N'Kiểm tra cân nặng & chăm sóc lông móng',         N'Thể trạng tốt',                N'Vệ sinh tai, cắt móng định kỳ',                    '2027-03-01', N'Hoàn tất'),
(NULL, 3, 2, '2026-10-05 14:00:00', 25.80, 38.6, N'Khám định kỳ trước mùa lạnh',                    N'Khỏe mạnh',                    N'Bổ sung vitamin & kiểm tra tai',                   '2026-11-25', N'Hoàn tất');
GO

-- 6.8. Chi tiết phiếu khám
INSERT INTO dbo.ChiTietPhieuKham (MaPK, MaDV, SoLuong, DonGia, LieuDungGhiChu) VALUES
-- Phiếu 1 (08/2026): 150k + 300k + 50k = 500k
(1, 1, 1, 150000, N'Khám định kỳ'),
(1, 4, 1, 300000, N'Siêu âm ổ bụng tổng quát'),
(1, 9, 2,  25000, N'Bổ sung men tiêu hóa'),
-- Phiếu 2 (09/2026): 150k + 360k + 350k = 860k
(2, 1, 1, 150000, N'Khám da liễu'),
(2, 5, 1, 350000, N'Xét nghiệm kiểm tra ký sinh trùng máu'),
(2, 7, 2, 180000, N'1 viên/tháng'),
-- Phiếu 3 (10/2026): 150k + 280k + 80k = 510k
(3, 1, 1, 150000, N'Khám sàng lọc'),
(3, 3, 1, 280000, N'Tiêm 4 bệnh mèo'),
(3, 6, 1,  80000, N'Cắt móng vệ sinh tai'),
-- Phiếu 4 (11/2026): 150k + 250k = 400k
(4, 1, 1, 150000, N'Khám sàng lọc trước tiêm'),
(4, 2, 1, 250000, N'Tiêm dưới da vùng gáy'),
-- Phiếu 5 (11/2026): 150k + 80k + 220k = 450k
(5, 1, 1, 150000, N'Khám tai mũi họng'),
(5, 6, 1,  80000, N'Làm sạch ống tai'),
(5, 10, 1, 220000, N'Nhỏ 3 giọt/tai, sáng - tối trong 7 ngày'),
-- Phiếu 6 (11/2026): 150k + 350k + 65k + 50k = 615k
(6, 1, 1, 150000, N'Khám tổng quát'),
(6, 5, 1, 350000, N'Kiểm tra chỉ số bạch cầu'),
(6, 8, 1,  65000, N'Uống 1 viên x 2 lần/ngày sau ăn'),
(6, 9, 2,  25000, N'Pha nước hoặc trộn thức ăn 1 gói/ngày'),
-- Phiếu 7 (12/2026): 150k + 75k = 225k
(7, 1, 1, 150000, N'Khám nội khoa'),
(7, 9, 3,  25000, N'1 gói/ngày trong 3 ngày'),
-- Phiếu 8 (12/2026): 150k + 80k + 180k + 300k = 710k
(8, 1, 1, 150000, N'Khám tổng quát'),
(8, 4, 1, 300000, N'Siêu âm kiểm tra định kỳ'),
(8, 6, 1,  80000, N'Vệ sinh tai & cắt móng'),
(8, 7, 1, 180000, N'Nhai 1 viên trị ve rận'),
-- Phiếu 9, 10, 11 (Hồ sơ theo dõi sức khỏe)
(9,  1, 1, 150000, N'Khám lần đầu'),
(9,  9, 2,  25000, N'1 gói/ngày'),
(10, 6, 1,  80000, N'Vệ sinh tai, cắt móng định kỳ'),
(11, 1, 1, 150000, N'Khám định kỳ'),
(11, 6, 1,  80000, N'Vệ sinh tai');
GO

-- 6.9. Hóa đơn (cập nhật tổng tiền qua Stored Procedure)
INSERT INTO dbo.HoaDon (MaPK, MaKH, MaTK, NgayLap, TongTien, GiamGia, PhuongThucTT, TrangThai, GhiChu) VALUES
(1, 1, 4, '2026-08-14 09:50:00', 500000,     0, N'Chuyển khoản', N'Đã thanh toán',   N'Khám định kỳ'),
(2, 4, 4, '2026-09-20 11:10:00', 860000, 30000, N'Thẻ',          N'Đã thanh toán',   N'Ưu đãi gói khám da'),
(3, 5, 4, '2026-10-12 15:40:00', 510000,     0, N'Tiền mặt',     N'Đã thanh toán',   NULL),
(4, 1, 4, '2026-11-10 09:45:00', 400000,     0, N'Chuyển khoản', N'Đã thanh toán',   N'Khách quen'),
(5, 1, 4, '2026-11-18 15:10:00', 450000, 20000, N'Tiền mặt',     N'Đã thanh toán',   N'Giảm giá khách hàng thân thiết'),
(6, 2, 4, '2026-11-25 11:00:00', 615000,     0, N'Thẻ',          N'Đã thanh toán',   NULL),
(7, 3, 4, '2026-12-01 15:40:00', 225000,     0, N'Tiền mặt',     N'Chưa thanh toán', N'Chờ khách thanh toán tại quầy'),
(8, 5, 4, '2026-12-02 10:20:00', 710000, 10000, N'Chuyển khoản', N'Đã thanh toán',   N'Thanh toán QR');
GO

EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 1;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 2;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 3;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 4;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 5;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 6;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 7;
EXEC dbo.sp_CapNhatTongTienHoaDon @MaHD = 8;
GO

-- 6.10. Nhà cung cấp thuốc
INSERT INTO dbo.NhaCungCap (TenNCC, SoDienThoai, Email, DiaChi, TrangThai) VALUES
(N'Công ty Dược Thú Y Việt Vet',                 '02838112233', 'sales@vietvet.vn',    N'156 Cộng Hòa, Tân Bình, TP.HCM',       1),
(N'Công ty TNHH PetPharma Miền Nam',             '02839445566', 'order@petpharma.vn',  N'42 Nguyễn Văn Linh, Quận 7, TP.HCM',   1),
(N'Nhà phân phối Vắc-xin & Thuốc Thú y BioCare', '02837778899', 'contact@biocare.vn',  N'79 Điện Biên Phủ, Bình Thạnh, TP.HCM', 1);
GO

-- 6.11. Phiếu nhập kho thuốc mẫu
INSERT INTO dbo.PhieuNhapThuoc (MaNCC, MaDV, MaTK, NgayNhap, SoLuongNhap, GiaNhap, SoLo, HanSuDung, GhiChu) VALUES
(1,  7, 1, '2026-09-10 08:30:00',  20, 130000, 'NEX-2609', '2026-12-20', N'Lô nhập quý 3'),
(1,  8, 1, '2026-09-15 09:00:00', 100,  42000, 'AMX-2609', '2026-12-15', N'Kháng sinh dự phòng'),
(2,  9, 1, '2026-10-05 14:15:00', 150,  15000, 'BIO-2610', '2027-09-30', N'Men tiêu hóa bán chạy'),
(3, 10, 1, '2026-08-20 10:20:00',  15, 165000, 'SUR-2608', '2026-11-28', N'Cần kiểm tra lô sắp hết hạn'),
(2,  7, 1, '2026-11-12 15:40:00',  10, 132000, 'NEX-2611', '2026-12-20', N'Bổ sung thêm NexGard');
GO

/* ============================================================================
   7. KIỂM TRA NHANH SỐ DÒNG DỮ LIỆU SAU KHI CHẠY SCRIPT
   ============================================================================ */
SELECT TOP 20
    SCHEMA_NAME(t.schema_id) AS SchemaName,
    t.name                   AS TableName,
    SUM(p.rows)              AS TotalRows
FROM sys.tables AS t
INNER JOIN sys.partitions AS p ON t.object_id = p.object_id
WHERE p.index_id IN (0, 1)
GROUP BY t.schema_id, t.name
ORDER BY TableName ASC
OPTION (MAXDOP 1);
GO
