# 02. Đặc tả MiniBank API (Spring Boot + MySQL + Redis)

Trạng thái: đề xuất (16/12/2026). Tài liệu sống, sửa khi làm từng chức năng.

Tài liệu này biến [mô tả bài toán](01-mo-ta-bai-toan.md) thành **danh sách chức năng làm được ngay** trên module [`spring-api/`](../spring-api/README.md). Mỗi chức năng là một lát cắt dọc chạy được: có bảng dữ liệu, API, luật nghiệp vụ, cách làm từng bước, ca kiểm trên Postman và câu hỏi phỏng vấn đi kèm.

Quyết định liên quan: [ADR-0004](adr/0004-vao-spring-som.md) (vào Spring sớm), [ADR-0005](adr/0005-mysql-thay-postgres.md) (MySQL thay Postgres).

## 1. Phạm vi

**Làm:** khách hàng, tài khoản, sổ cái bút toán kép, nạp/rút tại quầy, chuyển tiền nội bộ, sao kê, đăng nhập và phân quyền, OTP và duyệt giao dịch lớn, biểu phí có cache.

**Chưa làm ở đây** (để GĐ4-GĐ5 trong [lộ trình](00-muc-tieu-va-lo-trinh.md)): liên ngân hàng/Napas, Kafka, tiết kiệm, đối soát cuối ngày, Keycloak.

**Không làm:** giao diện. Gọi API bằng Postman (và Swagger UI có sẵn).

## 2. Hạ tầng

| Thành phần | Bản | Dùng để |
|---|---|---|
| Java | 21 | |
| Spring Boot | 4.2 | Web MVC, Validation, Data JPA, Security, Cache, Actuator |
| MySQL | 8.4 LTS | Dữ liệu chính. Flyway quản lý bảng |
| Redis | 7 | Rate limit, idempotency key, OTP, cache biểu phí, thu hồi token |
| Docker Compose | có sẵn trên máy | Chạy MySQL + Redis bằng 1 lệnh |
| Testcontainers | | Test chạy MySQL/Redis thật trong Docker, không dùng H2 |
| Postman | | Collection + environment để trong `spring-api/postman/`, import là chạy |

**Redis làm 5 việc**, mỗi việc ứng với một chức năng bên dưới:

| Việc | Kiểu key | TTL | Chức năng |
|---|---|---|---|
| Rate limit dùng chung cho nhiều bản app | `rl:{user hoặc ip}:{read/write}` | vài giây | F0, F8 |
| Chống trừ tiền 2 lần | `idem:{userId}:{Idempotency-Key}` | 24 giờ | F4 |
| Mã OTP | `otp:{transferId}` | 5 phút | F7 |
| Cache biểu phí | `fees::{loại}` | 10 phút | F8 |
| Token đã đăng xuất | `jwt:revoked:{jti}` | bằng hạn token | F6 |

Nguyên tắc: **Redis chỉ giữ thứ mất đi cũng không sai tiền.** Số dư và sổ cái luôn nằm ở MySQL. Redis chết thì hệ thống chậm hơn hoặc từ chối bớt, chứ không được trừ sai.

## 3. Mô hình dữ liệu (đích đến sau F7)

```
customers 1──n accounts 1──n postings n──1 journal_entries
                  │                              │
                  └── transfers ─────────────────┘ (mỗi lệnh chuyển sinh 1 bút toán)
users 1──1 customers (khách) | users có role TELLER/CHECKER
fee_rules
```

| Bảng | Cột chính |
|---|---|
| `customers` | id, cif_no (unique), full_name, national_id (CCCD, unique), phone, status, created_at_epoch_us, updated_at_epoch_us |
| `accounts` | id, number (unique), customer_id, type (CUSTOMER/INTERNAL), balance DECIMAL(19,2), status (ACTIVE/FROZEN/CLOSED), daily_limit, version, created_at_epoch_us |
| `journal_entries` | id, type (DEPOSIT/WITHDRAW/TRANSFER/FEE), reference, created_by, created_at_epoch_us |
| `postings` | id, entry_id, account_id, direction (DEBIT/CREDIT), amount, balance_after |
| `transfers` | id, from_account_id, to_account_id, amount, fee, status (COMPLETED/PENDING_OTP/PENDING_APPROVAL/REJECTED), idempotency_key, maker_id, checker_id, created_at_epoch_us |
| `users` | id, username (unique), password_hash, role (CUSTOMER/TELLER/CHECKER), customer_id |
| `fee_rules` | id, type, min_amount, max_amount, fee |

Luật bất biến (có test canh giữ):
1. Mỗi `journal_entry` có tổng DEBIT = tổng CREDIT.
2. `accounts.balance` = tổng CREDIT − tổng DEBIT của các posting thuộc tài khoản đó.
3. Tổng số dư mọi tài khoản (kể cả tài khoản nội bộ) không đổi sau một lệnh chuyển.
4. Số dư tài khoản khách không bao giờ âm.

## 4. Danh sách chức năng

Làm theo đúng thứ tự. Mỗi chức năng xong khi: test tự động xanh, các ca trên Postman chạy đúng, ghi 1 dòng vào [tiến độ](tien-do.md).

| Mã | Chức năng | Tình huống ([01 mục 5](01-mo-ta-bai-toan.md#5-tình-huống-nghiệp-vụ-dùng-làm-bài-tập)) | Kiến thức chính | Bài Java core đi kèm |
|---|---|---|---|---|
| F0 | Hạ tầng MySQL + Redis | | Docker Compose, profile, Flyway MySQL, Testcontainers | |
| F1 | Khách hàng (CIF) | T13 | Validation, unique, che dữ liệu | Bài 4 Exception |
| F2 | Tài khoản | | Quan hệ JPA, phân trang, trạng thái | Bài 3 equals/hashCode |
| F3 | Sổ cái + nạp/rút tại quầy | T01, T06 | Bút toán kép, `@Transactional`, BigDecimal | Bài 6 Interface |
| F4 | Chuyển tiền nội bộ | T02, T03, T04, T05 | Khóa bi quan, thứ tự khóa, idempotency | Bài 7 Đa luồng |
| F5 | Sao kê | T07 | N+1, index, phân trang theo con trỏ, đo hiệu năng | Bài 5 Collections/Stream |
| F6 | Đăng nhập và phân quyền | T08 | Spring Security, JWT, IDOR | |
| F7 | OTP và duyệt giao dịch lớn | T09 | Trạng thái lệnh, maker-checker, TTL | |
| F8 | Biểu phí có cache, rate limit theo user | | `@Cacheable`, xóa cache, Redis rate limit | |

### F0. Hạ tầng MySQL + Redis

**Trạng thái: xong 16/12/2026.** Kết quả và cách làm lại từng bước: [README của spring-api](../spring-api/README.md#f0-đã-dựng-những-gì-để-tự-làm-lại-được). Khác với kế hoạch: MySQL dùng cổng 3307, Redis 6380 (máy đã có MySQL khác ở 3306); Redis chết thì cho qua ([ADR-0006](adr/0006-rate-limit-redis-fail-open.md)).

**Mục tiêu:** `docker compose up -d` là có MySQL và Redis; app chạy với MySQL thay cho H2; test chạy trên MySQL thật.

**Cách làm:**
1. Tạo `spring-api/compose.yaml` gồm `mysql:8.4` (cổng 3306, volume dữ liệu) và `redis:7` (cổng 6379). Mật khẩu đọc từ file `.env`; chỉ commit `.env.example` có giá trị mẫu. Kiểm `.gitignore` đã chặn `.env`.
2. `pom.xml`: thêm `mysql-connector-j`, `flyway-mysql`, `spring-boot-starter-data-redis`, `spring-boot-testcontainers`, `testcontainers` cho `mysql`. Giữ H2 ở phạm vi test nếu cần test nhanh.
3. `application.yml` tách profile: `local` (MySQL, Redis trong compose), `test` (Testcontainers). Mật khẩu lấy qua biến môi trường `${DB_PASSWORD}`, không ghi thẳng.
4. Sửa `V1__create_accounts.sql` cho đúng cú pháp MySQL (`BIGINT AUTO_INCREMENT`, `DECIMAL(19,2)`, `DATETIME(6)`), `ENGINE=InnoDB`, `utf8mb4`. Chưa có dữ liệu thật nên sửa thẳng V1 được; sau mốc này chỉ thêm V2, V3, không sửa file cũ.
5. Đổi `RateLimiter` sang Redis: mỗi lần gọi chạy một đoạn Lua (đọc số token, cộng phần hồi, trừ 1, ghi lại) để thao tác là nguyên tử. Giữ nguyên `RateLimitFilter`, chỉ thay phần lưu trữ.
6. Tạo `spring-api/postman/minibank.postman_collection.json` và `local.postman_environment.json` (biến `baseUrl`).

**Kiểm trên Postman:**
- `GET {{baseUrl}}/actuator/health` → 200, có `db: UP`, `redis: UP`.
- Chạy 2 bản app ở 2 cổng, bắn POST xen kẽ vào cả hai: tổng lượt được qua vẫn là 10, chứng minh bộ đếm dùng chung.
- `docker compose stop redis` rồi gọi API: app không sập, trả lỗi rõ ràng hoặc cho qua (ghi quyết định vào ADR).

**Hỏi phỏng vấn:** vì sao test không dùng H2? Rate limit trong bộ nhớ hỏng ở đâu khi có 3 bản app? Redis chết thì nên chặn hết hay cho qua hết (fail-closed / fail-open)?

### F1. Khách hàng (CIF)

**Mục tiêu:** giao dịch viên tạo và tra cứu hồ sơ khách hàng.

**Trạng thái: phần mẫu xong 16/12/2026, F1.1 khóa/mở khóa đã có, còn bài tập F1.2 đổi SĐT.** Bài giảng: [giao-an/gd2/f1-khach-hang.md](giao-an/gd2/f1-khach-hang.md).

**API:**
| Method | Đường dẫn | Ai gọi | Kết quả |
|---|---|---|---|
| POST | `/api/v1/customers` | TELLER | 201 + Location |
| GET | `/api/v1/customers/{cifNo}` | TELLER | 200 |
| GET | `/api/v1/customers?q=&page=&size=` | TELLER | 200, phân trang. `q` là SĐT, mã CIF hoặc phần đầu họ tên (không phân biệt dấu) |
| POST | `/api/v1/customers/lookup` body `{national_id}` | TELLER | 200 hoặc 404. Tra theo CCCD bằng body để số CCCD không nằm trên URL |
| POST | `/api/v1/customers/status`, body `{cif_no, status}` | TELLER | 200 khi đổi trạng thái, 400 khi body sai, 404 khi CIF chưa tồn tại, 409 khi trùng trạng thái. `status` là `LOCKED` hoặc `ACTIVE`. |
| PATCH | `/api/v1/customers/{cifNo}` body `{phone}` | TELLER | 200 (bài tập F1.2) |

**Luật:**
- CCCD đúng 12 chữ số, không trùng. Trùng → 409.
- Số điện thoại VN 10 số bắt đầu bằng 0.
- `cif_no` sinh tự động, 8 chữ số.
- Response và log chỉ hiện CCCD dạng `0791******34`.

**Cách làm:**
1. Tạo module `customer/` với 3 tầng `api`, `application`, `domain` giống `account/`.
2. Migration `V2__create_customers.sql`, có unique index trên `national_id`.
3. Thêm `ConflictException` vào `shared/error`, map sang 409 trong `GlobalExceptionHandler`.
4. Che CCCD bằng một hàm trong DTO response; thêm test chứng minh log không chứa CCCD đầy đủ.

Body tạo hồ sơ dùng `full_name`, `national_id` và `phone` theo `RegisterCustomerRequest`. Mọi JSON vào và ra đều `snake_case` (xem [quy ước API](quy-uoc/03-thiet-ke-api.md#3-dữ-liệu-gửi-và-nhận)). Mỗi hồ sơ trong response dùng `cif_no`, `full_name`, `national_id`, `phone`, `status`, `time_created` và `time_updated` theo `CustomerResponse`.

**Kiểm trên Postman.** Tạo khách hợp lệ và lưu `cif_no` từ response vào biến `cifNo`. Tạo lại cùng CCCD sẽ trả 409. CCCD 11 số trả 400 với `errors.national_id`. Khi tra theo CIF, kiểm tra CCCD đã bị che.

**Hỏi phỏng vấn:** kiểm trùng bằng `existsBy...` trước khi lưu có đủ không, khi 2 request cùng lúc? (Không: phải dựa vào unique index và bắt lỗi vi phạm ràng buộc.)

### F2. Tài khoản

**Mục tiêu:** mở tài khoản cho một khách đã có, xem số dư, phong tỏa.

**API:**
| Method | Đường dẫn | Ai gọi |
|---|---|---|
| POST | `/api/v1/customers/{cifNo}/accounts` | TELLER |
| GET | `/api/v1/accounts/{number}` | TELLER, chủ tài khoản |
| GET | `/api/v1/customers/{cifNo}/accounts` | TELLER, chính khách đó |
| POST | `/api/v1/accounts/{number}/freeze` và `/unfreeze` | CHECKER |

**Luật:**
- Mỗi khách tối đa 5 tài khoản thanh toán.
- Khách bị khóa thì không mở thêm được.
- Tài khoản FROZEN vẫn xem được, không nhận và không chuyển tiền.
- Hạn mức chuyển mỗi ngày mặc định 100 triệu.

**Cách làm:**
1. Sửa `Account` hiện có: bỏ `ownerName`, thêm quan hệ `@ManyToOne` tới `Customer` (để `LAZY`), thêm `status`, `dailyLimit`, `@Version`.
2. Thêm migration mới cho các cột và khóa ngoại của F2.
3. Thay đổi trạng thái đặt trong entity (`freeze()`, `unfreeze()`), không để service tự gán chuỗi trạng thái.
4. Bỏ API nạp tiền cũ `POST /accounts/{number}/deposits`; nạp tiền chuyển sang F3 vì phải ghi sổ cái.

**Kiểm trên Postman:** mở tài khoản cho khách vừa tạo ở F1 (lưu `accountNumber`); mở tài khoản thứ 6 (422); phong tỏa rồi xem (200, `status: FROZEN`).

**Hỏi phỏng vấn:** `LAZY` và `EAGER` khác gì, vì sao để `open-in-view: false`? `@Version` dùng để làm gì?

### F3. Sổ cái + nạp/rút tại quầy

**Mục tiêu:** mọi biến động tiền đều đi qua sổ cái bút toán kép.

**API:**
| Method | Đường dẫn | Ai gọi |
|---|---|---|
| POST | `/api/v1/accounts/{number}/deposits` | TELLER |
| POST | `/api/v1/accounts/{number}/withdrawals` | TELLER |
| GET | `/api/v1/ledger/entries/{id}` | TELLER, CHECKER |
| GET | `/api/v1/ledger/check` | CHECKER, kiểm tổng Nợ = tổng Có |

**Luật:**
- Có một tài khoản nội bộ "Quỹ tiền mặt" (type INTERNAL), tạo sẵn bằng migration.
- Nạp 1 triệu = DEBIT quỹ tiền mặt 1 triệu, CREDIT tài khoản khách 1 triệu.
- Rút thì ngược lại. Rút quá số dư → 422 "Số dư không đủ" (T01).
- Số tiền > 0, tối đa 2 chữ số thập phân, tối đa 1 tỷ một lần.

**Cách làm:**
1. Tạo module `ledger/` với `JournalEntry`, `Posting` và `LedgerService.post(type, List<PostingLine>)`. Hàm này từ chối nếu tổng Nợ khác tổng Có.
2. `account` không tự sửa số dư nữa. `LedgerService` cập nhật `balance` và ghi `balance_after` trong cùng một transaction.
3. Đặt `@Transactional` ở service gọi sổ cái. Viết test: ném lỗi sau khi ghi posting đầu tiên → không còn dòng nào trong DB (T02 thu nhỏ).
4. Đây là chỗ học interface (Bài 6): `LedgerService` là cửa duy nhất để động vào tiền.

**Kiểm trên Postman:** nạp 5 triệu (số dư 5.000.000,00); rút 7 triệu (422); xem bút toán (2 posting, tổng bằng nhau); `GET /ledger/check` (`balanced: true`).

**Hỏi phỏng vấn:** vì sao ngân hàng không chỉ lưu một cột `balance`? `BigDecimal` so sánh bằng `equals` hay `compareTo`?

### F4. Chuyển tiền nội bộ

**Mục tiêu:** chuyển giữa 2 tài khoản MiniBank, đúng tiền dù gọi song song hay gọi lại.

**API:** `POST /api/v1/transfers`, header `Idempotency-Key: <uuid>` (bắt buộc), body `{fromAccount, toAccount, amount, description}`. `GET /api/v1/transfers/{id}`.

**Luật:**
- Trừ tài khoản gửi `amount + fee`, cộng tài khoản nhận `amount`, phí vào tài khoản nội bộ "Thu phí".
- Không chuyển cho chính mình, không chuyển từ/đến tài khoản FROZEN.
- Tổng đã chuyển trong ngày cộng lệnh này không vượt `daily_limit`.
- Cùng `Idempotency-Key` gửi lại thì trả đúng kết quả lần đầu, không trừ lần 2 (T05). Cùng key mà body khác → 422.

**Cách làm:**
1. Khóa 2 tài khoản bằng `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)` trên repository), **luôn khóa id nhỏ trước** để không deadlock (T04).
2. Toàn bộ trong một `@Transactional`: khóa, kiểm luật, gọi `LedgerService`, lưu `Transfer`.
3. Idempotency 2 lớp:
   - Redis `SET idem:... NX EX 86400` để chặn nhanh request trùng đang chạy.
   - Unique index `(maker_id, idempotency_key)` ở MySQL làm chốt chặn cuối, vì Redis có thể mất dữ liệu.
4. Test đồng thời: 100 luồng cùng rút từ một tài khoản 1 triệu, mỗi lệnh 20 nghìn → đúng 50 lệnh thành công, số dư 0, không âm (T03). Test 2 tài khoản chuyển chéo 200 lần → không deadlock, tổng tiền không đổi.

**Kiểm trên Postman:** chuyển 1 triệu (201); gửi lại cùng key (trả cùng `id`, số dư không đổi); chuyển quá số dư (422); dùng Collection Runner chạy 20 vòng song song và xem số dư cuối.

**Hỏi phỏng vấn:** khóa lạc quan và bi quan, khi nào chọn cái nào? MySQL mặc định REPEATABLE READ, khác Postgres ở đâu, gap lock là gì? Vì sao không dùng `synchronized` trong service?

### F5. Sao kê

**Mục tiêu:** sao kê nhanh với 10.000 giao dịch và có số liệu trước/sau tối ưu.

**API:** `GET /api/v1/accounts/{number}/statement?from=2026-01-01&to=2026-12-31&size=50&cursor=...`

**Luật:** mỗi dòng có thời gian, loại, số tiền ±, số dư sau giao dịch, nội dung. Tối đa 1 năm mỗi lần gọi.

**Cách làm:**
1. Viết bản đơn giản trước: phân trang `OFFSET`, lấy cả entity. Bật log SQL, đếm số câu truy vấn mỗi request.
2. Viết script seed 10.000 giao dịch cho một tài khoản, đo thời gian phản hồi bằng Postman Runner hoặc `curl -w`.
3. Tối ưu theo thứ tự: index `(account_id, created_at_epoch_us, id)` → projection chỉ lấy cột cần → phân trang theo con trỏ thay `OFFSET`. Đo lại sau mỗi bước.
4. Ghi bảng số liệu trước/sau vào `docs/bao-cao/hieu-nang-sao-ke.md` (đầu vào cho báo cáo hiệu năng số 1).

**Kiểm trên Postman:** trang đầu 50 dòng, có `nextCursor`; đi tiếp bằng `cursor`; khoảng ngày quá 1 năm (400).

**Hỏi phỏng vấn:** N+1 là gì, sửa bằng mấy cách? Vì sao `OFFSET 9000` chậm? `EXPLAIN` đọc thế nào?

### F6. Đăng nhập và phân quyền

**Mục tiêu:** mọi API đều cần đăng nhập; khách chỉ thấy tài khoản của mình.

**API:** `POST /api/v1/auth/login` → `{accessToken, refreshToken}`; `POST /api/v1/auth/refresh`; `POST /api/v1/auth/logout`.

**Luật:**
- Access token 15 phút, refresh token 7 ngày.
- Mật khẩu băm bằng BCrypt.
- Sai mật khẩu 5 lần trong 15 phút thì khóa đăng nhập 15 phút (đếm bằng Redis).
- Khách gọi tài khoản không phải của mình → **404**, không phải 403, để không lộ là tài khoản đó có tồn tại (T08).

**Cách làm:**
1. Thêm `spring-boot-starter-security` và tự ký JWT bằng `oauth2-resource-server` (khóa HMAC đọc từ biến môi trường, không commit).
2. Module `iam/`: `User`, `AuthController`, `JwtService`. User mẫu tạo bằng migration với mật khẩu đã băm, mật khẩu gốc ghi trong `.env.example` là giá trị thử.
3. Phân quyền theo vai trò bằng `@PreAuthorize`. Kiểm quyền sở hữu tài khoản trong service, không chỉ ở controller.
4. Đăng xuất: ghi `jti` vào Redis đến hết hạn token, filter kiểm danh sách này.
5. Filter rate limit đổi key từ IP sang `userId` khi đã đăng nhập.

**Kiểm trên Postman:**
- Script ở request login lưu token vào biến `accessToken`; collection dùng `Bearer {{accessToken}}`.
- Khách A xem tài khoản của B (404).
- Gọi không có token (401).
- TELLER gọi API của CHECKER (403).
- Đăng xuất rồi dùng lại token (401).

**Hỏi phỏng vấn:** IDOR là gì, sửa ở tầng nào? JWT không thu hồi được thì đăng xuất làm sao? Vì sao không lưu JWT trong localStorage (cho phía client)?

### F7. OTP và duyệt giao dịch lớn

**Mục tiêu:** lệnh chuyển từ 10 triệu cần OTP; từ 500 triệu cần kiểm soát viên duyệt (T09).

**API:** `POST /api/v1/transfers/{id}/otp` body `{code}`; `GET /api/v1/approvals?status=PENDING`; `POST /api/v1/approvals/{id}/approve` và `/reject`.

**Luật:**
- Lệnh ≥ 10 triệu: tạo ở trạng thái PENDING_OTP, chưa trừ tiền.
- OTP 6 số lưu Redis 5 phút. Sai 5 lần thì hủy lệnh. OTP chỉ ghi ra log (giả lập SMS) và bị che.
- Lệnh ≥ 500 triệu: sau OTP chuyển sang PENDING_APPROVAL. Người duyệt phải là CHECKER và khác người lập lệnh.
- Trạng thái chỉ đi một chiều. Duyệt một lệnh đã duyệt → 409.

**Cách làm:**
1. Viết bảng chuyển trạng thái trong entity `Transfer` (`confirmOtp()`, `approve(checker)`, `reject(...)`), mỗi hàm tự kiểm trạng thái hiện tại.
2. Tiền chỉ bị trừ ở bước cuối cùng, lúc trạng thái thành COMPLETED. Tái sử dụng logic khóa và sổ cái của F4.
3. Kiểm lại số dư và hạn mức lúc duyệt, vì có thể đã thay đổi từ lúc lập lệnh.

**Kiểm trên Postman:** lệnh 20 triệu (202, PENDING_OTP); nhập OTP sai 5 lần (lệnh bị hủy); lệnh 600 triệu qua OTP rồi CHECKER duyệt (COMPLETED); người lập tự duyệt (403).

**Hỏi phỏng vấn:** vì sao không trừ tiền ngay lúc lập lệnh rồi hoàn lại khi bị từ chối? Hai kiểm soát viên bấm duyệt cùng lúc thì sao?

### F8. Biểu phí có cache, rate limit theo user

**Mục tiêu:** phí chuyển tiền đọc từ bảng cấu hình, có cache Redis, sửa phí thì cache tự xóa.

**API:** `GET /api/v1/fees`; `PUT /api/v1/fees/{id}` (CHECKER).

**Luật:**
- Dưới 500 nghìn: miễn phí.
- Từ 500 nghìn đến dưới 10 triệu: 2.200đ.
- Từ 10 triệu trở lên: 0,02%, tối thiểu 5.500đ.
- Các con số nằm trong `fee_rules`, sửa không cần deploy lại.

**Cách làm:**
1. `@EnableCaching` với Redis làm cache, TTL 10 phút; `@Cacheable("fees")` khi đọc, `@CacheEvict` khi sửa.
2. Đổi F4 sang tính phí qua `FeeService`.
3. Đo: bật log SQL, gọi 100 lệnh chuyển, đếm số lần đọc bảng `fee_rules` trước và sau khi có cache.

**Kiểm trên Postman:** đọc biểu phí; sửa phí; chuyển tiền và thấy phí mới được áp dụng ngay.

**Hỏi phỏng vấn:** cache-aside là gì? Cache sai dữ liệu thì sao (cache invalidation)? Vì sao không cache số dư?

## 5. Quy ước chung cho mọi API

- Đường dẫn có `/api/v1/`, danh từ số nhiều, hành động đặc biệt là danh từ con (`/freeze`, `/approve`).
- Tiền gửi và trả dạng số có 2 chữ số thập phân (`"amount": 1000000.00`), đơn vị VND.
- API tài khoản và khách hàng trả `time_created` theo giờ Việt Nam với định dạng `dd/MM/yyyy HH:mm:ss`. Hồ sơ khách hàng còn có `time_updated` cùng định dạng. Mọi thời điểm khác trả cùng định dạng, tên `time_<...>`; ngày nghiệp vụ dạng `dd/MM/yyyy`. DB lưu micro giây epoch kiểu `BIGINT` ([ADR-0007](adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md)).
- Lỗi luôn trả dạng ProblemDetail như hiện có:

  | Mã | Khi nào |
  |---|---|
  | 400 | Dữ liệu sai định dạng |
  | 401 | Chưa đăng nhập |
  | 403 | Không đủ vai trò |
  | 404 | Không tìm thấy, hoặc không phải của mình |
  | 409 | Trùng, hoặc sai trạng thái |
  | 422 | Sai luật nghiệp vụ |
  | 429 | Gọi quá nhiều |
- Mọi request có `X-Request-Id`, mọi lệnh làm thay đổi tiền có `Idempotency-Key`.

## 6. Postman

- Collection chia thư mục theo chức năng: `F1 Customers`, `F2 Accounts`, ...
- Mỗi request có tab **Tests** kiểm mã trạng thái và lưu id vào biến cho request sau, ví dụ:

  ```js
  pm.test("201 Created", () => pm.response.to.have.status(201));
  pm.collectionVariables.set("accountNumber", pm.response.json().number);
  ```
- Chạy cả collection bằng Collection Runner, hoặc bằng dòng lệnh `postman collection run` (Postman CLI), để chứng minh luồng từ đầu đến cuối chạy được.
- Token, mật khẩu thử để trong environment cục bộ, **không** export environment có giá trị thật lên repo.
