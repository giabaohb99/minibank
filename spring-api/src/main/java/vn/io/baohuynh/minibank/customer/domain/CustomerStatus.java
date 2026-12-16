package vn.io.baohuynh.minibank.customer.domain;

/** Trạng thái hồ sơ khách hàng. Lưu xuống DB bằng tên (VARCHAR), không bằng số thứ tự. */
public enum CustomerStatus {
    /** Đang hoạt động, được mở tài khoản và giao dịch. */
    ACTIVE,
    /** Bị khóa (nghi gian lận, theo yêu cầu cơ quan chức năng...): không mở thêm tài khoản. */
    LOCKED
}
