# MiniBank: Mô tả bài toán

Trạng thái: đã chốt hướng đi (02/12/2026). Đây là tài liệu sống, cập nhật khi có thay đổi.

## 1. Bối cảnh

MiniBank là một ngân hàng thương mại cổ phần tư nhân **giả lập**, quy mô nhỏ: khoảng 50.000 khách hàng, 10 chi nhánh ở Đồng bằng sông Cửu Long. Ngân hàng cần một hệ thống lõi (core banking) gọn, phục vụ 3 nhóm người dùng:

| Người dùng | Làm gì | Qua kênh nào |
|---|---|---|
| Khách hàng cá nhân | Xem số dư, chuyển tiền, gửi tiết kiệm, xem sao kê | Mobile/Internet Banking (chỉ API, không làm giao diện) |
| Giao dịch viên (maker) | Mở tài khoản cho khách, nạp/rút tại quầy, lập lệnh | Hệ thống quầy (chỉ API) |
| Kiểm soát viên (checker) | Duyệt giao dịch lớn, phong tỏa tài khoản | Hệ thống quầy (chỉ API) |
| Đối tác bên ngoài | Napas (chuyển liên ngân hàng), cổng SMS/email | API, có ký số |

## 2. Một ngân hàng nhỏ gồm những gì

### Nghiệp vụ lõi (bắt buộc làm)
1. **Khách hàng (CIF):** hồ sơ khách hàng, ảnh CCCD (eKYC), trạng thái (hoạt động, bị khóa).
2. **Tài khoản thanh toán:** mở, đóng, phong tỏa, số dư, hạn mức giao dịch mỗi ngày.
3. **Sổ cái (bút toán kép):** mọi biến động tiền đều ghi Nợ một bên, Có một bên, và tổng hai bên luôn bằng nhau. Đây là "sự thật" về tiền của ngân hàng.
4. **Chuyển tiền:** nội bộ MiniBank và liên ngân hàng qua Napas giả lập. Có tính phí, chống trừ tiền 2 lần (idempotency), giao dịch lớn phải chờ duyệt.
5. **Tiết kiệm có kỳ hạn:** mở sổ, tính lãi mỗi đêm, tất toán đúng hạn hoặc trước hạn.

### Nghiệp vụ hỗ trợ
6. **Xác thực và phân quyền:** đăng nhập, vai trò (khách / giao dịch viên / kiểm soát viên), OTP khi chuyển tiền, maker-checker.
7. **Thông báo:** báo biến động số dư qua SMS/email/push (giả lập, chỉ ghi log).
8. **Đối soát cuối ngày (EOD):** so khớp sổ cái với số dư tài khoản và với file Napas trả về, báo chênh lệch.
9. **Nhật ký kiểm toán (audit):** ai làm gì, lúc nào, không ai sửa được.
10. **Biểu phí và tỷ giá:** cấu hình phí chuyển tiền, có cache.

### Ngoài phạm vi (không làm)
Thẻ, cho vay, ngoại hối, báo cáo cho NHNN, giao diện người dùng.

## 3. Bản đồ module

| Module | Trách nhiệm | Phụ thuộc | Giai đoạn |
|---|---|---|---|
| `customer` | Hồ sơ khách hàng, eKYC | (không có) | GĐ1, GĐ2 |
| `account` | Tài khoản, số dư, phong tỏa, hạn mức | customer | GĐ1, GĐ2 |
| `ledger` | Bút toán kép, sổ cái | account | GĐ1, GĐ2 |
| `transfer` | Chuyển nội bộ, phí, idempotency, chờ duyệt | account, ledger | GĐ1, GĐ2, GĐ3 |
| `iam` | Đăng nhập, vai trò, OTP, maker-checker | customer | GĐ2 (cơ bản), GĐ5 |
| `notification` | Báo biến động số dư theo sự kiện Kafka | transfer (qua sự kiện) | GĐ4 |
| `interbank` | Chuyển liên ngân hàng, Saga, Napas giả lập | transfer, ledger | GĐ4 |
| `saving` | Tiết kiệm, batch tính lãi | account, ledger | GĐ4 |
| `reconciliation` | Đối soát cuối ngày, sao kê | ledger, transfer, interbank | GĐ4 |
| `audit` | Nhật ký kiểm toán | mọi module (qua sự kiện) | GĐ5 |

**Thứ tự làm:** customer, account, ledger, transfer, iam, rồi đến notification, interbank, saving, cuối cùng là reconciliation và audit.

Quy tắc: phụ thuộc chỉ đi một chiều. Nếu 2 module phải gọi lẫn nhau thì gộp lại làm 1.

## 4. Kiến trúc thay đổi qua từng giai đoạn

**GĐ1, Java thuần:** một chương trình dòng lệnh, dữ liệu nằm trong bộ nhớ.

```
[Console] -> [Service: Account, Transfer] -> [Repository (interface)] -> [In-memory Map]
```

**GĐ2-GĐ3, modular monolith:** một ứng dụng Spring Boot, chia package theo module.

```
[Client/Swagger] -> [Spring Boot app: customer | account | ledger | transfer | iam]
                          |                 |
                      [MySQL]            [Redis]
```

**GĐ4-GĐ5, tách service:** chỉ tách những gì có lý do để tách. Lý do được ghi trong ADR.

```
                   [API Gateway] -- [Keycloak]
                   /      |      \
        [core-service]  [interbank-service] -- [napas-simulator]
   (customer, account,         |
   ledger, transfer)           |
              \                |
               [ Kafka ] ------+------> [notification-service]
                   |
         [batch-service: saving, reconciliation]
```

## 5. Tình huống nghiệp vụ dùng làm bài tập

Đây là các tình huống mẫu. Mỗi tình huống sẽ thành một bài tập có test đỏ viết sẵn.

| Mã | Tình huống | Kiến thức |
|---|---|---|
| T01 | Chuyển 1 triệu, nhưng số dư chỉ có 500 nghìn | Exception, validate |
| T02 | Chuyển tiền bị lỗi sau khi đã trừ tiền bên gửi | Transaction, rollback |
| T03 | 100 lệnh rút tiền cùng lúc từ một tài khoản | Race condition, lock |
| T04 | Hai người chuyển chéo cho nhau cùng lúc | Deadlock, thứ tự khóa |
| T05 | App bị timeout nên gửi lại lệnh chuyển | Idempotency |
| T06 | Tổng Nợ khác tổng Có sau một ngày | Bút toán kép, đối soát |
| T07 | Sao kê 1 năm bị chậm | N+1, index, partition |
| T08 | Khách đổi `accountId` trên URL để xem tài khoản người khác | IDOR, phân quyền |
| T09 | Lệnh chuyển 500 triệu | Maker-checker, OTP |
| T10 | Napas không phản hồi sau khi đã trừ tiền | Saga, Outbox, hoàn tiền |
| T11 | Kafka gửi trùng một sự kiện | Consumer idempotent, DLQ |
| T12 | Tính lãi tiết kiệm cho 50.000 sổ mỗi đêm | Spring Batch, BigDecimal |
| T13 | Số CCCD lộ ra trong log | Che dữ liệu nhạy cảm, mã hóa |
| T14 | Đối tác gửi lại một request cũ | Ký HMAC, timestamp + nonce |

## 6. Công nghệ dự kiến

Java 21, Maven wrapper, JUnit 5. Từ GĐ2: Spring Boot 4.2, Spring Data JPA, Flyway, MySQL 8.4 (thêm Oracle ở một bài), Redis 7, Testcontainers ([ADR-0005](adr/0005-mysql-thay-postgres.md)). Các phần sau: Kafka, Keycloak, ELK, k6, Docker Compose, K8s (minikube).

## 7. Giả định đã chốt

1. Tên dự án `minibank`, repo công khai tại https://github.com/giabaohb99/minibank. Không bao giờ commit khóa hay mật khẩu.
2. Không làm giao diện. Gọi API bằng Swagger và Postman/Bruno.
3. Database chính là MySQL ([ADR-0005](adr/0005-mysql-thay-postgres.md), trước đây là Postgres). Oracle chỉ làm thêm một bài để biết, vì ngân hàng ở VN dùng Oracle nhiều.
4. Dùng Java 21 và Maven, IDE là IntelliJ IDEA Community.
5. Tiền chỉ có VND. Ngoại tệ nằm ngoài phạm vi.
