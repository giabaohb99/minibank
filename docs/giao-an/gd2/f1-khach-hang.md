# F1. Hồ sơ khách hàng (CIF), kèm Bài 4 Exception

Chức năng đầu tiên trên MySQL thật. Phần mẫu (tạo, xem, tìm, tra theo CCCD) đã được làm sẵn và có test. Anh đọc hiểu phần mẫu, rồi tự làm 2 bài tập: **khóa/mở khóa hồ sơ** và **đổi số điện thoại**.

Đặc tả: [02, mục F1](../../02-dac-ta-api-spring.md#f1-khách-hàng-cif). Quy ước: [đặt tên](../../quy-uoc/01-dat-ten-trong-code.md), [cơ sở dữ liệu](../../quy-uoc/02-co-so-du-lieu.md).

---

## A. Trước khi học

**Đầu vào:**
- F0 chạy được: `docker compose up -d --build --wait` và `.\mvnw.cmd test` xanh.
- Đã đọc [thiết kế 01-03](../../thiet-ke/README.md) ở mức lướt.

**Kiến thức nền cần có:** class và object (Bài 2), `equals`/`hashCode` (Bài 3, chưa xong cũng được).

**Output khi xong bài:**
1. 6 test bài tập trong `CustomerExerciseTest` xanh, không còn `@Disabled`.
2. Thêm 3 request vào thư mục "F1 Khách hàng" trong Postman: khóa, mở khóa, đổi SĐT.
3. Trả lời được các câu ở mục D.
4. Một commit theo [quy ước 04](../../quy-uoc/04-git-va-commit.md).

---

## B. Lý thuyết

### B1. Exception trong Java (Bài 4)

```
Throwable
├── Error                     lỗi của JVM (hết bộ nhớ): không bắt
└── Exception                 checked: trình biên dịch bắt phải try/catch hoặc khai báo throws
    └── RuntimeException      unchecked: không bắt buộc khai báo
        ├── IllegalArgumentException     tham số sai
        ├── IllegalStateException        gọi sai lúc (gán CIF 2 lần)
        └── (của MiniBank) NotFoundException, ConflictException, BusinessRuleException
```

**Vì sao exception nghiệp vụ của MiniBank đều là `RuntimeException`?**
1. Spring `@Transactional` mặc định chỉ rollback khi gặp `RuntimeException`. Ném checked exception thì Spring vẫn **commit**, tức dữ liệu dở dang vẫn được lưu ([thiết kế 03, mục 3.2](../../thiet-ke/03-co-so-du-lieu.md#32-commit-và-rollback)).
2. Lỗi nghiệp vụ được xử lý ở **một chỗ** (`GlobalExceptionHandler`). Các tầng ở giữa không cần khai báo `throws` dài dòng.

**Phân cấp exception theo mã HTTP.** Mỗi lớp gốc ứng với một mã, map một lần trong `GlobalExceptionHandler`:

| Lớp gốc (shared/error) | HTTP | Lớp con trong F1 |
|---|---|---|
| `NotFoundException` | 404 | `CustomerNotFoundException` |
| `ConflictException` | 409 | `DuplicateNationalIdException` |
| `BusinessRuleException` | 422 | (chưa có ở F1) |

Thêm lỗi mới chỉ cần kế thừa đúng lớp gốc, không phải sửa `GlobalExceptionHandler`. Đây là đa hình trong thực tế.

**Dịch exception (exception translation).** Tầng dưới ném lỗi kỹ thuật (`DataIntegrityViolationException`: vi phạm ràng buộc). Tầng service bắt đúng lỗi đó và ném lỗi nghiệp vụ (`DuplicateNationalIdException`). Người gọi API không cần biết MySQL là gì.

**Giữ hay bỏ nguyên nhân (cause)?** Bình thường nên giữ: `new XxxException(message, e)`, để khi debug thấy cả chuỗi lỗi. F1 **cố ý bỏ**, vì message của lỗi gốc chứa CCCD đầy đủ. Đọc chú thích trong `DuplicateNationalIdException`.

### B2. Chống trùng: vì sao không dùng `existsBy...`

Cách hay viết:

```java
if (customers.existsByNationalId(nid)) throw new DuplicateNationalIdException(nid);
customers.save(new Customer(...));
```

Sai khi có 2 request cùng lúc:

```
Request A: exists? -> chưa có ......................... INSERT  -> thành công
Request B:      exists? -> chưa có ......................... INSERT  -> cũng thành công  => 2 hồ sơ cùng CCCD
```

Người chặn đúng duy nhất là **unique index** `uk_customers_national_id` trong MySQL. Code chỉ việc bắt lỗi vi phạm ràng buộc đó, dựa vào **tên** ràng buộc. Đây là lý do quy ước bắt đặt tên ràng buộc tường minh. Test `concurrentRegistrationsWithSameNationalIdCreateOnlyOne` bắn 10 request cùng lúc và chứng minh chỉ đúng 1 request thành công.

### B3. Che dữ liệu nhạy cảm (T13)

- Response trả CCCD dạng `0791******34`, kể cả khi giao dịch viên vừa gõ đúng số đó.
- Tra theo CCCD dùng `POST /lookup` có body, **không** đặt trên URL. URL thường bị ghi log ở proxy và lưu trong lịch sử trình duyệt.
- **Bài học thật khi làm F1:** test `duplicateNationalIdIs409AndNeverLogsTheFullNumber` lúc đầu **đỏ**. Hibernate tự ghi WARN nguyên văn lỗi MySQL `Duplicate entry '079...'`, kèm CCCD đầy đủ. Đã sửa bằng cách tắt logger `org.hibernate.orm.jdbc.error` trong `application.yml`, có ghi rõ cái giá phải trả. Không có test này thì sẽ không ai biết log đang làm lộ CCCD.

### B4. Tìm kiếm và index

| Gõ vào `q` | Tìm theo | Index dùng |
|---|---|---|
| `0901234567` (10 số, đầu 0) | Số điện thoại | `ix_customers_phone` |
| `10000001` (8 số) | Mã CIF | `uk_customers_cif_no` |
| `tran thi` | Phần **đầu** họ tên, `LIKE 'tran thi%'` | `ix_customers_full_name` |

- Collation `utf8mb4_0900_ai_ci` (ai = không phân biệt dấu, ci = không phân biệt hoa thường) nên "tran thi" khớp "Trần Thị". Không cần cột "tên không dấu" riêng.
- `findByFullNameStartingWith` tự thoát ký tự `%` và `_`. Khách gõ `%` không biến thành "lấy tất cả". Có test `percentSignIsSearchedLiterallyNotAsWildcard`.
- Tìm ở giữa tên (`'%bich%'`) thì không dùng được index. Khi cần kiểu tìm này thì dùng Elasticsearch ([thiết kế 06](../../thiet-ke/06-elasticsearch-va-tim-kiem.md)).
- Phân trang trả về `PageResponse` dùng chung. `size` tối đa 100, gửi 5000 thì tự hạ về 100.

---

## C. Thực hành

### C1. Phần mẫu đã làm sẵn: cách làm từng bước

Đọc theo đúng thứ tự dưới đây. Mỗi bước ghi rõ file nào và vì sao, để anh tự làm lại được cho module khác.

1. **Phần dùng chung trong `shared/`:**
   - `error/ConflictException`, `error/BusinessRuleException`: 2 lớp gốc mới, map 409 và 422 trong `web/GlobalExceptionHandler`.
   - `error/ConstraintViolations.violates(e, "uk_...")`: đọc tên ràng buộc trong chuỗi lỗi.
   - `privacy/Masking`: che CCCD, số điện thoại.
   - `web/PageResponse`: dạng JSON chung cho danh sách có phân trang.
   - `time/ClockConfig`: bean `Clock` giờ UTC.
2. **Migration** `db/migration/V2__create_customers.sql`: đặt tên và kiểu theo quy ước 02 (`CHAR(12)` cho CCCD, `CHECK` cho trạng thái, 2 index thường). Không sửa V1.
3. **Domain** `customer/domain/`:
   - `CustomerStatus`: enum.
   - `Customer`: entity. Không có setter. Constructor nhận `Instant now`. `assignCifNo()` gán mã CIF từ id.
   - `CustomerRepository`: 4 hàm tìm, mỗi hàm đi qua một index.
   - 2 exception: `CustomerNotFoundException`, `DuplicateNationalIdException`.
4. **Application** `customer/application/CustomerService`:
   - `register`: `saveAndFlush` để lỗi trùng nổ ra ngay tại đó; bắt `DataIntegrityViolationException` rồi dịch sang lỗi nghiệp vụ; ghi log với CCCD đã che.
   - `get`, `getByNationalId`, `search`: đều `readOnly = true`.
5. **API** `customer/api/`:
   - `CustomerController` có 4 endpoint.
   - DTO vào dùng `@NationalId` và `@PhoneNumber`. DTO ra che CCCD và dùng `ApiTime` cho `time_created`, `time_updated`.
6. **Test:**
   - `CustomerTest`: Java thuần, mili giây.
   - `MaskingTest`.
   - `CustomerApiTest`: 10 test trên MySQL thật, gồm test đồng thời và test log.
7. **Postman:** thư mục "F1 Khách hàng" gồm 8 request. Request đầu tự sinh CCCD ngẫu nhiên trong tab Pre-request.
8. **Chạy kiểm:** `.\mvnw.cmd test` cho kết quả 43 xanh và 6 bỏ qua (6 bài tập). Chạy app rồi chạy thư mục F1 trong Postman: 8/8 đúng.

### C2. Bài tập anh tự làm

Test đã viết sẵn trong `src/test/java/.../customer/CustomerExerciseTest.java`. Làm từng bài một:
1. Xóa dòng `@Disabled` của bài đó.
2. Chạy test, thấy đỏ.
3. Viết code cho tới khi xanh.

Chạy riêng các test bài tập:

```powershell
cd D:\giabao\minibank\spring-api; .\mvnw.cmd test "-Dtest=CustomerExerciseTest"
```

#### Bài F1.1: Khóa và mở khóa hồ sơ (3 test)

Mở `CustomerExerciseTest` và bật từng test theo thứ tự dưới đây. Sau mỗi lần bật, chạy lệnh ở mục C2.

1. `lockThenUnlockCustomer` kiểm chuyển trạng thái và gọi GET để đọc lại dữ liệu từ MySQL.
2. `lockingTwiceIs409AndUnlockingActiveIs409` kiểm mã HTTP và nội dung `detail` khi thao tác lặp.
3. `lockingUnknownCustomerIs404` kiểm xử lý mã CIF chưa tồn tại.

Khi thử trên Postman, gửi POST khóa, GET xem lại, POST khóa lần nữa, rồi POST mở khóa. Kiểm tra `time_created` giữ nguyên. Đợi qua một giây giữa hai lần đổi trạng thái để thấy `time_updated` thay đổi vì JSON chỉ hiển thị đến giây. Xem thêm [ghi chú SQL và HTML ở mục 4.12](../../thiet-ke/07-bao-mat.md).

**Đề:**
- `POST /api/v1/customers/{cifNo}/lock`: hồ sơ ACTIVE thì chuyển sang LOCKED, trả 200 kèm hồ sơ.
- `POST /api/v1/customers/{cifNo}/unlock`: hồ sơ LOCKED thì chuyển về ACTIVE.
- Khóa hồ sơ đang khóa, hoặc mở khóa hồ sơ đang mở, thì trả **409**, `detail` đúng nguyên văn:
  - `Khách hàng 10000001 đang ở trạng thái LOCKED, không thể khóa`
  - `Khách hàng 10000001 đang ở trạng thái ACTIVE, không thể mở khóa`
- Mã CIF không tồn tại thì trả 404.

**Gợi ý từng bước:**
1. Tạo `customer/domain/InvalidCustomerStateException` kế thừa lớp gốc nào để ra 409? Constructor nhận `(cifNo, status, action)` và tự ghép câu thông báo.
2. Trong `Customer`, thêm `lock(Instant now)` và `unlock(Instant now)`. Mỗi hàm **kiểm trạng thái hiện tại trước**, sai thì ném exception ở bước 1, đúng thì đổi `status` và `updatedAt`. Xem ví dụ `approve` ở [quy ước 01, mục 6](../../quy-uoc/01-dat-ten-trong-code.md#6-enum-và-trạng-thái).
3. Trong `CustomerService`, thêm `lock(cifNo)` và `unlock(cifNo)` có `@Transactional` (không `readOnly`). Tìm khách bằng `get(cifNo)`, gọi hàm của entity, trả về entity. **Không cần gọi `save`**. Vì sao? (câu D3)
4. Trong `CustomerController`, thêm 2 `@PostMapping`.
5. Viết thêm test Java thuần trong `CustomerTest`: khóa 2 lần thì ném lỗi, `updatedAt` đổi sau khi khóa.

#### Bài F1.2: Đổi số điện thoại (3 test, làm sau F1.1)

**Đề:**
- `PATCH /api/v1/customers/{cifNo}`, body `{"phone": "0987654321"}`: trả 200, hồ sơ có số mới.
- Số sai định dạng thì trả 400, `errors.phone` có thông báo.
- Mã CIF không tồn tại thì trả 404.
- Hồ sơ đang LOCKED thì trả 409.

**Gợi ý từng bước:**
1. Tạo DTO `customer/api/dto/ChangePhoneRequest` (record) với trường `@PhoneNumber String phone` như trong `RegisterCustomerRequest`.
2. `Customer.changePhone(String phone, Instant now)`: hồ sơ không ACTIVE thì ném `InvalidCustomerStateException` (tái sử dụng bài F1.1).
3. Service `changePhone(cifNo, phone)` có `@Transactional`.
4. Controller dùng `@PatchMapping("/{cifNo}")` cùng `@Valid @RequestBody`.
5. Thêm log `Đổi SĐT khách {cif}: {số cũ đã che} -> {số mới đã che}`, dùng `Masking.phone`.

#### Bài F1.3 (tùy chọn, không có test sẵn, tự viết test)

Mở rộng `@NationalId` hiện có để kiểm tra thêm ba số đầu theo quy ước bài tập từ `001` đến `096`. Gắn `@Constraint(validatedBy = NationalIdValidator.class)` và viết class `implements ConstraintValidator<NationalId, String>`. Tự viết test để `000...` và `097...` trả 400.

---

## D. Tự kiểm tra

1. Đổi `DuplicateNationalIdException` thành `extends Exception` (checked) thì code còn biên dịch không? Nếu sửa cho biên dịch được, chuyện gì xảy ra với transaction khi trùng CCCD?
2. Vì sao `register` dùng `saveAndFlush` chứ không dùng `save`? (Gợi ý: khóa chính là IDENTITY nên `save` đã chạy INSERT ngay rồi. Vậy `flush` thêm vào để chắc chắn điều gì, nếu sau này đổi cách sinh khóa chính?)
3. Bài F1.1 không gọi `save` mà trạng thái vẫn được lưu. Cơ chế gì làm việc đó? Nếu bỏ `@Transactional` ở service thì sao?
4. Vì sao tra theo CCCD dùng `POST` có body chứ không dùng `GET /customers?nationalId=...`?
5. Hai giao dịch viên cùng mở hồ sơ, người A đổi số điện thoại, người B khóa hồ sơ, cả hai bấm lưu cùng lúc. Cột `version` làm gì trong tình huống này? Người lưu sau nhận được lỗi gì?
6. Vì sao `CustomerResponse` không trả `id`? Lộ `id` tự tăng thì người ngoài suy ra được gì?
7. Test log lúc đầu đỏ vì Hibernate ghi lỗi SQL. Ngoài cách tắt logger, còn cách nào khác? So sánh cái giá của từng cách.

---

## E. Nộp bài

- [ ] `CustomerExerciseTest` không còn `@Disabled`, toàn bộ `.\mvnw.cmd test` xanh.
- [ ] Postman có thêm 3 request (khóa, mở khóa, đổi SĐT), có tab Tests kiểm mã trả về.
- [ ] Trả lời mục D, ghi vào cuối file này hoặc nhắn em.
- [ ] Commit, ví dụ: `feat(customer): lock, unlock and change phone (F1.1, F1.2)`.
- [ ] Đánh dấu F1 xong trong [tiến độ](../../tien-do.md).

---

## Phụ lục

### Lệnh hay dùng

| Việc | Lệnh (PowerShell, trong `spring-api`) |
|---|---|
| Chạy API, MySQL và Redis | `docker compose up -d --build --wait` |
| Xem log API | `docker compose logs -f api` |
| Chạy mọi test | `.\mvnw.cmd test` |
| Chạy một lớp test | `.\mvnw.cmd test "-Dtest=CustomerApiTest"` |
| Xem bảng khách | `docker compose exec mysql mysql -uminibank -p minibank -e "SELECT cif_no, full_name, status FROM customers"` |
| Xem index | `docker compose exec mysql mysql -uminibank -p minibank -e "SHOW INDEX FROM customers"` |

### Thuật ngữ

| Từ | Nghĩa |
|---|---|
| CIF | Customer Information File: hồ sơ khách hàng, mỗi khách một mã |
| Unique index | Index cấm hai dòng có cùng giá trị |
| Collation | Luật so sánh và sắp xếp chuỗi; `ai_ci` = không phân biệt dấu và hoa thường |
| Exception translation | Bắt lỗi kỹ thuật ở tầng dưới, ném lỗi nghiệp vụ lên tầng trên |
| Dirty checking | Hibernate tự phát hiện entity bị đổi và sinh `UPDATE` lúc commit |
| Race condition | Kết quả sai do hai luồng xen kẽ nhau đúng thời điểm xấu |
