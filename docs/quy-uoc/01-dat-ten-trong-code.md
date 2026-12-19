# Quy ước 01: Đặt tên và tổ chức code Java

Áp dụng cho `spring-api/`. Code mới phải theo quy ước này. Code cũ lệch thì sửa khi chạm vào.

Nguyên tắc chung: **tên nói lên ý nghĩa nghiệp vụ, không nói cách cài đặt**. Đọc tên hàm là biết nó làm gì với tiền, không phải đoán.

## 1. Ngôn ngữ trong code

| Chỗ | Ngôn ngữ | Ví dụ |
|---|---|---|
| Tên package, class, hàm, biến, cột DB, đường dẫn API | Tiếng Anh | `TransferService.transfer()`, `daily_limit` |
| Chú thích (comment, Javadoc) | Tiếng Việt | `/** Khóa id nhỏ trước để không deadlock. */` |
| Thông báo lỗi trả cho người dùng | Tiếng Việt | `"Số dư không đủ"` |
| Log | Tiếng Việt hoặc Anh, nhưng nhất quán trong một module | |
| Tên test | Tiếng Anh, viết thành câu | `transferMoreThanBalanceIsRejected` |

Thuật ngữ ngân hàng dùng đúng từ tiếng Anh của ngành:

| Tiếng Việt | Dùng trong code |
|---|---|
| Khách hàng, mã CIF | `Customer`, `cifNo` |
| Tài khoản thanh toán | `Account` |
| Số dư | `balance` |
| Số dư khả dụng (trừ phần phong tỏa) | `availableBalance` |
| Bút toán, dòng bút toán | `JournalEntry`, `Posting` |
| Ghi Nợ / ghi Có | `DEBIT` / `CREDIT` |
| Lệnh chuyển tiền | `Transfer` |
| Phong tỏa | `freeze` / `FROZEN` |
| Hạn mức | `limit` (`dailyLimit`) |
| Phí | `fee` |
| Người lập / người duyệt | `maker` / `checker` |
| Đối soát | `reconciliation` |
| Sao kê | `statement` |
| Tất toán (tiết kiệm) | `settle` / `settlement` |

## 2. Package

Gốc: `vn.io.baohuynh.minibank` (tên miền đảo ngược). Dưới gốc chia **theo module nghiệp vụ trước**, trong module chia **theo tầng**:

```
vn.io.baohuynh.minibank
├── <module>/                 customer, account, ledger, transfer, iam, ...
│   ├── api/                  controller, DTO request/response (package con dto/)
│   ├── application/          service điều phối, @Transactional
│   ├── domain/               entity, value object, repository interface, exception nghiệp vụ
│   └── infrastructure/       (khi cần) gọi hệ thống ngoài: Napas, SMS, Kafka producer
└── shared/                   chỉ chứa thứ dùng chung, không biết gì về module nghiệp vụ
    ├── web/  error/  ratelimit/  ...
```

Luật phụ thuộc (sẽ kiểm bằng ArchUnit hoặc Spring Modulith ở GĐ3):

- `api` gọi `application`, `application` gọi `domain`. Không đi ngược chiều.
- `domain` không import gì của Spring Web. JPA annotation thì chấp nhận được.
- Module A chỉ gọi module B qua service công khai của B, không đụng vào repository của B.
- `shared` không import bất cứ module nghiệp vụ nào.

## 3. Class

| Loại | Mẫu tên | Ví dụ |
|---|---|---|
| Entity | Danh từ số ít | `Account`, `JournalEntry` |
| Repository | `<Entity>Repository` | `AccountRepository` |
| Service | `<Nghiệp vụ>Service` | `TransferService`, `LedgerService` |
| Controller | `<Tài nguyên>Controller` | `AccountController` |
| DTO nhận vào | `<Hành động><Tài nguyên>Request` | `OpenAccountRequest`, `CreateTransferRequest` |
| DTO trả ra | `<Tài nguyên>Response` | `AccountResponse`, `StatementLineResponse` |
| Exception | `<Chuyện gì sai>Exception` | `InsufficientBalanceException`, `AccountFrozenException` |
| Sự kiện | Động từ quá khứ | `TransferCompleted`, `AccountFrozen` |
| Cấu hình | `<Chủ đề>Config`, `<Chủ đề>Properties` | `RateLimitConfig`, `RateLimitProperties` |
| Filter / Interceptor | `<Việc>Filter` / `<Việc>Interceptor` | `RequestIdFilter`, `AccessLogInterceptor` |
| Interface có nhiều bản | Tên chung; bản cài đặt có tiền tố cách làm | `RateLimiter` → `RedisRateLimiter`, `InMemoryRateLimiter` |

Không dùng:
- Tiền tố `I` cho interface (`IAccountService`).
- Hậu tố `Impl` khi chỉ có một bản cài đặt. Có một bản thì không cần interface.
- Tên chung chung như `Manager`, `Helper`, `Utils`, `Data`, `Info`, `Processor`. Nếu phải đặt tên như vậy, thường là class đang làm quá nhiều việc.

DTO dùng `record`. Entity **không** dùng `record` (JPA cần class có thể thay đổi và có constructor rỗng).

## 4. Hàm

Hàm bắt đầu bằng **động từ**. Hàm nghiệp vụ dùng động từ nghiệp vụ, không dùng động từ CRUD.

| Nên | Không nên | Vì sao |
|---|---|---|
| `account.deposit(amount)` | `account.setBalance(balance + amount)` | Luật kiểm số tiền nằm trong `deposit`, gọi ở đâu cũng đúng |
| `account.freeze(reason)` | `account.setStatus("FROZEN")` | Không gán trạng thái sai chính tả, không nhảy trạng thái bừa |
| `transferService.transfer(cmd)` | `transferService.process(data)` | `process` không nói gì |
| `transfer.approve(checker)` | `transfer.update(...)` | |

Tiền tố có nghĩa cố định:

| Tiền tố | Nghĩa | Không tìm thấy thì |
|---|---|---|
| `get...` | Lấy, chắc chắn phải có | Ném `...NotFoundException` |
| `find...` | Tìm, có thể không có | Trả `Optional` hoặc danh sách rỗng |
| `list...` | Lấy nhiều, có phân trang | Trả trang rỗng |
| `exists...` / `is...` / `has...` / `can...` | Hỏi đúng sai | Trả `boolean` |
| `create...` / `open...` | Tạo mới | |
| `to...` / `from...` | Đổi kiểu | `AccountResponse.from(account)` |
| `validate...` / `check...` | Kiểm luật, sai thì ném lỗi | |

Không có setter công khai trên entity. Thay đổi trạng thái chỉ qua hàm nghiệp vụ.

## 5. Biến và hằng

- `camelCase` cho biến, `UPPER_SNAKE_CASE` cho hằng `static final`.
- Tên có đơn vị khi là số đo: `timeoutMs`, `retryAfterSeconds`, `ttl` kiểu `Duration` thì khỏi cần đơn vị.
- Tiền luôn là `BigDecimal`, tên rõ nghĩa: `amount`, `fee`, `balanceAfter`. So sánh bằng `compareTo`, không bằng `equals` (`1.0` và `1.00` khác nhau theo `equals`).
- Thời gian là `Instant` (thời điểm, lưu thành micro giây epoch qua `EpochMicrosConverter`) hoặc `LocalDate` (ngày nghiệp vụ, ví dụ ngày sao kê). Không dùng `Date`, `Calendar`. Không gọi `Instant.now()` rải rác trong nghiệp vụ: tiêm `Clock` để test được.
- `boolean` đặt tên như câu hỏi: `enabled`, `isFrozen`, `hasPendingApproval`.
- Không viết tắt trừ những từ ai cũng hiểu: `id`, `dto`, `url`, `otp`, `cif`.
- Biến tập hợp dùng số nhiều: `accounts`, `postings`.

## 6. Enum và trạng thái

- Tên enum số ít: `AccountStatus`, giá trị `UPPER_SNAKE_CASE`: `ACTIVE`, `FROZEN`, `CLOSED`.
- Lưu xuống DB bằng **tên** (`@Enumerated(EnumType.STRING)`), không bằng số thứ tự. Lưu số thứ tự thì chèn giá trị mới vào giữa là dữ liệu cũ đổi nghĩa.
- Chuyển trạng thái viết trong entity, kiểm trạng thái hiện tại trước khi đổi:

  ```java
  public void approve(UserId checker) {
      if (status != TransferStatus.PENDING_APPROVAL) {
          throw new InvalidTransferStateException(id, status, "approve");
      }
      if (checker.equals(makerId)) {
          throw new SelfApprovalException(id);
      }
      this.status = TransferStatus.APPROVED;
      this.checkerId = checker;
  }
  ```

## 7. Exception

- Exception nghiệp vụ kế thừa từ một trong các lớp gốc ở `shared/error`. Mỗi lớp gốc ứng với một mã HTTP, map **một lần** trong `GlobalExceptionHandler`:

  | Lớp gốc | HTTP | Ví dụ lớp con |
  |---|---|---|
  | `NotFoundException` | 404 | `AccountNotFoundException` |
  | `ConflictException` | 409 | `DuplicateNationalIdException`, `InvalidTransferStateException` |
  | `BusinessRuleException` | 422 | `InsufficientBalanceException`, `DailyLimitExceededException` |

- Message viết cho người dùng đọc, có đủ thông tin để hiểu, **không** chứa dữ liệu nhạy cảm (CCCD, mật khẩu, OTP).
- Không bắt `Exception` chung chung rồi nuốt. Bắt thì phải xử lý hoặc gói lại kèm nguyên nhân (`new XxxException(..., e)`).
- Không dùng exception để điều khiển luồng bình thường.

## 8. Chú thích (comment)

- Viết **vì sao**, không viết **cái gì**. Code đã nói cái gì.

  ```java
  // Không nên:  tăng i lên 1
  // Nên:        Khóa id nhỏ trước: 2 lệnh chuyển chéo A->B và B->A cùng lúc sẽ không chờ nhau mãi.
  ```
- Javadoc cho class và hàm công khai có luật nghiệp vụ.
- Chỗ cố ý làm đơn giản để sau sửa: ghi `// TODO(F4): ...` kèm mã chức năng.

## 9. Định dạng

- 4 dấu cách, không dùng tab. Dòng tối đa 120 ký tự.
- Thứ tự trong class: hằng, field, constructor, hàm công khai, hàm riêng.
- Import tường minh, không dùng `*`.
- Tiêm phụ thuộc qua constructor, field `private final`. Không dùng `@Autowired` trên field (trừ trong test).

## 10. Đọc thêm

- *Clean Code* (Robert C. Martin), chương 2 Meaningful Names, chương 3 Functions.
- *Effective Java* bản 3 (Joshua Bloch): mục 17 (giảm khả năng thay đổi), 49 (kiểm tham số), 69-77 (exception).
- Google Java Style Guide: https://google.github.io/styleguide/javaguide.html
