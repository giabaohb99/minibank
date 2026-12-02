# GĐ1: Java thuần, giáo án từng bài

Trạng thái: đã chốt (02/12/2026)

Mục tiêu: hiểu Java ở mức đủ để Spring không còn là "phép màu", và trả lời được các câu hỏi Java core khi phỏng vấn. Không học dàn trải. Bài nào cũng gắn vào MiniBank.

Mỗi bài theo cùng một nhịp:
1. **Hiểu**: đọc phần lý thuyết ngắn. Em giảng, có so sánh với Python/PHP.
2. **Làm**: code đúng một tính năng nhỏ của MiniBank.
3. **Kiểm**: chạy test. Từ Bài 2 trở đi, test đỏ được viết sẵn, anh làm cho xanh.
4. **Hỏi**: tự trả lời 3-5 câu phỏng vấn, nói thành tiếng.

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

## Bài 1: Biến, kiểu dữ liệu và tiền
- **Hiểu:**
  - Kiểu nguyên thủy (`int`, `long`, `double`, `boolean`) khác kiểu tham chiếu (`String`, đối tượng).
  - Java bắt khai báo kiểu, khác với Python.
  - `0.1 + 0.2 != 0.3`, nên **tiền phải dùng `BigDecimal`**.
- **Làm:** tính lãi tiết kiệm 12 tháng, một lần bằng `double`, một lần bằng `BigDecimal`, rồi so sánh kết quả.
- **Kiểm:** kết quả dùng `BigDecimal` đúng đến từng đồng.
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
