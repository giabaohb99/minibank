# Quy ước 02: Đặt tên và chọn kiểu dữ liệu trong MySQL

Áp dụng cho MySQL 8.4, InnoDB ([ADR-0005](../adr/0005-mysql-thay-postgres.md)). Lý thuyết transaction, khóa, index nằm ở [thiết kế 03](../thiet-ke/03-co-so-du-lieu.md). File này chỉ ghi **luật phải theo**.

Bảng mẫu đã theo đúng quy ước: [`V1__create_accounts.sql`](../../spring-api/src/main/resources/db/migration/V1__create_accounts.sql).

## 1. Đặt tên

Mọi tên đều `snake_case`, chữ thường, tiếng Anh, không dấu, không dùng từ khóa SQL (`order`, `group`, `key`, `status` thì được nhưng `order` thì không).

| Đối tượng | Mẫu | Ví dụ |
|---|---|---|
| Database | tên dự án | `minibank` |
| Bảng | danh từ **số nhiều** | `customers`, `accounts`, `journal_entries` |
| Bảng nối nhiều-nhiều | `<bảng_a>_<bảng_b>` theo thứ tự chữ cái | `roles_users` |
| Cột | danh từ số ít | `owner_name`, `balance` |
| Khóa chính | `id` | |
| Khóa ngoại | `<bảng số ít>_id` | `customer_id`, `from_account_id` |
| Cột thời điểm | `<động từ quá khứ>_at_epoch_us` | `created_at_epoch_us`, `approved_at_epoch_us`, `published_at_epoch_us` |
| Cột ngày nghiệp vụ | `<danh từ>_date` | `value_date`, `maturity_date` |
| Cột đúng/sai | `is_<tính từ>` hoặc `has_<danh từ>` | `is_internal` |
| Cột người thực hiện | `<vai trò>_id` hoặc `<động từ>_by` | `maker_id`, `created_by` |
| Cột số tiền | danh từ rõ nghĩa | `amount`, `fee`, `balance_after` |

Ràng buộc và index có tên **tường minh**. Khi lỗi xảy ra, MySQL báo tên này, đọc là biết vi phạm luật gì:

| Loại | Mẫu | Ví dụ |
|---|---|---|
| Khóa chính | `pk_<bảng>` | `pk_accounts` (MySQL luôn đổi thành `PRIMARY`, vẫn ghi để nhất quán) |
| Duy nhất | `uk_<bảng>_<cột>[_<cột>]` | `uk_customers_national_id` |
| Index thường | `ix_<bảng>_<cột>[_<cột>]` | `ix_postings_account_id_created_at_epoch_us` |
| Khóa ngoại | `fk_<bảng>_<bảng được trỏ tới>` | `fk_accounts_customers` |
| Kiểm tra | `ck_<bảng>_<ý nghĩa>` | `ck_accounts_balance_not_negative` |

Ví dụ: lỗi `Duplicate entry '079...' for key 'uk_customers_national_id'` cho biết ngay là trùng CCCD. Code bắt lỗi theo tên ràng buộc để đổi thành 409.

## 2. Chọn kiểu dữ liệu

| Dữ liệu | Kiểu MySQL | Kiểu Java | Ghi chú |
|---|---|---|---|
| Khóa chính | `BIGINT NOT NULL AUTO_INCREMENT` | `Long` | `INT` hết ở 2,1 tỷ, bảng giao dịch sẽ chạm tới |
| Khóa ngoại | `BIGINT NOT NULL` | `Long` hoặc quan hệ `@ManyToOne` | Cùng kiểu với cột được trỏ tới |
| **Tiền** | `DECIMAL(19,2)` | `BigDecimal` | **Không bao giờ** `FLOAT`/`DOUBLE`: 0,1 + 0,2 ≠ 0,3. VND không có số lẻ nhưng giữ 2 số để tính phí theo %, lãi |
| Tỷ lệ (lãi suất, % phí) | `DECIMAL(9,6)` | `BigDecimal` | 0,02% = `0.000200` |
| Thời điểm | `BIGINT`, số **micro giây** từ `1970-01-01 00:00:00 UTC` | `Instant` + `@Convert(converter = EpochMicrosConverter.class)` | Một con số không có múi giờ nên không lệch 7 tiếng vì cấu hình driver. Micro giây đủ để sắp thứ tự giao dịch. Không dùng `TIMESTAMP` (chỉ tới năm 2038). Xem [ADR-0007](../adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md) |
| Ngày nghiệp vụ | `DATE` | `LocalDate` | Ngày hạch toán, ngày đáo hạn: là ngày theo lịch VN, không phải thời điểm |
| Trạng thái, loại | `VARCHAR(20)` + `CHECK` | `enum` với `@Enumerated(STRING)` | Không dùng kiểu `ENUM` của MySQL: thêm giá trị phải `ALTER TABLE` khóa bảng |
| Đúng/sai | `BOOLEAN` (thực chất `TINYINT(1)`) | `boolean` | |
| Mã có số 0 đứng đầu | `VARCHAR` / `CHAR` | `String` | Số tài khoản, CCCD, SĐT, CIF: **không** lưu bằng số, mất số 0 đầu |
| Mã độ dài cố định | `CHAR(n)` | `String` | `CHAR(12)` cho CCCD, `CHAR(36)` cho UUID dạng chữ |
| UUID cần tra nhanh | `BINARY(16)` | `UUID` | Nhỏ hơn `CHAR(36)` hơn một nửa. Dùng cho `event_id`, `idempotency_key` ở bảng lớn |
| Tên người, nội dung ngắn | `VARCHAR(n)` với n hợp lý | `String` | Tên 100, email 254, nội dung chuyển khoản 255. Đặt giới hạn theo nghiệp vụ, không để mặc định |
| Văn bản dài | `TEXT` | `String` | Không index được toàn bộ, tránh dùng cho cột cần tìm |
| Dữ liệu bán cấu trúc | `JSON` | `String` hoặc kiểu riêng | Chỉ cho payload sự kiện (outbox), cấu hình. **Không** dùng để né thiết kế bảng |
| Khóa lạc quan | `version BIGINT NOT NULL DEFAULT 0` | `@Version long` | |

Bảng mã mặc định: `utf8mb4` / `utf8mb4_0900_ai_ci` (lưu đủ tiếng Việt có dấu và emoji). `ai_ci` nghĩa là so sánh không phân biệt dấu và hoa thường: `'Nguyễn' = 'nguyen'` là **đúng**. Cột cần so khớp chính xác (mã, token) dùng `COLLATE utf8mb4_bin`.

## 3. Cột bắt buộc ở mọi bảng nghiệp vụ

```sql
id          BIGINT      NOT NULL AUTO_INCREMENT,
...
created_at_epoch_us  BIGINT  NOT NULL,
updated_at_epoch_us  BIGINT  NOT NULL,   -- bảng chỉ thêm, không sửa (postings, journal_entries) thì bỏ cột này
version     BIGINT      NOT NULL DEFAULT 0,   -- bảng có cập nhật đồng thời (accounts, transfers)
```

Bảng sổ cái (`journal_entries`, `postings`) và bảng nhật ký (`audit_logs`, `outbox_events`) là **chỉ thêm**: không `UPDATE`, không `DELETE`. Sai thì ghi bút toán đảo, không sửa bút toán cũ.

## 4. NULL

- Mặc định `NOT NULL`. Chỉ cho `NULL` khi "chưa có" là một trạng thái có nghĩa (ví dụ `approved_at` khi chưa duyệt).
- Không dùng chuỗi rỗng `''` hay số `0` để thay cho "không có".

## 5. Ràng buộc

- Luật dữ liệu quan trọng phải có **ở cả code lẫn DB**. Code để báo lỗi dễ hiểu, DB để chặn khi code sai hoặc khi có người sửa tay.
  - Số dư không âm → `ck_accounts_balance_not_negative`.
  - CCCD không trùng → `uk_customers_national_id`.
  - Một lệnh chuyển chỉ chạy một lần → `uk_transfers_maker_id_idempotency_key`.
- Có khóa ngoại cho quan hệ trong cùng một module và giữa các module còn chung database. Khi tách service (GĐ4), khóa ngoại giữa 2 service bị bỏ, ghi vào ADR.
- Không dùng `ON DELETE CASCADE` cho dữ liệu tiền. Không xóa dữ liệu tiền.

## 6. Index

- Mỗi khóa ngoại có index (MySQL tự tạo nếu chưa có, nhưng nên ghi rõ trong migration).
- Index nhiều cột xếp theo thứ tự: cột lọc bằng `=` trước, cột lọc khoảng hoặc sắp xếp sau. Ví dụ sao kê lọc `account_id = ?` và sắp `created_at_epoch_us`: `ix_postings_account_id_created_at_epoch_us (account_id, created_at_epoch_us, id)`.
- Thêm index phải có lý do: câu truy vấn nào dùng, `EXPLAIN` trước và sau. Index làm chậm lệnh ghi và tốn chỗ.
- Chi tiết: [thiết kế 03, mục index](../thiet-ke/03-co-so-du-lieu.md#6-index).

## 7. Migration (Flyway)

- Tên file: `V<số>__<động_từ>_<đối_tượng>.sql`, số tăng dần, hai dấu gạch dưới.
  - `V2__create_customers.sql`
  - `V3__add_customer_id_to_accounts.sql`
  - `V7__create_ix_postings_account_id_created_at_epoch_us.sql`
- **Không sửa file đã chạy** ở bất kỳ môi trường dùng chung nào. Sai thì viết file mới để sửa.
- Mỗi file làm một việc, chạy được trên bảng đang có dữ liệu.
- Đổi tên hoặc xóa cột theo kiểu **mở rộng rồi thu hẹp** (expand-contract), để app cũ và app mới chạy cùng lúc được:
  1. Thêm cột mới.
  2. Code ghi cả hai cột.
  3. Chép dữ liệu cũ sang cột mới.
  4. Code chỉ đọc cột mới.
  5. Bỏ cột cũ ở một migration sau.
- Dữ liệu mẫu cho máy cá nhân để ở `db/seed/` (chạy bằng profile `local`), không trộn vào migration chạy trên mọi môi trường.

## 8. Ánh xạ JPA

```java
@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "daily_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal dailyLimit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // mặc định của @ManyToOne là EAGER: luôn đổi thành LAZY
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Version
    private long version;
}
```

- Tên cột Java `camelCase` tự đổi thành `snake_case` (Spring Boot đã cấu hình sẵn), chỉ ghi `name` khi khác.
- `ddl-auto: validate`: Hibernate không tạo bảng, chỉ kiểm entity khớp với bảng do Flyway tạo.
- Không dùng `@OneToMany` hai chiều nếu không thật cần. Muốn lấy danh sách con thì gọi repository có phân trang.

## 9. Đọc thêm

- MySQL 8.4 Reference Manual, chương Data Types: https://dev.mysql.com/doc/refman/8.4/en/data-types.html
- Flyway, Migrations: https://documentation.red-gate.com/flyway
- Vlad Mihalcea, *High-Performance Java Persistence* và blog https://vladmihalcea.com (JPA + MySQL, kiểu dữ liệu, khóa)
