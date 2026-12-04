# Bài 3: Bộ nhớ, tham chiếu, String, equals/hashCode

| | |
|---|---|
| **Giai đoạn** | GĐ1: Java thuần ([giáo án](../gd1-java-thuan.md)) |
| **Bài trước** | [Bài 2: Class, object, đóng gói và test đầu tiên](bai-02-class-object-dong-goi-va-test.md) |
| **Bài sau** | Bài 4: Exception |
| **Cách học** | Đọc Phần A → đọc hết Phần B (lý thuyết) → làm Phần C (thực hành) → tự kiểm tra ở Phần D → nộp bài ở Phần E |
| **Câu hỏi trung tâm** | Khi nào hai thứ được coi là "bằng nhau"? Và vì sao trả lời sai câu này làm `HashMap` tìm không ra dữ liệu? |

> Bài này cũng làm theo kiểu Bài 2: em viết sẵn **test đỏ**, anh viết code cho xanh. Tính năng mới là class `AccountNumber`: số tài khoản không còn là một `String` trần, mà là một **giá trị** có quy tắc riêng.

## Mục lục

- [Phần A. Trước khi học](#phần-a-trước-khi-học)
  - [A.1. Điều kiện đầu vào](#a1-điều-kiện-đầu-vào)
  - [A.2. Output sau bài học](#a2-output-sau-bài-học)
  - [A.3. Bản đồ bài học](#a3-bản-đồ-bài-học)
- [Phần B. Lý thuyết](#phần-b-lý-thuyết)
  - [B.1. Stack và Heap](#b1-stack-và-heap)
  - [B.2. Biến tham chiếu và bí danh](#b2-biến-tham-chiếu-và-bí-danh)
  - [B.3. Java luôn truyền theo giá trị](#b3-java-luôn-truyền-theo-giá-trị)
  - [B.4. `==` và `equals`](#b4--và-equals)
  - [B.5. String](#b5-string)
  - [B.6. `equals` và `hashCode`](#b6-equals-và-hashcode)
  - [B.7. Đối tượng giá trị và thực thể](#b7-đối-tượng-giá-trị-và-thực-thể)
  - [B.8. `record`](#b8-record)
  - [B.9. JUnit: test có tham số](#b9-junit-test-có-tham-số)
- [Phần C. Thực hành](#phần-c-thực-hành)
  - [C.1. Lấy code và chạy test](#c1-lấy-code-và-chạy-test)
  - [C.2. Thí nghiệm: tham chiếu và cách truyền tham số](#c2-thí-nghiệm-tham-chiếu-và-cách-truyền-tham-số)
  - [C.3. Thí nghiệm: String, Stack, khóa của HashMap](#c3-thí-nghiệm-string-stack-khóa-của-hashmap)
  - [C.4. Nhiệm vụ 1: viết `AccountNumber`](#c4-nhiệm-vụ-1-viết-accountnumber)
  - [C.5. Nhiệm vụ 2: chuyển sang `record`](#c5-nhiệm-vụ-2-chuyển-sang-record)
  - [C.6. Nhiệm vụ 3: `Account` dùng `AccountNumber`](#c6-nhiệm-vụ-3-account-dùng-accountnumber)
  - [C.7. Chạy chương trình](#c7-chạy-chương-trình)
  - [C.8. Commit](#c8-commit)
- [Phần D. Tự kiểm tra](#phần-d-tự-kiểm-tra)
- [Phần E. Nộp bài](#phần-e-nộp-bài)
- [Phụ lục 1. Bảng lệnh tra nhanh](#phụ-lục-1-bảng-lệnh-tra-nhanh)
- [Phụ lục 2. Thuật ngữ](#phụ-lục-2-thuật-ngữ)

---

# Phần A. Trước khi học

## A.1. Điều kiện đầu vào

### Kiến thức nền cần có

| Kiến thức | Cần ở mức nào | Học ở đâu |
|---|---|---|
| Kiểu nguyên thủy và kiểu tham chiếu, `null` | Biết biến đối tượng chứa "đường dẫn" tới đối tượng | [Bài 1, B.3](bai-01-bien-kieu-du-lieu-va-tien.md#b3-kiểu-tham-chiếu-và-null) |
| `BigDecimal.equals` so cả scale | Biết `equals` của `BigDecimal` khác `compareTo` | [Bài 1, B.6](bai-01-bien-kieu-du-lieu-va-tien.md#b6-bigdecimal) |
| Bộ đệm `Integer` -128..127 | Biết `==` giữa hai `Integer` có lúc đúng lúc sai | [Bài 1, B.9](bai-01-bien-kieu-du-lieu-va-tien.md#b9-wrapper-class-và-autoboxing) |
| Đóng gói, `final` | Field `private final`, không có setter | [Bài 2, B.4](bai-02-class-object-dong-goi-va-test.md#b4-đóng-gói-và-bất-biến-của-đối-tượng), [B.5](bai-02-class-object-dong-goi-va-test.md#b5-final-và-static) |
| Nạp chồng hàm | Cùng tên, khác tham số | [Bài 2, B.6](bai-02-class-object-dong-goi-va-test.md#b6-nạp-chồng-hàm-overloading) |
| JUnit 5, đọc Failure/Error | `@Test`, `assertEquals`, `assertThrows` | [Bài 2, B.8](bai-02-class-object-dong-goi-va-test.md#b8-junit-5) |
| Đổi chữ ký có `javac` dẫn đường | Xóa hoặc đổi, rồi sửa theo lỗi biên dịch | [Bài 2, B.10](bai-02-class-object-dong-goi-va-test.md#b10-đổi-chữ-ký-hàm-với-sự-trợ-giúp-của-trình-biên-dịch) |
| Code MiniBank sau Bài 2 | `Account` có khóa và hạn mức rút | Commit `35a14b8` |

### Công cụ cần có

Không cần cài thêm. Bài này dùng lại `jshell` của Bài 1, nhưng thêm tùy chọn `--class-path` để dùng được các class MiniBank trong `jshell`.

| Công cụ | Kiểm tra | Kết quả đúng |
|---|---|---|
| JDK 21 | `java -version` | Có chữ `21` |
| jshell | `jshell --version` | `jshell 21...` |

## A.2. Output sau bài học

### Kiến thức: học xong, anh giải thích được

1. Stack và Heap chứa gì, khi nào gặp `StackOverflowError` (B.1).
2. `Account b = a;` thì có mấy tài khoản (B.2).
3. **Java truyền tham chiếu hay truyền giá trị** (B.3), câu phỏng vấn kinh điển.
4. `==` khác `equals` thế nào (B.4).
5. Vì sao `String` bất biến, String pool là gì, vì sao không so chuỗi bằng `==` (B.5).
6. **Vì sao ghi đè `equals` thì phải ghi đè `hashCode`**, và `HashMap` dùng hai hàm này ra sao (B.6).
7. Đối tượng giá trị khác thực thể thế nào, class nào nên có `equals` (B.7).
8. `record` tự sinh ra những gì (B.8).

### Kỹ năng: học xong, anh làm được

1. Dùng `jshell` với class của project để thử nhanh.
2. Viết `equals`, `hashCode`, `toString` đúng hợp đồng.
3. Chuyển một class giá trị sang `record` mà không làm đỏ test.
4. Viết test có tham số (`@ParameterizedTest`).

### Sản phẩm cần nộp

| # | Output | Kiểm bằng cách nào |
|---|---|---|
| 1 | `AccountNumber` kiểm tra đúng 9 chữ số, có `equals`, `hashCode`, `toString` | 17 test trong `AccountNumberTest` xanh |
| 2 | `AccountNumber` đã chuyển thành `record` | Test vẫn xanh, file ngắn đi |
| 3 | `Account` dùng `AccountNumber` thay cho `String` | `.\mvnw.cmd test` báo **`Tests run: 50, Failures: 0, Errors: 0`** |
| 4 | Main chạy đúng | In ra `Tài khoản 100000001`, không phải `AccountNumber[value=...]` |
| 5 | Đã làm thí nghiệm C.2, C.3 | Nói được kết quả của từng dòng trước khi chạy |
| 6 | Commit lên GitHub, cập nhật [tiến độ](../../tien-do.md) | Thấy trên https://github.com/giabaohb99/minibank |
| 7 | Trả lời câu hỏi ôn tập ở D.2 | Tự nói thành tiếng, không mở đáp án |

## A.3. Bản đồ bài học

| # | Kiến thức | Nói gọn | Lý thuyết | Thực hành |
|---|---|---|---|---|
| 1 | Stack, Heap | Biến cục bộ ở Stack, object ở Heap | B.1 | C.3 |
| 2 | Tham chiếu, bí danh | Gán object là chép đường dẫn, không chép object | B.2 | C.2 |
| 3 | Truyền theo giá trị | Hàm nhận bản sao của biến. Với object, bản sao đó là đường dẫn | B.3 | C.2 |
| 4 | `==` và `equals` | `==` hỏi "cùng một object?", `equals` hỏi "cùng giá trị?" | B.4 | C.3 |
| 5 | String | Bất biến, có pool, so bằng `equals` | B.5 | C.3 |
| 6 | `equals`/`hashCode` | Bằng nhau thì phải cùng `hashCode`, nếu không `HashMap` hỏng | B.6 | C.4 |
| 7 | Giá trị, thực thể | Số tài khoản là giá trị. Tài khoản là thực thể | B.7 | C.4, C.6 |
| 8 | `record` | Class giá trị viết trong một dòng | B.8 | C.5 |
| 9 | Test có tham số | Một hàm test chạy với nhiều đầu vào | B.9 | C.4 |

---

# Phần B. Lý thuyết

> Đọc hết phần này trước khi sang Phần C. Mỗi mục kết thúc bằng một dòng **Tóm lại**.

## B.1. Stack và Heap

Khi chạy, JVM chia bộ nhớ làm nhiều vùng. Hai vùng cần biết ngay:

| | Stack | Heap |
|---|---|---|
| Chứa gì | Biến cục bộ, tham số của hàm đang chạy | Mọi object tạo bằng `new` (và mảng) |
| Tổ chức | Mỗi lần gọi hàm thêm một **khung** (frame). Hàm kết thúc thì khung bị bỏ | Một vùng lớn dùng chung |
| Ai dọn | Tự dọn khi hàm kết thúc | **Bộ thu gom rác** (Garbage Collector, GC) dọn object không còn ai trỏ tới |
| Mỗi luồng | Mỗi luồng (thread) một Stack riêng | Mọi luồng dùng chung một Heap |
| Hết chỗ thì | `StackOverflowError` (thường do đệ quy không dừng) | `OutOfMemoryError` |

```java
void deposit() {
    BigDecimal amount = input.readVnd("Số tiền nạp: ");   // biến amount nằm trên Stack
    account.deposit(amount);                               // object BigDecimal nằm trên Heap
}
```
Biến `amount` (trên Stack) chỉ giữ **đường dẫn** tới object `BigDecimal` (trên Heap). Hàm kết thúc thì biến `amount` mất. Object `BigDecimal` vẫn còn nếu `Account` đang giữ nó (đã cộng vào `balance`), hoặc bị GC dọn nếu không ai giữ.

Biến nguyên thủy (`int`, `long`, `boolean`...) là biến cục bộ thì nằm thẳng trên Stack. Field của object thì nằm trong object, tức là trên Heap, dù là kiểu nguyên thủy (`boolean locked` của `Account` nằm trên Heap).

So với Python và PHP: cả hai cũng có bộ thu gom rác, anh không phải tự giải phóng bộ nhớ như C. Khác biệt là Java cho chỉnh kích thước Heap khi chạy (`java -Xmx512m ...`), sẽ gặp lại khi chạy Spring trong Docker ở GĐ2.

**Tóm lại:** biến cục bộ nằm trên Stack, object nằm trên Heap. Biến đối tượng chỉ giữ đường dẫn tới object. GC dọn object không còn ai trỏ tới.

## B.2. Biến tham chiếu và bí danh

```java
Account a = new Account("100000001", new Customer("An"));
Account b = a;
b.deposit(new BigDecimal("500000"));
a.getBalance();   // 500000
```
- `new Account(...)` tạo **một** object trên Heap.
- `a` giữ đường dẫn tới object đó. `Account b = a;` **chép đường dẫn**, không chép object.
- `a` và `b` là hai **bí danh** (alias) của cùng một tài khoản. Nạp qua `b` thì nhìn qua `a` cũng thấy.

Trong `jshell`, object không có `toString` riêng in ra dạng `TênClass@số`, ví dụ `Account@21213b92`. Con số phía sau là `hashCode` mặc định viết theo hệ 16. `a` và `b` in ra cùng một số, vì là cùng một object (thấy ở C.2).

Bí danh là nguồn của nhiều lỗi khó tìm: một chỗ sửa object, chỗ khác bất ngờ thấy object đổi. Đây là một lý do để ưu tiên **object bất biến** như `BigDecimal`, `String`, `AccountNumber`: không ai sửa được thì có bao nhiêu bí danh cũng an toàn.

**Tóm lại:** gán biến đối tượng là chép đường dẫn. Hai biến có thể cùng trỏ một object.

## B.3. Java luôn truyền theo giá trị

Khi gọi hàm, Java **chép giá trị của biến** vào tham số. Không có ngoại lệ.
- Biến nguyên thủy: chép con số. Hàm sửa tham số thì biến bên ngoài không đổi.
- Biến đối tượng: chép **đường dẫn**. Tham số và biến bên ngoài cùng trỏ một object:
  - Hàm **gọi hàm của object** (như `x.deposit(...)`), tức là sửa object, thì bên ngoài thấy thay đổi.
  - Hàm **gán tham số sang object khác** (`x = new Account(...)`) thì chỉ bản sao đường dẫn đổi, biến bên ngoài vẫn trỏ object cũ.

```java
void tang(int n) { n = n + 1; }                        // không ảnh hưởng bên ngoài
void napThem(Account x) { x.deposit(...); }             // bên ngoài thấy số dư tăng
void doiTaiKhoan(Account x) { x = new Account(...); }   // bên ngoài không đổi
```
Kết quả thật ở C.2.

Câu "Java truyền tham chiếu" là **sai**. Câu đúng: "Java luôn truyền theo giá trị. Với đối tượng, giá trị được truyền là tham chiếu."

| | Java | Python | PHP |
|---|---|---|---|
| Số, chuỗi | Chép giá trị | Chép tham chiếu, nhưng số và chuỗi bất biến nên như chép giá trị | Chép giá trị |
| Object | Chép tham chiếu | Chép tham chiếu (giống Java) | Chép "handle" (giống Java) |
| Mảng | Mảng là object: chép tham chiếu | `list` là object: chép tham chiếu | **Chép cả mảng** (copy-on-write) |
| Truyền tham chiếu thật | Không có | Không có | Có, viết `&$x` |

Chỗ dễ nhầm khi từ PHP sang: trong PHP, truyền `array` vào hàm rồi sửa thì mảng bên ngoài không đổi. Trong Java, truyền mảng hoặc `List` vào hàm rồi sửa thì **bên ngoài đổi theo**.

**Tóm lại:** Java luôn truyền theo giá trị. Với object, giá trị đó là đường dẫn: sửa object thì bên ngoài thấy, gán tham số sang object khác thì bên ngoài không thấy.

## B.4. `==` và `equals`

| | `==` | `equals` |
|---|---|---|
| Với kiểu nguyên thủy | So giá trị: `5 == 5` | Không dùng được |
| Với object | Hỏi **"có phải cùng một object không?"** (so đường dẫn) | Hỏi **"có cùng giá trị không?"**, theo cách class đó tự định nghĩa |
| Ghi đè được không | Không | Được, mọi class đều kế thừa `equals` từ `Object` |

**Điểm mấu chốt:** `equals` mặc định (của class `Object`) **chính là `==`**. Class nào không tự viết `equals` thì hai object khác nhau luôn "không bằng nhau", dù dữ liệu giống hệt. Ví dụ ở C.2: hai `Account` cùng số tài khoản, cùng chủ, nhưng `a.equals(c)` ra `false`.

Các class có sẵn đã viết `equals` theo giá trị: `String`, `Integer`, `BigDecimal`, `LocalDate`, `List`, `Map`... Nhưng mỗi class định nghĩa "bằng nhau" theo cách riêng:
- `BigDecimal`: `equals` so cả scale, nên `1.0` khác `1.00` ([Bài 1, B.6](bai-01-bien-kieu-du-lieu-va-tien.md#b6-bigdecimal)).
- `Integer`: `==` chỉ đúng trong khoảng -128..127 nhờ bộ đệm ([Bài 1, B.9](bai-01-bien-kieu-du-lieu-va-tien.md#b9-wrapper-class-và-autoboxing)).

**Quy tắc:** với object, muốn so giá trị thì **luôn dùng `equals`**. Chỉ dùng `==` cho kiểu nguyên thủy, cho `enum`, và khi thật sự muốn hỏi "cùng một object".

So với Python: `==` của Python giống `equals` của Java, còn `is` của Python giống `==` của Java. Với PHP: `==` so lỏng có ép kiểu, `===` so chặt. Với object, PHP `==` so thuộc tính, `===` so cùng một object.

**Tóm lại:** `==` hỏi cùng một object, `equals` hỏi cùng giá trị. `equals` mặc định chính là `==`, nên class giá trị phải tự viết `equals`.

## B.5. String

### `String` bất biến

Không hàm nào của `String` sửa được chuỗi. `toUpperCase()`, `strip()`, `replace()`... đều **trả về chuỗi mới**:
```java
String s = "minibank";
s.toUpperCase();        // tạo ra "MINIBANK" rồi bỏ đi
s;                      // vẫn "minibank"
s = s.toUpperCase();    // phải gán lại
```
Giống `BigDecimal` ở Bài 1: quên gán là mất kết quả.

**Vì sao Java làm `String` bất biến:**
1. **An toàn:** chuỗi dùng làm tên file, URL, mật khẩu, khóa `HashMap`. Nếu sửa được, kiểm tra xong rồi bị sửa thì kiểm tra vô nghĩa.
2. **Dùng chung được:** nhiều biến trỏ một chuỗi mà không sợ ai sửa. Nhờ vậy có String pool.
3. **Đệm được `hashCode`:** chuỗi không đổi thì `hashCode` không đổi, tính một lần rồi nhớ. Rất hợp làm khóa `HashMap`.
4. **An toàn đa luồng:** nhiều luồng cùng đọc không cần khóa.

### String pool

Các chuỗi viết thẳng trong code (`"n"`, `"minibank"`), gọi là **literal**, được JVM gom vào một vùng gọi là **String pool**. Cùng một literal ở hai chỗ thì dùng chung một object:

| Code | `==` ra | Vì sao |
|---|---|---|
| `"n" == "n"` | `true` | Cùng literal, cùng object trong pool |
| `new String("n") == "n"` | `false` | `new` luôn tạo object mới |
| `"mini" + "bank" == "minibank"` | `true` | Ghép 2 literal được `javac` tính sẵn lúc biên dịch |
| `part + "bank" == "minibank"` (với `part` là biến) | `false` | Ghép lúc chạy tạo object mới |
| Chuỗi đọc từ bàn phím `== "n"` | `false` | Chuỗi đọc lúc chạy là object mới |

Dòng cuối là lý do **không bao giờ so chuỗi bằng `==`**: test với literal thì đúng, chạy thật với chuỗi người dùng gõ thì sai. `Main` của MiniBank dùng `switch (choice)`, mà `switch` trên `String` dùng `equals` nên đúng.

### So chuỗi an toàn với `null`

```java
"n".equals(choice)       // choice là null thì ra false
choice.equals("n")       // choice là null thì ném NullPointerException
Objects.equals(a, b)     // cả hai có thể null
```
Viết literal đứng trước, hoặc dùng `Objects.equals`.

### Ghép nhiều chuỗi: `StringBuilder`

Vì `String` bất biến, mỗi lần `s = s + "x"` trong vòng lặp là tạo một chuỗi mới và bỏ chuỗi cũ. Ghép nhiều lần trong vòng lặp thì dùng `StringBuilder`, là một chuỗi **sửa được**:
```java
StringBuilder sb = new StringBuilder();
for (int i = 1; i <= 3; i++) {
    sb.append("1000000").append(i).append(i < 3 ? ", " : "");
}
sb.toString();   // "10000001, 10000002, 10000003"
```
Ghép vài chuỗi trên một dòng (`"Tài khoản " + number + " đang bị khóa"`) thì cứ dùng `+`, `javac` tự tối ưu.

**Tóm lại:** `String` bất biến, hàm của nó trả về chuỗi mới. Literal dùng chung trong String pool, nên `==` có lúc đúng lúc sai. Luôn so chuỗi bằng `equals`, ghép trong vòng lặp bằng `StringBuilder`.

## B.6. `equals` và `hashCode`

### `HashMap` tìm dữ liệu thế nào

`HashMap` (giống `dict` của Python, mảng kết hợp của PHP) chia dữ liệu vào nhiều **ngăn** (bucket). Khi `put(key, value)` hoặc `get(key)`:
1. Gọi `key.hashCode()` để ra một số nguyên, từ đó chọn **ngăn**.
2. Trong ngăn đó, gọi `key.equals(...)` với từng khóa có sẵn để tìm đúng khóa.

`HashSet` làm y như vậy (bên trong nó chính là một `HashMap`).

Hệ quả: hai khóa "bằng nhau" mà `hashCode` khác nhau thì rơi vào **hai ngăn khác nhau**. `HashMap` tìm sai ngăn, không bao giờ gọi tới `equals`, và trả về `null`. Ở C.4 anh sẽ thấy đúng chuyện này: viết `equals` mà chưa viết `hashCode` thì `HashSet` vẫn giữ 2 số tài khoản giống nhau, `HashMap` vẫn trả về `null`.

### Hợp đồng của `equals`

Javadoc của `Object.equals` yêu cầu, với mọi `x`, `y`, `z` khác `null`:
1. **Phản xạ:** `x.equals(x)` là `true`.
2. **Đối xứng:** `x.equals(y)` thì `y.equals(x)`.
3. **Bắc cầu:** `x.equals(y)` và `y.equals(z)` thì `x.equals(z)`.
4. **Nhất quán:** object không đổi thì gọi bao nhiêu lần cũng ra cùng kết quả.
5. `x.equals(null)` là `false`, không được ném lỗi.

### Hợp đồng của `hashCode`

1. Hai object `equals` nhau **phải** có cùng `hashCode`.
2. Hai object có cùng `hashCode` **chưa chắc** `equals` nhau (gọi là trùng hash, được phép).
3. Object không đổi thì `hashCode` không đổi.

`hashCode` mặc định của `Object` gần như khác nhau cho mỗi object, và đổi qua mỗi lần chạy. Vì vậy, **ghi đè `equals` mà không ghi đè `hashCode` là vi phạm luật 1**.

### Cách viết

```java
@Override
public boolean equals(Object other) {
    if (this == other) {                                 // 1. cùng một object: chắc chắn bằng
        return true;
    }
    if (!(other instanceof AccountNumber that)) {        // 2. null hoặc khác kiểu: không bằng
        return false;
    }
    return value.equals(that.value);                     // 3. so các field quyết định "bằng nhau"
}

@Override
public int hashCode() {
    return value.hashCode();                             // dùng đúng các field đã dùng trong equals
}
```
- **Tham số phải là `Object`**, không phải `AccountNumber`. Viết `equals(AccountNumber other)` là **nạp chồng** ([Bài 2, B.6](bai-02-class-object-dong-goi-va-test.md#b6-nạp-chồng-hàm-overloading)) chứ không phải ghi đè. `HashMap` và `assertEquals` gọi `equals(Object)`, nên hàm của anh không bao giờ được gọi (thử ở D.3).
- **`@Override`**: nhờ `javac` kiểm tra hàm này có thật sự ghi đè hàm của lớp cha không. Viết sai tham số thì `javac` báo `method does not override or implement a method from a supertype`. Luôn ghi `@Override`.
- `other instanceof AccountNumber that`: kiểm tra kiểu, đúng thì gán luôn vào biến `that` (cú pháp có từ Java 16). `null instanceof ...` luôn là `false`, nên không cần kiểm tra `null` riêng.
- Nhiều field thì `hashCode` viết `return Objects.hash(field1, field2);`.

### Khóa của `HashMap` phải bất biến

Nếu object đã làm khóa trong `HashMap` rồi bị sửa, `hashCode` đổi, `HashMap` tìm sai ngăn. Object bị "kẹt" trong map: vẫn chiếm chỗ nhưng không lấy ra được (thí nghiệm ở C.3). Đây là lý do `AccountNumber` có field `final` và không có hàm sửa.

**Tóm lại:** `HashMap` dùng `hashCode` để chọn ngăn rồi dùng `equals` để tìm khóa. Ghi đè `equals` thì phải ghi đè `hashCode`, dùng cùng các field. Tham số `equals` phải là `Object`, luôn có `@Override`. Khóa phải bất biến.

## B.7. Đối tượng giá trị và thực thể

Không phải class nào cũng cần `equals`. Hỏi: **hai object này "bằng nhau" nghĩa là gì?**

| | Đối tượng giá trị (value object) | Thực thể (entity) |
|---|---|---|
| Nhận diện bằng | Giá trị của nó | Một mã định danh, và nó tồn tại theo thời gian |
| Thay đổi được không | Không, muốn khác thì tạo cái mới | Có, trạng thái thay đổi |
| Ví dụ | `AccountNumber`, `BigDecimal` (số tiền), `LocalDate` | `Account` (số dư đổi liên tục), `Customer` |
| `equals` | Theo giá trị, tự viết hoặc dùng `record` | Thường để mặc định, hoặc so theo mã định danh |

- Hai tờ 100.000 đ là "bằng nhau" dù là hai tờ khác nhau: đó là giá trị.
- Hai tài khoản cùng có 1 triệu đ **không phải** cùng một tài khoản: đó là thực thể.
- Hai khách hàng cùng tên "Nguyễn Văn An" **không phải** cùng một người. Nếu `Customer` có `equals` theo họ tên thì sai. Muốn so, phải có mã định danh như số CCCD hoặc mã khách hàng.

Ở bài này, `Account` **không** viết `equals`. Sang GĐ2, khi lưu vào cơ sở dữ liệu bằng JPA, thực thể sẽ có `id`, và cách viết `equals` cho thực thể có nhiều cái bẫy riêng.

**Tóm lại:** đối tượng giá trị so theo giá trị và nên bất biến. Thực thể nhận diện theo mã định danh. Không phải class nào cũng nên có `equals`.

## B.8. `record`

Viết một class giá trị đầy đủ (field `private final`, constructor, getter, `equals`, `hashCode`, `toString`) tốn khoảng 40 dòng. Từ Java 16, `record` viết gọn trong một dòng:

```java
public record AccountNumber(String value) { }
```
`javac` tự sinh:
- field `private final String value`;
- constructor `AccountNumber(String value)`;
- hàm đọc **`value()`** (không phải `getValue()`);
- `equals` và `hashCode` theo tất cả các field;
- `toString` dạng `AccountNumber[value=100000001]`.

### Constructor rút gọn: chỗ để kiểm tra đầu vào

```java
public record AccountNumber(String value) {
    public AccountNumber {                       // không có danh sách tham số
        if (value == null || !value.matches("\\d{9}")) {
            throw new IllegalArgumentException("...");
        }
        // record tự gán this.value = value ở cuối
    }
}
```

### Những điều cần biết về `record`

| Điều | Giải thích |
|---|---|
| Không có setter, field là `final` | Bất biến ngay từ thiết kế |
| Bất biến **nông** | Nếu field là `List` sửa được thì nội dung list vẫn bị sửa |
| Viết lại được hàm tự sinh | Như `toString` ở C.5 |
| Không `extends` class khác được, không bị class khác kế thừa | Ngầm định `final` |
| Thêm được hàm thường, hàm `static` | Không thêm được field thường (không phải `static`) |

MiniBank đã có một `record` từ trước: `SavingQuote` trong package `saving`.

So sánh: Python có `@dataclass(frozen=True)`. PHP 8.1 có thuộc tính `readonly`, PHP 8.2 có `readonly class`, nhưng PHP không tự sinh hàm so sánh như `record`.

**Tóm lại:** `record` là class giá trị bất biến, tự sinh constructor, hàm đọc, `equals`, `hashCode`, `toString`. Kiểm tra đầu vào trong constructor rút gọn.

## B.9. JUnit: test có tham số

Muốn thử 8 đầu vào sai, không cần viết 8 hàm test:
```java
@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = { "   ", "10000000", "1000000011", "10000000a", "100.000.001", " 100000001" })
void invalidNumberIsRejected(String value) {
    assertThrows(IllegalArgumentException.class, () -> new AccountNumber(value));
}
```
- `@ParameterizedTest` thay cho `@Test`: hàm chạy một lần cho mỗi giá trị.
- `@ValueSource(strings = {...})`: danh sách giá trị.
- `@NullAndEmptySource`: thêm 2 giá trị `null` và `""`.
- Tổng cộng 8 lần chạy, Maven đếm là 8 test.

Các hàm kiểm tra mới trong bài:

| Hàm | Đúng khi |
|---|---|
| `assertSame(a, b)` | `a == b`: cùng một object |
| `assertNotSame(a, b)` | `a != b`: hai object khác nhau |
| `assertNotEquals(a, b)` | `!a.equals(b)` |

**Tóm lại:** `@ParameterizedTest` chạy một hàm test với nhiều đầu vào. `assertSame` so `==`, `assertEquals` so `equals`.

---

# Phần C. Thực hành

> Mọi kết quả trong phần này được chạy thật trên JDK 21.0.13 ngày 04/12/2026.

| Bước | Làm gì | Lý thuyết liên quan |
|---|---|---|
| C.1 | Lấy code, chạy test, thấy 14 test đỏ | B.9 |
| C.2 | Thí nghiệm tham chiếu và cách truyền tham số | B.2, B.3, B.4 |
| C.3 | Thí nghiệm String, Stack, khóa của `HashMap` | B.1, B.5, B.6 |
| C.4 | Nhiệm vụ 1: viết `AccountNumber` | B.6, B.7 |
| C.5 | Nhiệm vụ 2: chuyển sang `record` | B.8 |
| C.6 | Nhiệm vụ 3: `Account` dùng `AccountNumber` | B.7, Bài 2 B.10 |
| C.7 | Chạy chương trình | |
| C.8 | Commit | |

**Làm C.2 và C.3 trước C.6**, vì thí nghiệm C.2 dùng `new Account("100000001", ...)`. Sau C.6, constructor này không còn.

## C.1. Lấy code và chạy test

1. Lấy code mới:
   ```powershell
   cd D:\giabao\minibank
   ```
   ```powershell
   git pull
   ```
   Lần pull này có:
   - `account/AccountNumber.java`: class khung, có field, constructor, hàm `value()`. Chưa kiểm tra đầu vào, chưa có `equals`, `hashCode`, `toString`.
   - `account/AccountNumberTest.java`: 17 test.
2. Chạy toàn bộ test:
   ```powershell
   cd core-java
   ```
   ```powershell
   .\mvnw.cmd test
   ```
3. Kết quả thật (đã bỏ thời gian chạy):
   ```
   [ERROR] Tests run: 17, Failures: 14, Errors: 0, Skipped: 0, ... <<< FAILURE! -- in vn.io.baohuynh.minibank.account.AccountNumberTest

   [ERROR] Failures:
   [ERROR]   AccountNumberTest.equalNumbersHaveTheSameHashCode:76 expected: <379645464> but was: <1030684756>
   [ERROR]   AccountNumberTest.hashMapFindsValueByAnEqualKey:94 expected: <Nguyễn Văn An> but was: <null>
   [ERROR]   AccountNumberTest.hashSetKeepsOnlyOneOfTwoEqualNumbers:85 expected: <1> but was: <2>
   [ERROR]   AccountNumberTest.invalidNumberIsRejected:37 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
   ... (dòng này lặp 8 lần, mỗi lần cho một đầu vào sai)
   [ERROR]   AccountNumberTest.rejectionMessageExplainsTheRule:42 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
   [ERROR]   AccountNumberTest.sameDigitsAreEqual:54 expected: <vn.io.baohuynh.minibank.account.AccountNumber@1b2abca6> but was: <vn.io.baohuynh.minibank.account.AccountNumber@6392827e>
   [ERROR]   AccountNumberTest.toStringIsJustTheDigits:99 expected: <100000001> but was: <vn.io.baohuynh.minibank.account.AccountNumber@25fb8912>
   [ERROR] Tests run: 50, Failures: 14, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```
   Các con số như `379645464` hay `@1b2abca6` là `hashCode` mặc định, **mỗi lần chạy mỗi khác**. Máy anh sẽ ra số khác, đúng như B.6 nói.

**Đọc báo cáo:**
- 33 test cũ vẫn xanh. 17 test mới có 14 đỏ, 3 xanh sẵn: `validNumberKeepsItsDigits`, `differentDigitsAreNotEqual`, `notEqualToNullOrToAString`. Hai test sau xanh vì `equals` mặc định (`==`) tình cờ cho đúng kết quả "không bằng".
- Lần này **toàn Failure, không có Error**: class khung không ném lỗi, chỉ cho kết quả sai (khác Bài 2).
- `sameDigitsAreEqual`: hai object cùng `"100000001"` mà in ra hai địa chỉ khác nhau, đúng chuyện `equals` mặc định là `==` (B.4).

## C.2. Thí nghiệm: tham chiếu và cách truyền tham số

**Làm gì:** mở `jshell` có nạp class của MiniBank, gõ từng dòng, **đoán kết quả trước khi bấm Enter**.

**Cách làm:**
1. Biên dịch rồi mở `jshell`, trong thư mục `core-java`:
   ```powershell
   .\mvnw.cmd compile
   ```
   ```powershell
   jshell --class-path target/classes
   ```
   `--class-path target/classes` cho `jshell` biết chỗ tìm các file `.class` của MiniBank ([Bài 0, B.7](bai-00-java-chay-nhu-the-nao.md#b7-classpath)).
2. Gõ lần lượt (kết quả thật ghi bên phải, sau `==>`):
   ```
   jshell> import java.math.BigDecimal;
   jshell> import vn.io.baohuynh.minibank.account.*;
   jshell> import vn.io.baohuynh.minibank.customer.Customer;

   jshell> Account a = new Account("100000001", new Customer("An"));
   a ==> vn.io.baohuynh.minibank.account.Account@21213b92
   jshell> Account b = a;
   b ==> vn.io.baohuynh.minibank.account.Account@21213b92
   jshell> b.deposit(new BigDecimal("500000"));
   jshell> a.getBalance()
   $7 ==> 500000
   jshell> a == b
   $8 ==> true

   jshell> Account c = new Account("100000001", new Customer("An"));
   c ==> vn.io.baohuynh.minibank.account.Account@71423665
   jshell> a == c
   $10 ==> false
   jshell> a.equals(c)
   $11 ==> false
   ```
3. Tiếp, thử cách truyền tham số:
   ```
   jshell> void tang(int n) { n = n + 1; }
   jshell> int so = 5;
   so ==> 5
   jshell> tang(so);
   jshell> so
   so ==> 5

   jshell> void napThem(Account x) { x.deposit(new BigDecimal("100000")); }
   jshell> napThem(a);
   jshell> a.getBalance()
   $18 ==> 600000

   jshell> void doiTaiKhoan(Account x) { x = new Account("100000009", new Customer("Bình")); x.deposit(new BigDecimal("999000")); }
   jshell> doiTaiKhoan(a);
   jshell> a.getBalance()
   $21 ==> 600000
   ```
4. Gõ `/exit` để thoát.

Các số `@21213b92` trên máy anh sẽ khác, nhưng `a` và `b` luôn in ra cùng một số. Để gọn, em bỏ các dòng `|  created method ...` mà jshell in ra sau khi khai báo hàm.

**Giải thích:**

| Dòng | Kết quả | Vì sao |
|---|---|---|
| `a.getBalance()` sau khi nạp qua `b` | `500000` | `a`, `b` cùng trỏ một object (B.2) |
| `a == c` | `false` | `c` là object thứ hai, dù dữ liệu giống `a` |
| `a.equals(c)` | `false` | `Account` không viết `equals`, nên `equals` là `==` (B.4). Đây là ý muốn: tài khoản là thực thể (B.7) |
| `so` sau `tang(so)` | `5` | Hàm nhận bản sao của số 5 (B.3) |
| Sau `napThem(a)` | `600000` | Hàm nhận bản sao đường dẫn, rồi gọi `deposit` trên chính object đó |
| Sau `doiTaiKhoan(a)` | vẫn `600000` | Hàm gán bản sao đường dẫn sang object mới. `a` bên ngoài vẫn trỏ object cũ. Object mới bị bỏ, GC sẽ dọn |

## C.3. Thí nghiệm: String, Stack, khóa của HashMap

Mở `jshell` (không cần `--class-path`):
```powershell
jshell
```
Để gọn, em bỏ các dòng jshell in lại biến vừa khai báo (như `a1 ==> "n"`). Các số `$8`, `$10`... là tên jshell tự đặt cho kết quả, máy anh có thể khác, không quan trọng.


### 3.1. String bất biến và String pool

```
jshell> String s = "minibank";
s ==> "minibank"
jshell> s.toUpperCase()
$2 ==> "MINIBANK"
jshell> s
s ==> "minibank"
jshell> s = s.toUpperCase();
s ==> "MINIBANK"

jshell> String a1 = "n";
jshell> String a2 = "n";
jshell> a1 == a2
$8 ==> true
jshell> String a3 = new String("n");
jshell> a1 == a3
$10 ==> false
jshell> a1.equals(a3)
$11 ==> true
jshell> a3.intern() == a1
$12 ==> true
```
`intern()` trả về bản trong String pool của chuỗi đó, nên lại bằng `a1`.

### 3.2. Chuỗi tạo lúc chạy

```
jshell> String typed = new java.util.Scanner("n").next();
typed ==> "n"
jshell> typed == "n"
$14 ==> false
jshell> typed.equals("n")
$15 ==> true

jshell> String x = "mini" + "bank";
jshell> x == "minibank"
$18 ==> true
jshell> String part = "mini";
jshell> String y = part + "bank";
jshell> y == "minibank"
$21 ==> false
jshell> y.equals("minibank")
$22 ==> true
```
`new java.util.Scanner("n").next()` giả lập việc đọc chữ `n` từ bàn phím như `Main` làm. Chuỗi đọc được bằng `"n"` về giá trị nhưng là object khác: `==` ra `false`. Nếu `Main` so lựa chọn menu bằng `==`, menu sẽ không bao giờ chạy.

### 3.3. So chuỗi với `null`

```
jshell> String missing = null;
jshell> "n".equals(missing)
$24 ==> false
jshell> missing.equals("n")
|  Exception java.lang.NullPointerException: Cannot invoke "String.equals(Object)" because "REPL.$JShell$33.missing" is null
```

### 3.4. `hashCode` của String và của Object

```
jshell> "100000001".hashCode()
$26 ==> 455104306
jshell> "100000001".hashCode()
$27 ==> 455104306
jshell> new Object().hashCode()
$28 ==> 242355057
jshell> new Object().hashCode()
$29 ==> 1226622409
```
`String` tính `hashCode` từ nội dung, nên `"100000001"` luôn ra `455104306`, trên mọi máy. `Object` thì mỗi object một số, mỗi lần chạy một khác.

### 3.5. `StringBuilder`

```
jshell> StringBuilder sb = new StringBuilder();
jshell> for (int i = 1; i <= 3; i++) { sb.append("1000000").append(i).append(i < 3 ? ", " : ""); }
jshell> sb.toString()
$32 ==> "10000001, 10000002, 10000003"
```

### 3.6. Làm tràn Stack

```
jshell> int sau(int n) { return sau(n + 1); }
jshell> sau(1)
|  Exception java.lang.StackOverflowError
|        at sau (#33:1)
|        at sau (#33:1)
|        at sau (#33:1)
...
```
Dòng `at sau` lặp lại hàng trăm lần. Mỗi lần gọi `sau` thêm một khung vào Stack, hàm không bao giờ kết thúc nên Stack đầy (B.1). Gặp `StackOverflowError` khi đi làm thì tìm đệ quy không có điểm dừng, hoặc hai hàm gọi qua lại nhau (hay gặp ở hai `toString` của hai class trỏ nhau).

### 3.7. Sửa khóa khi đã nằm trong `HashMap`

```
jshell> import java.util.*;
jshell> List<String> key = new ArrayList<>(List.of("100000001"));
key ==> [100000001]
jshell> Map<List<String>, String> owners = new HashMap<>();
owners ==> {}
jshell> owners.put(key, "An");
$4 ==> null
jshell> owners.get(key)
$5 ==> "An"
jshell> key.add("x");
$6 ==> true
jshell> owners.get(key)
$7 ==> null
jshell> owners.size()
$8 ==> 1
jshell> owners.containsKey(List.of("100000001"))
$9 ==> false
```
- `put` trả về giá trị cũ của khóa, chưa có nên ra `null`.
- Sau khi `key.add("x")`, `hashCode` của `key` đổi. `get(key)` tìm sai ngăn, ra `null`.
- Map vẫn có 1 phần tử, nhưng tìm bằng khóa mới hay khóa cũ đều không ra: phần tử bị kẹt (B.6).

Thoát `jshell` bằng `/exit`.

## C.4. Nhiệm vụ 1: viết `AccountNumber`

### 4.1. Yêu cầu (đọc từ `AccountNumberTest`)

| Quy tắc | Test |
|---|---|
| Số hợp lệ giữ nguyên dãy số, đọc qua `value()` | `validNumberKeepsItsDigits` |
| Phải **đúng 9 chữ số**. `null`, `""`, khoảng trắng, 8 số, 10 số, có chữ cái, có dấu chấm, có khoảng trắng ở đầu: đều ném `IllegalArgumentException` | `invalidNumberIsRejected` (8 lần) |
| Message đúng từng ký tự: `Số tài khoản phải gồm đúng 9 chữ số: 12345` | `rejectionMessageExplainsTheRule` |
| Hai object cùng dãy số thì `equals` nhau, theo cả hai chiều | `sameDigitsAreEqual` |
| Khác dãy số thì không bằng | `differentDigitsAreNotEqual` |
| Không bằng `null`, không bằng `String` `"100000001"` | `notEqualToNullOrToAString` |
| Bằng nhau thì cùng `hashCode` | `equalNumbersHaveTheSameHashCode` |
| `HashSet` chỉ giữ 1 trong 2 số giống nhau | `hashSetKeepsOnlyOneOfTwoEqualNumbers` |
| `HashMap` tìm được bằng một khóa mới cùng dãy số | `hashMapFindsValueByAnEqualKey` |
| `toString()` trả về đúng dãy số | `toStringIsJustTheDigits` |

### 4.2. Các bước: làm từng bước, chạy test sau mỗi bước

Chạy riêng class test này cho nhanh:
```powershell
.\mvnw.cmd test "-Dtest=AccountNumberTest"
```

**Bước 1: chỉ viết `equals`.** Viết theo mẫu ở B.6, nhớ `@Override` và tham số kiểu `Object`. Chạy test. Kết quả thật:
```
[ERROR]   AccountNumberTest.equalNumbersHaveTheSameHashCode:76 expected: <379645464> but was: <1030684756>
[ERROR]   AccountNumberTest.hashMapFindsValueByAnEqualKey:94 expected: <Nguyễn Văn An> but was: <null>
[ERROR]   AccountNumberTest.hashSetKeepsOnlyOneOfTwoEqualNumbers:85 expected: <1> but was: <2>
[ERROR]   AccountNumberTest.rejectionMessageExplainsTheRule:42 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
[ERROR]   AccountNumberTest.toStringIsJustTheDigits:99 expected: <100000001> but was: <vn.io.baohuynh.minibank.account.AccountNumber@25fb8912>
... (cộng 8 dòng invalidNumberIsRejected)
Tests run: 17, Failures: 13
```
`sameDigitsAreEqual` đã xanh. **Nhưng `HashSet` vẫn giữ 2 phần tử và `HashMap` vẫn trả `null`**, dù `equals` đã đúng. Đây là bằng chứng cho B.6: thiếu `hashCode` thì `HashMap` tìm sai ngăn, không bao giờ gọi tới `equals`. Dừng lại, tự giải thích bằng lời trước khi sang bước 2.

**Bước 2: viết `hashCode`.** Chạy test: 3 test về hash chuyển xanh.

**Bước 3: viết `toString`.** Chạy test: `toStringIsJustTheDigits` xanh.

**Bước 4: kiểm tra đầu vào trong constructor.** Chạy test: 17/17 xanh.

### 4.3. Gợi ý (mở dần, chỉ khi bí)

- **Gợi ý 1:** `hashCode` chỉ cần một dòng, dùng lại `hashCode` của `String`.
- **Gợi ý 2:** `toString` trả về thẳng `value`. Nhớ `@Override`.
- **Gợi ý 3:** "đúng 9 chữ số" viết bằng biểu thức chính quy: `value.matches("\\d{9}")`. `\d` là một chữ số, `{9}` là đúng 9 lần. `matches` so **cả chuỗi**, nên có khoảng trắng ở đầu cũng sai. Trong chuỗi Java phải viết `\\d` (hai dấu gạch), vì `\` một mình là ký tự thoát.
- **Gợi ý 4:** kiểm tra `value == null` **trước** khi gọi `value.matches(...)`, nếu không sẽ ra `NullPointerException` thay vì `IllegalArgumentException`.
- **Gợi ý 5:** message ghép thêm giá trị sai ở cuối: `"Số tài khoản phải gồm đúng 9 chữ số: " + value`.

<details>
<summary>Đáp án nhiệm vụ 1 (chỉ mở khi đã thử quá 45 phút mà vẫn bí)</summary>

```java
package vn.io.baohuynh.minibank.account;

/**
 * Số tài khoản: đúng 9 chữ số, ví dụ 100000001.
 * Hai object có cùng dãy số là cùng một số tài khoản.
 */
public final class AccountNumber {

    private final String value;

    public AccountNumber(String value) {
        if (value == null || !value.matches("\\d{9}")) {
            throw new IllegalArgumentException("Số tài khoản phải gồm đúng 9 chữ số: " + value);
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AccountNumber that)) {
            return false;
        }
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
```
Class có `final` để không ai kế thừa rồi làm hỏng `equals` (lớp con thêm field mới thì phá tính đối xứng).
</details>

## C.5. Nhiệm vụ 2: chuyển sang `record`

**Làm gì:** viết lại `AccountNumber` thành `record`. Đây là bước **refactor** trong TDD ([Bài 2, B.9](bai-02-class-object-dong-goi-va-test.md#b9-tdd-đỏ-xanh-refactor)): đổi cách viết, test phải vẫn xanh, không sửa dòng test nào.

**Cách làm:**
1. Đổi `public final class AccountNumber {` thành `public record AccountNumber(String value) {`.
2. Xóa field, constructor thường, hàm `value()`, `equals`, `hashCode`: record tự sinh hết.
3. Chuyển phần kiểm tra đầu vào vào **constructor rút gọn** (B.8).
4. **Tạm thời xóa luôn `toString`**, chạy test, đọc kết quả. Kết quả thật:
   ```
   [ERROR]   AccountNumberTest.toStringIsJustTheDigits:99 expected: <100000001> but was: <AccountNumber[value=100000001]>
   [ERROR] Tests run: 50, Failures: 1, Errors: 0, Skipped: 0
   ```
   `toString` tự sinh của record có dạng `TênRecord[field=giá trị]`. Test muốn chỉ có dãy số.
5. Viết lại `toString` trả về `value`. Chạy lại: 50/50 xanh.

So số dòng trước và sau: bản class trong đáp án là 42 dòng, bản record là 22 dòng.

<details>
<summary>Đáp án nhiệm vụ 2</summary>

```java
package vn.io.baohuynh.minibank.account;

/**
 * Số tài khoản: đúng 9 chữ số, ví dụ 100000001.
 * Hai object có cùng dãy số là cùng một số tài khoản.
 * record tự sinh constructor, value(), equals, hashCode và toString.
 */
public record AccountNumber(String value) {

    // Constructor rút gọn: chạy trước khi record tự gán this.value = value.
    public AccountNumber {
        if (value == null || !value.matches("\\d{9}")) {
            throw new IllegalArgumentException("Số tài khoản phải gồm đúng 9 chữ số: " + value);
        }
    }

    // toString tự sinh của record là "AccountNumber[value=100000001]", nên viết lại.
    @Override
    public String toString() {
        return value;
    }
}
```
</details>

## C.6. Nhiệm vụ 3: `Account` dùng `AccountNumber`

**Vì sao:** `Account` đang giữ số tài khoản là `String` và tự kiểm tra "không được trống". Kiểm tra này yếu (chuỗi `"abc"` vẫn lọt) và nằm sai chỗ. Đưa quy tắc về `AccountNumber` thì mọi nơi dùng số tài khoản đều được bảo vệ, và `Account` gọn hơn.

### 6.1. Sửa `Account`

1. Field: `private final String accountNumber;` thành `private final AccountNumber accountNumber;`.
2. Constructor nhận `AccountNumber accountNumber`. Bỏ khối `if (accountNumber == null || accountNumber.isBlank())`, thay bằng:
   ```java
   this.accountNumber = Objects.requireNonNull(accountNumber, "Chưa có số tài khoản");
   ```
3. `getAccountNumber()` trả về `AccountNumber`.
4. **Không cần sửa** message `"Tài khoản " + accountNumber + " đang bị khóa"`: ghép chuỗi với object thì Java tự gọi `toString()`. Nhờ `toString` trả về dãy số, message vẫn như cũ.

`AccountNumber` nằm cùng package `account` với `Account`, nên `Account` không cần `import`.

### 6.2. Để `javac` chỉ chỗ sửa

```powershell
.\mvnw.cmd test-compile
```
Lỗi thật, lần 1 (dừng ở code chính):
```
Main.java:[64,31] incompatible types: java.lang.String cannot be converted to vn.io.baohuynh.minibank.account.AccountNumber
```
Sửa `Main`:
- Thêm `import vn.io.baohuynh.minibank.account.AccountNumber;`.
- Dòng 64: `account = new Account(new AccountNumber("100000001"), customer);`.

Biên dịch lại. Lỗi thật, lần 2 (sang code test):
```
AccountDailyLimitTest.java:[26,31] incompatible types: java.lang.String cannot be converted to vn.io.baohuynh.minibank.account.AccountNumber
AccountDailyLimitTest.java:[83,44] incompatible types: java.lang.String cannot be converted to vn.io.baohuynh.minibank.account.AccountNumber
AccountLockTest.java:[26,31] incompatible types: java.lang.String cannot be converted to vn.io.baohuynh.minibank.account.AccountNumber
AccountTest.java:[21,31] incompatible types: java.lang.String cannot be converted to vn.io.baohuynh.minibank.account.AccountNumber
```
Sửa 4 chỗ: `new Account("100000001", ...)` thành `new Account(new AccountNumber("100000001"), ...)` (chỗ `[83,44]` là số `100000002`). Các file test cùng package `account`, không cần `import`.

Mẹo VS Code: bấm `Ctrl + Shift + H` để tìm và thay trong nhiều file cùng lúc, nhưng phải **xem lại từng chỗ** trước khi thay.

### 6.3. Chạy toàn bộ

```powershell
.\mvnw.cmd test
```
Phải ra:
```
[INFO] Tests run: 50, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Thử một lần cho nhớ:** xóa `toString` trong record, chạy lại. Kết quả thật, có thêm một test của Bài 2 đỏ:
```
[ERROR]   AccountLockTest.depositIntoLockedAccountIsRejectedAndBalanceUnchanged:57 expected: <Tài khoản 100000001 đang bị khóa> but was: <Tài khoản AccountNumber[value=100000001] đang bị khóa>
[ERROR]   AccountNumberTest.toStringIsJustTheDigits:99 expected: <100000001> but was: <AccountNumber[value=100000001]>
[ERROR] Tests run: 50, Failures: 2, Errors: 0, Skipped: 0
```
Test cũ bảo vệ message mà khách hàng nhìn thấy. Viết lại `toString` cho xanh.

<details>
<summary>Đáp án nhiệm vụ 3: phần thay đổi trong <code>Account</code></summary>

```java
    private final AccountNumber accountNumber;
    ...

    public Account(AccountNumber accountNumber, Customer owner) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "Chưa có số tài khoản");
        this.owner = Objects.requireNonNull(owner, "Tài khoản phải có chủ");
    }
    ...

    public AccountNumber getAccountNumber() {
        return accountNumber;
    }
```
</details>

## C.7. Chạy chương trình

```powershell
.\mvnw.cmd compile
```
```powershell
java -cp target/classes vn.io.baohuynh.minibank.Main
```
Kịch bản: tên `An` → `n` nạp `1.000.000` → `k` khóa → `n` nạp `1.000` → `t`. Các dòng có chữ "Tài khoản" trong kết quả thật:
```
Tài khoản 100000001 | Chủ: An | Số dư: 0 đ
Tài khoản 100000001 | Chủ: An | Số dư: 1.000.000 đ
Tài khoản 100000001 | Chủ: An | Số dư: 1.000.000 đ
Tài khoản đang bị khóa, không nạp, không rút được.
Nhập lựa chọn: Số tiền nạp: Lỗi: Tài khoản 100000001 đang bị khóa
```
Nếu thấy `Tài khoản AccountNumber[value=100000001]` thì record chưa viết lại `toString`.

`printAccount()` trong `Main` ghép `account.getAccountNumber()` vào chuỗi, nên cũng tự gọi `toString()`, không cần sửa.

## C.8. Commit

```powershell
cd D:\giabao\minibank
```
```powershell
git status
```
Phải thấy sửa: `AccountNumber.java`, `Account.java`, `Main.java`, `AccountTest.java`, `AccountLockTest.java`, `AccountDailyLimitTest.java`.
```powershell
git diff
```
Đọc lại: không còn ghi chú "Bài 3, nhiệm vụ 1" trong `AccountNumber`, không còn code cũ để dạng ghi chú.
```powershell
git add core-java
```
```powershell
git commit -m "feat(core-java): bai 3 - AccountNumber la record, Account dung AccountNumber"
```
```powershell
git push
```

---

# Phần D. Tự kiểm tra

## D.1. Checklist output

- [ ] `.\mvnw.cmd test` ra `Tests run: 50, Failures: 0, Errors: 0`.
- [ ] `AccountNumber` là `record`, có kiểm tra đầu vào và `toString`.
- [ ] `Account` không còn kiểm tra `isBlank()` cho số tài khoản.
- [ ] Main in `Tài khoản 100000001`.
- [ ] Đã làm C.2, C.3 và đoán đúng phần lớn kết quả trước khi chạy.
- [ ] Đã thấy tận mắt kết quả của Bước 1 ở C.4 (có `equals`, thiếu `hashCode`).

## D.2. Câu hỏi ôn tập

1. Stack chứa gì, Heap chứa gì? Khi nào gặp `StackOverflowError`? (B.1)
2. `Account b = a;` rồi `b.deposit(...)`. Có mấy tài khoản? Số dư của `a` thế nào? (B.2)
3. Java truyền tham chiếu hay truyền giá trị? Giải thích bằng ví dụ `napThem` và `doiTaiKhoan`. (B.3)
4. `==` khác `equals` thế nào? `equals` mặc định của `Object` làm gì? (B.4)
5. Vì sao `String` bất biến? Nêu ít nhất 2 lý do. (B.5)
6. Vì sao `"n" == "n"` ra `true` mà chuỗi đọc từ bàn phím `== "n"` ra `false`? (B.5)
7. Vì sao ghi đè `equals` thì phải ghi đè `hashCode`? Chuyện gì xảy ra với `HashMap` nếu không làm? (B.6)
8. Viết `equals(AccountNumber other)` thay vì `equals(Object other)` thì sao? (B.6, D.3)
9. Vì sao khóa của `HashMap` nên bất biến? (B.6)
10. `Customer` có nên có `equals` so theo họ tên không? Vì sao? (B.7)
11. `record` tự sinh những gì? Kiểm tra đầu vào đặt ở đâu? (B.8)

<details>
<summary>Đáp án gợi ý</summary>

1. Stack chứa các khung của hàm đang chạy: biến cục bộ, tham số. Heap chứa mọi object tạo bằng `new`. `StackOverflowError` khi gọi hàm lồng nhau quá sâu, thường do đệ quy không có điểm dừng.
2. Một tài khoản. `a` và `b` cùng trỏ một object, nên số dư nhìn qua `a` cũng tăng.
3. Luôn truyền theo giá trị. Với object, giá trị đó là đường dẫn. `napThem` dùng bản sao đường dẫn để gọi `deposit` trên chính object đó, nên bên ngoài thấy số dư tăng. `doiTaiKhoan` gán bản sao đường dẫn sang object mới, biến bên ngoài vẫn trỏ object cũ, nên không thấy gì.
4. `==` với object hỏi có phải cùng một object không. `equals` hỏi có cùng giá trị không, theo cách class định nghĩa. `equals` mặc định của `Object` chính là `==`.
5. An toàn (chuỗi dùng làm tên file, URL, khóa không bị sửa sau khi kiểm tra), dùng chung được trong String pool, đệm được `hashCode`, an toàn đa luồng.
6. Literal `"n"` nằm trong String pool, hai chỗ viết `"n"` dùng chung một object. Chuỗi đọc từ bàn phím được tạo lúc chạy, là object mới, nên `==` ra `false` dù nội dung giống nhau.
7. Vì hợp đồng: bằng nhau thì phải cùng `hashCode`. `HashMap` dùng `hashCode` để chọn ngăn trước, rồi mới dùng `equals`. Không ghi đè `hashCode` thì hai khóa bằng nhau rơi vào hai ngăn khác nhau: `get` ra `null`, `HashSet` giữ cả hai.
8. Đó là nạp chồng, không phải ghi đè. `HashMap`, `HashSet`, `assertEquals` gọi `equals(Object)`, vẫn là bản mặc định `==`. Nếu có `@Override`, `javac` báo lỗi ngay. Không có `@Override` thì biên dịch được nhưng chạy sai.
9. Sửa khóa thì `hashCode` đổi, `HashMap` tìm sai ngăn, phần tử bị kẹt trong map: vẫn chiếm chỗ nhưng không lấy ra được.
10. Không. Hai người khác nhau có thể trùng họ tên. `Customer` là thực thể, nếu cần so thì so theo mã định danh như số CCCD hoặc mã khách hàng.
11. Field `private final`, constructor, hàm đọc `value()`, `equals`, `hashCode`, `toString`. Kiểm tra đầu vào đặt trong constructor rút gọn.
</details>

## D.3. Lỗi hay gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `HashSet` vẫn giữ 2 phần tử, `HashMap` trả `null`, dù `sameDigitsAreEqual` đã xanh | Có `equals` nhưng thiếu `hashCode` (C.4, bước 1) |
| `method does not override or implement a method from a supertype` | Viết `equals(AccountNumber other)`. Đổi tham số thành `Object` |
| Không có `@Override`, biên dịch được nhưng `sameDigitsAreEqual`, `hashSet...`, `hashMap...` đỏ | Cũng là viết `equals(AccountNumber other)`: nạp chồng chứ không ghi đè. Kết quả thật: `expected: ...AccountNumber@74751b3<100000001> but was: ...AccountNumber@741a8937<100000001>`, `HashSet` vẫn ra `2` |
| `illegal escape character` khi biên dịch | Viết `"\d{9}"`. Trong chuỗi Java phải viết `"\\d{9}"` |
| `invalidNumberIsRejected` đỏ với giá trị `null`, lỗi là `NullPointerException` | Gọi `value.matches(...)` trước khi kiểm tra `value == null` |
| `expected: <100000001> but was: <AccountNumber[value=100000001]>` | Record chưa viết lại `toString` |
| Message khóa tài khoản thành `Tài khoản AccountNumber[value=...]` | Cùng nguyên nhân trên |
| `incompatible types: java.lang.String cannot be converted to ...AccountNumber` | Chỗ gọi `new Account("...")` chưa bọc `new AccountNumber(...)` (C.6) |
| `missing.equals("n")` ném `NullPointerException` | Viết `"n".equals(missing)` hoặc `Objects.equals(missing, "n")` |
| Menu không chạy dù gõ đúng chữ | So chuỗi bằng `==`. Dùng `equals` hoặc `switch` |

---

# Phần E. Nộp bài

1. Commit và push theo C.8.
2. Đánh dấu `[x]` cho Bài 3 trong [tiến độ](../../tien-do.md), thêm một dòng nhật ký. `git diff` đọc lại rồi commit.
3. Báo em để em chạy lại bài và hỏi thêm 2-3 câu.

---

# Phụ lục 1. Bảng lệnh tra nhanh

### Maven và jshell

| Lệnh | Làm gì |
|---|---|
| `.\mvnw.cmd test "-Dtest=AccountNumberTest"` | Chỉ chạy một class test |
| `.\mvnw.cmd test-compile` | Chỉ biên dịch, xem lỗi biên dịch |
| `jshell --class-path target/classes` | Mở jshell dùng được class của MiniBank (chạy `compile` trước) |
| `/exit` | Thoát jshell |

### So sánh

| Viết | Nghĩa |
|---|---|
| `a == b` | Cùng một object (với object), cùng giá trị (với kiểu nguyên thủy) |
| `a.equals(b)` | Cùng giá trị, theo cách class định nghĩa |
| `"literal".equals(x)` | So chuỗi, an toàn khi `x` là `null` |
| `Objects.equals(a, b)` | So giá trị, an toàn khi cả hai có thể `null` |
| `Objects.hash(f1, f2)` | Tính `hashCode` từ nhiều field |

### Mẫu `equals`/`hashCode`

```java
@Override
public boolean equals(Object other) {
    if (this == other) return true;
    if (!(other instanceof TenClass that)) return false;
    return field1.equals(that.field1) && field2 == that.field2;
}

@Override
public int hashCode() {
    return Objects.hash(field1, field2);
}
```
Hoặc dùng `record` và không phải viết gì.

### JUnit

| Thứ | Dùng để |
|---|---|
| `@ParameterizedTest` | Test chạy nhiều lần với nhiều đầu vào |
| `@ValueSource(strings = {...})` | Danh sách đầu vào |
| `@NullAndEmptySource` | Thêm `null` và `""` |
| `assertSame` / `assertNotSame` | So `==` |
| `assertNotEquals` | `equals` ra `false` |

---

# Phụ lục 2. Thuật ngữ

| Thuật ngữ | Nghĩa | Xem mục |
|---|---|---|
| Stack | Vùng nhớ chứa khung của các hàm đang chạy | B.1 |
| Heap | Vùng nhớ chứa object | B.1 |
| Garbage Collector (GC) | Bộ thu gom rác, dọn object không còn ai trỏ tới | B.1 |
| `StackOverflowError` | Lỗi khi Stack đầy | B.1, C.3 |
| Tham chiếu (reference) | Đường dẫn tới object trên Heap | B.2 |
| Bí danh (alias) | Hai biến cùng trỏ một object | B.2 |
| Truyền theo giá trị (pass by value) | Hàm nhận bản sao giá trị của biến | B.3 |
| Đồng nhất (identity) | Cùng một object, so bằng `==` | B.4 |
| Bằng nhau (equality) | Cùng giá trị, so bằng `equals` | B.4 |
| Literal | Giá trị viết thẳng trong code, như `"n"` | B.5 |
| String pool | Vùng JVM dùng chung các literal chuỗi | B.5 |
| `StringBuilder` | Chuỗi sửa được, để ghép nhiều lần | B.5 |
| `hashCode` | Số nguyên đại diện, dùng để chọn ngăn trong `HashMap` | B.6 |
| Ngăn (bucket) | Một ô trong `HashMap` | B.6 |
| Ghi đè (override) | Lớp con viết lại hàm của lớp cha, cùng chữ ký | B.6 |
| Đối tượng giá trị (value object) | Nhận diện theo giá trị, bất biến | B.7 |
| Thực thể (entity) | Nhận diện theo mã định danh, trạng thái đổi theo thời gian | B.7 |
| `record` | Class giá trị bất biến, tự sinh `equals`, `hashCode`, `toString` | B.8 |
| Constructor rút gọn (compact constructor) | Constructor của record, không có danh sách tham số | B.8 |
| Test có tham số (parameterized test) | Một hàm test chạy với nhiều đầu vào | B.9 |
