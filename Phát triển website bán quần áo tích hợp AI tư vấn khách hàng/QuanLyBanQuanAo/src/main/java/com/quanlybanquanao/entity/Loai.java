package com.quanlybanquanao.entity;

public final class Loai {
    private Loai() {}

    public enum TrangThaiDon {
        CHO_XAC_NHAN("Chờ xác nhận"), DA_XAC_NHAN("Đã xác nhận"), DANG_CHUAN_BI("Đang chuẩn bị"),
        DANG_GIAO("Đang giao"), DA_GIAO("Đã giao"), DA_HUY("Đã hủy"), DA_TRA_HANG("Đã trả hàng");
        private final String nhan;
        TrangThaiDon(String n) { nhan = n; }
        public String getNhan() { return nhan; }

        public java.util.List<TrangThaiDon> tiepTheo() {
            return switch (this) {
                case CHO_XAC_NHAN -> java.util.List.of(DA_XAC_NHAN, DA_HUY);
                case DA_XAC_NHAN -> java.util.List.of(DANG_CHUAN_BI, DA_HUY);
                case DANG_CHUAN_BI -> java.util.List.of(DANG_GIAO, DA_HUY);
                case DANG_GIAO -> java.util.List.of(DA_GIAO, DA_HUY);
                default -> java.util.List.of();
            };
        }
        public java.util.List<TrangThaiDon> getTiepTheo() { return tiepTheo(); }

        public TrangThaiDon truoc() {
            return switch (this) {
                case DA_XAC_NHAN -> CHO_XAC_NHAN;
                case DANG_CHUAN_BI -> DA_XAC_NHAN;
                case DANG_GIAO -> DANG_CHUAN_BI;
                default -> null;
            };
        }
        public TrangThaiDon getTruoc() { return truoc(); }
    }
    public enum PhuongThucTT {
        COD("Thanh toán khi nhận hàng"), CHUYEN_KHOAN("Chuyển khoản ngân hàng");
        private final String nhan;
        PhuongThucTT(String n) { nhan = n; }
        public String getNhan() { return nhan; }
    }
    public enum TrangThaiTT {
        CHUA_THANH_TOAN("Chưa thanh toán"), CHO_XAC_NHAN("Chờ xác nhận tiền"), DA_THANH_TOAN("Đã thanh toán"),
        CHO_HOAN_TIEN("Chờ hoàn tiền"), DA_HOAN_TIEN("Đã hoàn tiền"), DA_HUY("Đã hủy");
        private final String nhan;
        TrangThaiTT(String n) { nhan = n; }
        public String getNhan() { return nhan; }
    }
    public enum TrangThaiDoiTra {
        CHO_XU_LY("Chờ xử lý"), DA_DUYET("Đã duyệt"), TU_CHOI("Từ chối"), HOAN_TAT("Hoàn tất");
        private final String nhan;
        TrangThaiDoiTra(String n) { nhan = n; }
        public String getNhan() { return nhan; }
    }
    public enum TrangThaiPhien { AI, CHO_NHAN_VIEN, NHAN_VIEN_HO_TRO, DONG }
    public enum NguoiGui { KHACH, AI, NHANVIEN, HETHONG }
    public enum TrangThaiHoTro {
        MOI("Mới"), DANG_XU_LY("Đang xử lý"), DA_XONG("Đã xong");
        private final String nhan;
        TrangThaiHoTro(String n) { nhan = n; }
        public String getNhan() { return nhan; }
    }
}
