# Quy ước 05: Viết test

Test là bằng chứng. Mỗi tình huống T01-T14 trong [mô tả bài toán](../01-mo-ta-bai-toan.md#5-tình-huống-nghiệp-vụ-dùng-làm-bài-tập) phải có ít nhất một test chứng minh hệ thống xử lý đúng.

## 1. Ba tầng test

| Tầng | Kiểm cái gì | Công cụ | Tốc độ | Ví dụ có sẵn |
|---|---|---|---|---|
| Đơn vị | Luật trong entity, thuật toán | JUnit 5 + AssertJ, không Spring | mili giây | `AccountTest`, `TokenBucketTest` |
| Tích hợp | Đi qua cả app: HTTP → service → MySQL/Redis thật | `@SpringBootTest` + MockMvc + Testcontainers | giây | `AccountApiTest`, `RedisRateLimiterTest` |
| Đầu-cuối | Luồng nghiệp vụ trên app đang chạy | Postman collection | phút | `spring-api/postman/` |

Phần lớn test viết ở tầng đơn vị. Tầng tích hợp dùng cho những gì chỉ đúng khi có DB thật: transaction, khóa, ràng buộc unique, câu truy vấn.

## 2. Đặt tên

- Lớp test: `<Lớp được test>Test`. Test tích hợp qua API: `<Module>ApiTest`.
- Hàm test là một câu mô tả hành vi, tiếng Anh, `camelCase`:
  - `depositAddsToBalance`
  - `transferMoreThanBalanceIsRejected`
  - `hundredConcurrentWithdrawalsNeverMakeBalanceNegative`
- Không đặt `test1`, `testDeposit`.

## 3. Cấu trúc một test

Viết theo 3 đoạn **chuẩn bị, thực hiện, kiểm tra**, cách nhau một dòng trống:

```java
@Test
void withdrawMoreThanBalanceIsRejected() {
    Account account = accountWithBalance("500000.00");

    Throwable thrown = catchThrowable(() -> account.withdraw(new BigDecimal("1000000")));

    assertThat(thrown).isInstanceOf(InsufficientBalanceException.class);
    assertThat(account.balance()).isEqualByComparingTo("500000.00");   // số dư không đổi
}
```

- Mỗi test kiểm **một hành vi**. Có thể nhiều `assert`, miễn cùng một hành vi.
- So sánh tiền bằng `isEqualByComparingTo`, không bằng `isEqualTo`.
- Không phụ thuộc thứ tự chạy, không phụ thuộc giờ thật: tiêm `Clock` cố định hoặc đồng hồ giả như `TokenBucketTest`.

## 4. Test tích hợp

- Kế thừa `support.IntegrationTest`: có sẵn MySQL 8.4 và Redis 7.4 thật trong Docker, Redis được xóa trước mỗi test.
- Database dùng chung giữa các test. **Không** giả định bảng rỗng. Tự tạo dữ liệu, kiểm dữ liệu của mình (`hasItem`, tìm theo số tài khoản vừa tạo).
- Không dùng H2 thay MySQL: khác cú pháp, khác cách khóa, test xanh trên H2 vẫn có thể hỏng trên MySQL.
- Test đồng thời (T03, T04): dùng `ExecutorService` + nhiều luồng thật, kiểm **bất biến** sau cùng (tổng tiền không đổi, số dư không âm), không kiểm thứ tự.

## 5. Khi nào phải có test

- Luật nghiệp vụ mới: có test đúng và test sai.
- Sửa lỗi: viết test tái hiện lỗi trước (đỏ), sửa cho xanh. Test này ở lại mãi để lỗi không quay lại.
- Câu truy vấn tự viết (`@Query`): có test tích hợp.

## 6. Chạy test

```powershell
cd D:\giabao\minibank\spring-api; .\mvnw.cmd test
```

Cần Docker Desktop đang chạy. Lần đầu tải image MySQL, Redis nên chậm, các lần sau khoảng 30-40 giây.
