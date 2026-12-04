-- ============================================================================
-- HỆ THỐNG QUẢN LÝ STUDIO CHỤP ẢNH - AURA MEDIA STUDIO
-- CSDL: Microsoft SQL Server 2022 (T-SQL)
-- Mật khẩu mặc định cho tất cả tài khoản mẫu: Studio@123
-- SHA-256('Studio@123') = e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf
-- ============================================================================

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'QuanLyStudio')
BEGIN
    CREATE DATABASE QuanLyStudio;
END
GO

USE QuanLyStudio;
GO

-- Xóa bảng cũ theo thứ tự phụ thuộc khóa ngoại (nếu chạy lại script)
IF OBJECT_ID('tbl_AuditLog', 'U') IS NOT NULL DROP TABLE tbl_AuditLog;
IF OBJECT_ID('tbl_DonNghiPhep', 'U') IS NOT NULL DROP TABLE tbl_DonNghiPhep;
IF OBJECT_ID('tbl_LichLam', 'U') IS NOT NULL DROP TABLE tbl_LichLam;
IF OBJECT_ID('tbl_DonHang', 'U') IS NOT NULL DROP TABLE tbl_DonHang;
IF OBJECT_ID('tbl_BienBan', 'U') IS NOT NULL DROP TABLE tbl_BienBan;
IF OBJECT_ID('tbl_TaiKhoan', 'U') IS NOT NULL DROP TABLE tbl_TaiKhoan;
IF OBJECT_ID('tbl_GoiChup', 'U') IS NOT NULL DROP TABLE tbl_GoiChup;
IF OBJECT_ID('tbl_PhongConcept', 'U') IS NOT NULL DROP TABLE tbl_PhongConcept;
IF OBJECT_ID('tbl_KhachHang', 'U') IS NOT NULL DROP TABLE tbl_KhachHang;
IF OBJECT_ID('tbl_NhanVien', 'U') IS NOT NULL DROP TABLE tbl_NhanVien;
GO

-- ============================================================================
-- 08 BẢNG CHÍNH (KHỚP 100% BÁO CÁO & SƠ ĐỒ ERD)
-- ============================================================================

CREATE TABLE tbl_NhanVien (
    MaNV        VARCHAR(20)     NOT NULL,
    HoTen       NVARCHAR(100)   NOT NULL,
    ChucVu      NVARCHAR(50)    NOT NULL,
    SDT         VARCHAR(15)     NOT NULL,
    NgayCong    INT             NOT NULL DEFAULT 0,
    TrangThai   NVARCHAR(30)    NOT NULL DEFAULT N'Đang làm việc',
    CONSTRAINT PK_tbl_NhanVien PRIMARY KEY (MaNV),
    CONSTRAINT CK_NhanVien_NgayCong CHECK (NgayCong >= 0)
);
GO

CREATE TABLE tbl_TaiKhoan (
    MaTK        VARCHAR(20)     NOT NULL,
    MaNV        VARCHAR(20)     NOT NULL,
    TenDangNhap VARCHAR(50)     NOT NULL,
    MatKhauHash VARCHAR(100)    NOT NULL,
    VaiTro      NVARCHAR(30)    NOT NULL,
    TrangThai   NVARCHAR(20)    NOT NULL DEFAULT N'Hoạt động',
    CONSTRAINT PK_tbl_TaiKhoan PRIMARY KEY (MaTK),
    CONSTRAINT UQ_TaiKhoan_TenDangNhap UNIQUE (TenDangNhap),
    CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY (MaNV) REFERENCES tbl_NhanVien(MaNV)
);
GO

CREATE TABLE tbl_BienBan (
    MaBienBan       VARCHAR(20)     NOT NULL,
    MaNV            VARCHAR(20)     NOT NULL,
    NoiDungSuVu     NVARCHAR(255)   NOT NULL,
    ChiPhiBoiThuong BIGINT          NULL DEFAULT 0,
    NgayLap         DATE            NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    CONSTRAINT PK_tbl_BienBan PRIMARY KEY (MaBienBan),
    CONSTRAINT FK_BienBan_NhanVien FOREIGN KEY (MaNV) REFERENCES tbl_NhanVien(MaNV),
    CONSTRAINT CK_BienBan_ChiPhi CHECK (ChiPhiBoiThuong >= 0)
);
GO

CREATE TABLE tbl_KhachHang (
    MaKH        VARCHAR(20)     NOT NULL,
    HoTen       NVARCHAR(100)   NOT NULL,
    SDT         VARCHAR(15)     NOT NULL,
    Email       VARCHAR(100)    NULL,
    DiaChi      NVARCHAR(200)   NULL,
    CONSTRAINT PK_tbl_KhachHang PRIMARY KEY (MaKH),
    CONSTRAINT UQ_KhachHang_SDT UNIQUE (SDT)
);
GO

CREATE TABLE tbl_PhongConcept (
    MaPhong     VARCHAR(20)     NOT NULL,
    TenPhong    NVARCHAR(100)   NOT NULL,
    GiaTheoGio  BIGINT          NOT NULL,
    TrangThai   NVARCHAR(30)    NOT NULL DEFAULT N'Sẵn sàng',
    CONSTRAINT PK_tbl_PhongConcept PRIMARY KEY (MaPhong),
    CONSTRAINT CK_Phong_Gia CHECK (GiaTheoGio >= 0)
);
GO

CREATE TABLE tbl_GoiChup (
    MaGoi           VARCHAR(20)     NOT NULL,
    TenGoi          NVARCHAR(100)   NOT NULL,
    GiaGoi          BIGINT          NOT NULL,
    SoAnhChinhSua   INT             NOT NULL DEFAULT 10,
    TrangThai       NVARCHAR(30)    NOT NULL DEFAULT N'Đang kinh doanh',
    CONSTRAINT PK_tbl_GoiChup PRIMARY KEY (MaGoi),
    CONSTRAINT UQ_GoiChup_TenGoi UNIQUE (TenGoi),
    CONSTRAINT CK_GoiChup_Gia CHECK (GiaGoi > 0)
);
GO

CREATE TABLE tbl_DonHang (
    MaDH        VARCHAR(20)     NOT NULL,
    MaKH        VARCHAR(20)     NOT NULL,
    MaPhong     VARCHAR(20)     NOT NULL,
    MaGoi       VARCHAR(20)     NOT NULL,
    NgayChup    DATETIME        NOT NULL,
    TongTien    BIGINT          NOT NULL,
    TienCoc     BIGINT          NOT NULL DEFAULT 0,
    TrangThai   NVARCHAR(30)    NOT NULL DEFAULT N'Chờ chụp',
    CONSTRAINT PK_tbl_DonHang PRIMARY KEY (MaDH),
    CONSTRAINT FK_DonHang_KhachHang FOREIGN KEY (MaKH) REFERENCES tbl_KhachHang(MaKH),
    CONSTRAINT FK_DonHang_PhongConcept FOREIGN KEY (MaPhong) REFERENCES tbl_PhongConcept(MaPhong),
    CONSTRAINT FK_DonHang_GoiChup FOREIGN KEY (MaGoi) REFERENCES tbl_GoiChup(MaGoi),
    CONSTRAINT CK_DonHang_Tien CHECK (TongTien >= 0 AND TienCoc >= 0 AND TienCoc <= TongTien)
);
GO

CREATE TABLE tbl_LichLam (
    MaLich          VARCHAR(20)     NOT NULL,
    MaNV            VARCHAR(20)     NOT NULL,
    MaDH            VARCHAR(20)     NOT NULL,
    NgayLam         DATE            NOT NULL,
    CaLam           NVARCHAR(30)    NOT NULL,
    TrangThaiDoiCa  NVARCHAR(30)    NULL DEFAULT N'Không',
    CONSTRAINT PK_tbl_LichLam PRIMARY KEY (MaLich),
    CONSTRAINT FK_LichLam_NhanVien FOREIGN KEY (MaNV) REFERENCES tbl_NhanVien(MaNV),
    CONSTRAINT FK_LichLam_DonHang FOREIGN KEY (MaDH) REFERENCES tbl_DonHang(MaDH)
);
GO

-- ============================================================================
-- 02 BẢNG PHỤ TRỢ CHO AUDIT LOG & ĐƠN NGHỈ PHÉP (KHÔNG ĐỔI CẤU TRÚC 8 BẢNG CHÍNH)
-- ============================================================================

CREATE TABLE tbl_AuditLog (
    MaLog       INT IDENTITY(1,1)   NOT NULL,
    TenDangNhap VARCHAR(50)         NOT NULL,
    HanhDong    NVARCHAR(100)       NOT NULL,
    ChiTiet     NVARCHAR(300)       NULL,
    ThoiGian    DATETIME            NOT NULL DEFAULT GETDATE(),
    CONSTRAINT PK_tbl_AuditLog PRIMARY KEY (MaLog)
);
GO

CREATE TABLE tbl_DonNghiPhep (
    MaDon       VARCHAR(20)     NOT NULL,
    MaNV        VARCHAR(20)     NOT NULL,
    TuNgay      DATE            NOT NULL,
    DenNgay     DATE            NOT NULL,
    LyDo        NVARCHAR(255)   NOT NULL,
    TrangThai   NVARCHAR(30)    NOT NULL DEFAULT N'Chờ duyệt',
    CONSTRAINT PK_tbl_DonNghiPhep PRIMARY KEY (MaDon),
    CONSTRAINT FK_NghiPhep_NhanVien FOREIGN KEY (MaNV) REFERENCES tbl_NhanVien(MaNV),
    CONSTRAINT CK_NghiPhep_Ngay CHECK (DenNgay >= TuNgay)
);
GO

-- Chỉ mục tối ưu tra cứu
CREATE NONCLUSTERED INDEX IX_KhachHang_SDT   ON tbl_KhachHang(SDT);
CREATE NONCLUSTERED INDEX IX_DonHang_Ngay    ON tbl_DonHang(NgayChup);
CREATE NONCLUSTERED INDEX IX_LichLam_NV_Ngay ON tbl_LichLam(MaNV, NgayLam, CaLam);
GO

-- ============================================================================
-- DỮ LIỆU MẪU (MOCK DATA)
-- ============================================================================

INSERT INTO tbl_NhanVien (MaNV, HoTen, ChucVu, SDT, NgayCong, TrangThai) VALUES
('NV01', N'Nguyễn Hoàng Nam', N'Quản lý Studio',  '0912345678', 26, N'Đang làm việc'),
('NV02', N'Trần Minh Anh',    N'NV tư vấn',       '0987654321', 25, N'Đang làm việc'),
('NV03', N'Lê Quốc Duy',      N'Thợ chụp chính',  '0934567890', 24, N'Đang làm việc'),
('NV04', N'Phạm Khánh Linh',  N'Kế toán',         '0978123456', 26, N'Đang làm việc'),
('NV05', N'Hoàng Anh Tuấn',   N'QL Thiết bị',     '0965432198', 22, N'Đang làm việc');

INSERT INTO tbl_TaiKhoan (MaTK, MaNV, TenDangNhap, MatKhauHash, VaiTro, TrangThai) VALUES
('TK01', 'NV01', 'ql_studio',  'e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf', N'QL Studio',   N'Hoạt động'),
('TK02', 'NV02', 'tv_minhanh', 'e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf', N'NV tư vấn',   N'Hoạt động'),
('TK03', 'NV03', 'photo_duy',  'e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf', N'Thợ chụp',    N'Hoạt động'),
('TK04', 'NV04', 'kt_linh',    'e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf', N'Kế toán',     N'Hoạt động'),
('TK05', 'NV05', 'tb_tuan',    'e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf', N'QL Thiết bị', N'Bị khóa');

INSERT INTO tbl_BienBan (MaBienBan, MaNV, NoiDungSuVu, ChiPhiBoiThuong, NgayLap) VALUES
('BB01', 'NV03', N'Làm vỡ chóa đèn Godox SL60W trong ca chụp chiều', 450000, '2026-04-12'),
('BB02', 'NV05', N'Bàn giao chậm phông nền trắng cho ca sáng',            0, '2026-04-18');

INSERT INTO tbl_KhachHang (MaKH, HoTen, SDT, Email, DiaChi) VALUES
('KH01', N'Phạm Thu Hà',     '0901122334', 'thuha@gmail.com',    N'Ba Đình, Hà Nội'),
('KH02', N'Đỗ Quang Huy',    '0918877665', 'quanghuy@gmail.com', N'Cầu Giấy, Hà Nội'),
('KH03', N'Vũ Ngọc Diệp',    '0983456789', 'ngocdiep@gmail.com', N'Đống Đa, Hà Nội'),
('KH04', N'Bùi Minh Chiến',  '0945112299', 'minhchien@gmail.com',N'Thanh Xuân, Hà Nội');

INSERT INTO tbl_PhongConcept (MaPhong, TenPhong, GiaTheoGio, TrangThai) VALUES
('P01', N'Phòng Minimalist Trắng',  450000, N'Sẵn sàng'),
('P02', N'Phòng Vintage Cổ Điển',   600000, N'Sẵn sàng'),
('P03', N'Phòng Hàn Quốc Pastel',   550000, N'Sẵn sàng');

INSERT INTO tbl_GoiChup (MaGoi, TenGoi, GiaGoi, SoAnhChinhSua, TrangThai) VALUES
('G01', N'Gói Kỷ Yếu Cá Nhân',     1500000, 15, N'Đang kinh doanh'),
('G02', N'Gói Pre-Wedding Studio',  6500000, 40, N'Đang kinh doanh'),
('G03', N'Gói Gia Đình Hạnh Phúc',  3200000, 25, N'Đang kinh doanh'),
('G04', N'Gói Lookbook Thương Hiệu',4800000, 30, N'Đang kinh doanh');

INSERT INTO tbl_DonHang (MaDH, MaKH, MaPhong, MaGoi, NgayChup, TongTien, TienCoc, TrangThai) VALUES
('DH01', 'KH01', 'P01', 'G01', '2026-05-15 09:00:00', 1500000,  500000, N'Đã đặt cọc'),
('DH02', 'KH02', 'P02', 'G02', '2026-05-16 14:00:00', 6500000, 2000000, N'Chờ chụp'),
('DH03', 'KH03', 'P03', 'G03', '2026-05-10 08:30:00', 3200000, 3200000, N'Đã hoàn tất');

INSERT INTO tbl_LichLam (MaLich, MaNV, MaDH, NgayLam, CaLam, TrangThaiDoiCa) VALUES
('LL01', 'NV03', 'DH01', '2026-05-15', N'Ca sáng (08h-12h)',  N'Không'),
('LL02', 'NV03', 'DH02', '2026-05-16', N'Ca chiều (13h-17h)', N'Chờ duyệt'),
('LL03', 'NV02', 'DH01', '2026-05-15', N'Ca sáng (08h-12h)',  N'Không');

INSERT INTO tbl_DonNghiPhep (MaDon, MaNV, TuNgay, DenNgay, LyDo, TrangThai) VALUES
('NP01', 'NV03', '2026-05-20', '2026-05-21', N'Việc gia đình tại quê', N'Chờ duyệt'),
('NP02', 'NV05', '2026-05-05', '2026-05-05', N'Khám sức khỏe định kỳ', N'Đã duyệt');

INSERT INTO tbl_AuditLog (TenDangNhap, HanhDong, ChiTiet) VALUES
('ql_studio', N'Khởi tạo hệ thống', N'Tạo dữ liệu mẫu ban đầu cho Aura Media Studio');
GO
