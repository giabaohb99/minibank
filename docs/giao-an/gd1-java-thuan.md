# GĐ1: Java thuần, giáo án từng bài

Trạng thái: đã chốt (02/12/2026)

Mục tiêu: hiểu Java ở mức đủ để Spring không còn là "phép màu", và trả lời được các câu hỏi Java core khi phỏng vấn. Không học dàn trải. Bài nào cũng gắn vào MiniBank.

Mỗi bài theo cùng một nhịp:
1. **Hiểu**: đọc phần lý thuyết ngắn. Em giảng, có so sánh với Python/PHP.
2. **Làm**: code đúng một tính năng nhỏ của MiniBank.
3. **Kiểm**: chạy test. Từ Bài 2 trở đi, test đỏ được viết sẵn, anh làm cho xanh.
4. **Hỏi**: tự trả lời 3-5 câu phỏng vấn, nói thành tiếng.

Mỗi bài giảng chi tiết viết theo khung giáo trình, mẫu là [Bài 0](gd1/bai-00-java-chay-nhu-the-nao.md):

| Phần | Nội dung |
|---|---|
| A. Trước khi học | Điều kiện đầu vào (kiến thức nền, công cụ), output sau bài học (kiến thức, kỹ năng, sản phẩm nộp), bản đồ bài học |
| B. Lý thuyết | Giải thích đầy đủ từng kiến thức trước khi thực hành, có so sánh với Python/PHP, mỗi mục kết thúc bằng **Tóm lại** |
| C. Thực hành | Các bước làm cụ thể, kết quả chạy thật, thí nghiệm cố tình làm sai |
| D. Tự kiểm tra | Checklist output, câu hỏi ôn tập có đáp án, bảng lỗi hay gặp |
| E. Nộp bài | Commit, cập nhật tiến độ, báo để kiểm tra |
| Phụ lục | Chuẩn bị môi trường, bảng lệnh tra nhanh, thuật ngữ |

## Tổng hợp nhanh cả giai đoạn

| Bài | Cốt lõi phải nắm | Output cần có |
|---|---|---|
| [0](gd1/bai-00-java-chay-nhu-the-nao.md) | `.java` → `javac` → bytecode → JVM. Hàm `main`, package, classpath, Maven | `Main.java` in đúng 2 dòng, đã lên GitHub |
| [1](gd1/bai-01-bien-kieu-du-lieu-va-tien.md) | Kiểu nguyên thủy và kiểu tham chiếu. **Tiền dùng `BigDecimal`, không dùng `double`**. Làm tròn, autoboxing | `InterestDemo`: lãi 5 sổ tính bằng `double` và `BigDecimal` (thấy lệch đồng), lãi nhập gốc 12 tháng bằng `BigDecimal` |
| 2 | Class, object, đóng gói, constructor. Test đầu tiên với JUnit 5 | `Customer`, `Account` có `deposit()`/`withdraw()`. `AccountTest` xanh |
| 3 | Heap/Stack, tham chiếu, String bất biến, `==` khác `equals`, `equals`/`hashCode` | `record AccountNumber`. Test 2 số tài khoản giống nhau thì `equals` nhau |
| 4 | Checked và unchecked exception, tự định nghĩa exception, không nuốt lỗi | `InsufficientBalanceException`, `AccountLockedException`. Test ném đúng exception |
| 5 | `List`/`Map`/`Set`, generics, lambda, Stream, `Optional` | Kho tài khoản bằng `Map`, sao kê bằng `List`. Test lọc theo tháng và tính tổng đúng |
| 6 | Interface, abstract class, kế thừa, đa hình. Đủ 4 tính chất OOP | `AccountRepository`, `TransferService` ghi bút toán kép. Test tổng Nợ = tổng Có |
| 7 | Thread, race condition, `synchronized`, deadlock, `volatile`, `Atomic*` | **Test checkpoint GĐ1:** 1.000 lệnh chuyển song song, tổng tiền không đổi, không deadlock |
| 8 | Stack, Queue, Linked list, so với lớp có sẵn của Java | Hàng đợi lệnh chuyển FIFO, test giữ đúng thứ tự. Ôn lại câu hỏi Bài 0–7 |

---

## Bài 0: Java chạy như thế nào ([bài giảng chi tiết](gd1/bai-00-java-chay-nhu-the-nao.md))
- **Hiểu:**
  - JDK, JVM, bytecode.
  - Vì sao Java phải biên dịch (`javac`) trước khi chạy, khác với Python chạy thẳng.
  - `public static void main` là gì.
- **Làm:**
  - Cài JDK 21 và VS Code Extension Pack for Java.
  - Tự gõ `javac Main.java` rồi `java Main` một lần bằng tay, sau đó mới dùng IDE.
  - Tạo project Maven trong thư mục `core-java/` của repo.
- **Kiểm:** chương trình in ra "MiniBank khởi động".
- **Hỏi:**
  - JDK khác JRE và JVM thế nào?
  - Vì sao người ta nói Java "viết một lần, chạy mọi nơi"?

## Bài 1: Biến, kiểu dữ liệu và tiền ([bài giảng chi tiết](gd1/bai-01-bien-kieu-du-lieu-va-tien.md))
- **Hiểu:**
  - Kiểu nguyên thủy (`int`, `long`, `double`, `boolean`) khác kiểu tham chiếu (`String`, đối tượng).
  - Java bắt khai báo kiểu, khác với Python.
  - `0.1 + 0.2 != 0.3`, nên **tiền phải dùng `BigDecimal`**. Làm tròn (`RoundingMode`), autoboxing.
- **Làm:** thí nghiệm bằng `jshell`, rồi viết `InterestDemo`: tính lãi 0,45%/tháng cho 5 sổ bằng `double` và `BigDecimal` để thấy lệch đồng, sau đó tính lãi nhập gốc 12 tháng bằng `BigDecimal`.
- **Kiểm:** `InterestDemo` in đúng từng ký tự kết quả trong bài giảng.
- **Hỏi:**
  - Vì sao không dùng `double` cho tiền?
  - `int` khác `Integer` thế nào?
  - Autoboxing là gì?

## Bài 2: Class, object, đóng gói và test đầu tiên
- **Hiểu:**
  - Class và object.
  - Constructor, `private` + getter.
  - Vì sao không cho sửa `balance` trực tiếp từ bên ngoài (đóng gói).
  - `this`.
  - JUnit 5: viết một test.
- **Làm:** viết `Customer` và `Account` có `deposit()` và `withdraw()`.
- **Kiểm:** các test `AccountTest` chuyển xanh: nạp tiền âm bị từ chối, rút quá số dư bị từ chối.
- **Hỏi:**
  - Đóng gói là gì? Chỉ ra chỗ đóng gói trong code của anh.
  - Constructor khác method thế nào?

## Bài 3: Bộ nhớ, tham chiếu, String, equals/hashCode
- **Hiểu:**
  - Heap và Stack.
  - Biến chứa tham chiếu tới đối tượng.
  - Java luôn truyền theo giá trị, nhưng với đối tượng thì giá trị đó là tham chiếu.
  - String là bất biến, String pool.
  - `==` khác `equals()`.
  - `equals`/`hashCode` và `record`.
- **Làm:**
  - Viết `AccountNumber` thành `record`.
  - Thử bỏ `equals` đi để xem `HashMap` hoạt động sai thế nào.
- **Kiểm:** test 2 số tài khoản giống nhau phải `equals` nhau.
- **Hỏi:**
  - Heap khác Stack thế nào?
  - Vì sao String bất biến?
  - Vì sao ghi đè `equals` thì phải ghi đè cả `hashCode`?
  - Java truyền tham chiếu hay truyền giá trị?

## Bài 4: Exception
- **Hiểu:**
  - Checked và unchecked exception.
  - Tự định nghĩa exception.
  - `try/catch/finally`, try-with-resources.
  - Không được "nuốt" lỗi (catch rồi bỏ qua).
- **Làm:** viết `InsufficientBalanceException` và `AccountLockedException`.
- **Kiểm:** test rút tiền từ tài khoản bị khóa phải ném đúng exception.
- **Hỏi:**
  - Checked khác unchecked thế nào?
  - Khi nào nên tự định nghĩa exception?

## Bài 5: Collections, Generics, Stream
- **Hiểu:**
  - `List`, `Map`, `Set` và khi nào dùng loại nào.
  - Generics `<T>`.
  - Lambda và Stream: `filter`, `map`, `sum`. Tương tự list comprehension của Python.
  - `Optional`.
- **Làm:**
  - Kho tài khoản dùng `Map<AccountNumber, Account>`.
  - Sao kê dùng `List<Transaction>`.
  - Lọc giao dịch theo tháng, tính tổng tiền ra.
- **Kiểm:** test sao kê đúng số giao dịch và đúng tổng tiền.
- **Hỏi:**
  - `ArrayList` khác `LinkedList` thế nào?
  - `HashMap` hoạt động ra sao bên trong?
  - Vì sao `HashMap` không an toàn khi chạy đa luồng?

## Bài 6: Interface, kế thừa, đa hình (đủ 4 tính chất OOP)
- **Hiểu:**
  - Interface khác abstract class.
  - Kế thừa và đa hình.
  - "Lập trình theo interface", thứ mà Spring dùng ở khắp nơi.
- **Làm:**
  - Viết interface `AccountRepository` và bản cài đặt `InMemoryAccountRepository`.
  - Viết abstract `Account`, rồi `PaymentAccount` và `SavingAccount` mỗi loại tính lãi một kiểu.
  - Viết `TransferService` chuyển tiền và ghi bút toán kép.
- **Kiểm:**
  - Test chuyển tiền: tổng Nợ phải bằng tổng Có.
  - Test thay repository bằng một bản giả mà không phải sửa `TransferService`.
- **Hỏi:**
  - Nêu 4 tính chất OOP và chỉ từng tính chất trong code của anh.
  - Interface khác abstract class thế nào?
  - Vì sao Spring cần interface?

## Bài 7: Đa luồng, race condition, deadlock
- **Hiểu:**
  - Thread và `ExecutorService`.
  - Race condition, `synchronized`.
  - Deadlock và cách khóa theo thứ tự.
  - `volatile`, `AtomicLong`, `ConcurrentHashMap`.
- **Làm:**
  - Cho 1.000 lệnh chuyển chạy song song để thấy tiền bị sai.
  - Sửa bằng `synchronized`.
  - Cho 2 người chuyển chéo cho nhau để thấy chương trình bị treo vì deadlock.
  - Sửa bằng cách luôn khóa tài khoản có số nhỏ hơn trước.
- **Kiểm:** **test checkpoint GĐ1**: sau 1.000 lệnh song song, tổng tiền toàn hệ thống không đổi.
- **Hỏi:**
  - Race condition là gì?
  - `volatile` dùng để làm gì, và vì sao nó không thay được `synchronized`?
  - Deadlock xảy ra khi nào, cách tránh thế nào?

## Bài 8: Stack, Queue, Linked list và ôn tập
- **Hiểu:** tự cài đặt Stack, Queue, Linked list đơn giản, rồi so với các lớp có sẵn của Java.
- **Làm:** hàng đợi lệnh chuyển tiền xử lý theo thứ tự đến trước, xử lý trước (FIFO).
- **Kiểm:** test hàng đợi giữ đúng thứ tự.
- **Hỏi:** ôn lại toàn bộ câu hỏi từ Bài 0 đến Bài 7.

---

## Kết thúc GĐ1
- Đạt checkpoint (xem [mục tiêu và lộ trình](../00-muc-tieu-va-lo-trinh.md)).
- **Phỏng vấn giả lập GĐ1**, 30 phút, tiếng Việt, chấm theo thang 10 điểm. Từ 7 điểm trở lên thì sang GĐ2.
- Sang GĐ2: đưa đúng các class này lên Spring Boot. Anh sẽ thấy Spring thực chất chỉ làm hộ những gì anh đã tự làm bằng tay ở GĐ1.
