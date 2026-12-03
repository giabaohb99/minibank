# Bài 2: Class, object, đóng gói và test đầu tiên

| | |
|---|---|
| **Giai đoạn** | GĐ1: Java thuần ([giáo án](../gd1-java-thuan.md)) |
| **Bài trước** | [Bài 1: Biến, kiểu dữ liệu và tiền](bai-01-bien-kieu-du-lieu-va-tien.md) |
| **Bài sau** | Bài 3: Bộ nhớ, tham chiếu, String, equals/hashCode |
| **Cách học** | Đọc Phần A → đọc hết Phần B (lý thuyết) → làm Phần C (thực hành) → tự kiểm tra ở Phần D → nộp bài ở Phần E |
| **Câu hỏi trung tâm** | Làm sao để một tài khoản **không bao giờ** rơi vào trạng thái sai, dù ai gọi nó, gọi thế nào? |

> **Bài này khác Bài 0, Bài 1:** mình không viết code từ đầu, mà **đọc hiểu code MiniBank đang có rồi thêm tính năng**. Đây đúng là việc hằng ngày khi đi làm: nhận một codebase, đọc, rồi thêm tính năng mà không làm hỏng cái cũ. Em đã viết sẵn **test đỏ** mô tả tính năng mới. Anh viết code cho test chuyển xanh.

## Mục lục

- [Phần A. Trước khi học](#phần-a-trước-khi-học)
  - [A.1. Điều kiện đầu vào](#a1-điều-kiện-đầu-vào)
  - [A.2. Output sau bài học](#a2-output-sau-bài-học)
  - [A.3. Bản đồ bài học](#a3-bản-đồ-bài-học)
- [Phần B. Lý thuyết](#phần-b-lý-thuyết)
  - [B.1. Class và object](#b1-class-và-object)
  - [B.2. Field, constructor, `this`](#b2-field-constructor-this)
  - [B.3. Phạm vi truy cập](#b3-phạm-vi-truy-cập)
  - [B.4. Đóng gói và bất biến của đối tượng](#b4-đóng-gói-và-bất-biến-của-đối-tượng)
  - [B.5. `final` và `static`](#b5-final-và-static)
  - [B.6. Nạp chồng hàm (overloading)](#b6-nạp-chồng-hàm-overloading)
  - [B.7. `IllegalArgumentException` và `IllegalStateException`](#b7-illegalargumentexception-và-illegalstateexception)
  - [B.8. JUnit 5](#b8-junit-5)
  - [B.9. TDD: đỏ, xanh, refactor](#b9-tdd-đỏ-xanh-refactor)
  - [B.10. Đổi chữ ký hàm với sự trợ giúp của trình biên dịch](#b10-đổi-chữ-ký-hàm-với-sự-trợ-giúp-của-trình-biên-dịch)
- [Phần C. Thực hành](#phần-c-thực-hành)
  - [C.1. Lấy code và chạy test](#c1-lấy-code-và-chạy-test)
  - [C.2. Đọc hiểu code đang có](#c2-đọc-hiểu-code-đang-có)
  - [C.3. Thử phá đóng gói](#c3-thử-phá-đóng-gói)
  - [C.4. Nhiệm vụ 1: khóa tài khoản](#c4-nhiệm-vụ-1-khóa-tài-khoản)
  - [C.5. Nhiệm vụ 2: hạn mức rút trong ngày](#c5-nhiệm-vụ-2-hạn-mức-rút-trong-ngày)
  - [C.6. Nhiệm vụ 3: bỏ hàm rút tiền cũ](#c6-nhiệm-vụ-3-bỏ-hàm-rút-tiền-cũ)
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
| Constructor mặc định | Biết `javac` tự thêm constructor khi class không có | [Bài 0, B.5](bai-00-java-chay-nhu-the-nao.md#b5-bytecode-và-constructor-mặc-định) |
| Package, import | Biết class ở package khác phải `import` | [Bài 0, B.6](bai-00-java-chay-nhu-the-nao.md#b6-package-và-thư-mục) |
| `BigDecimal` | Tạo từ chuỗi, bất biến, so sánh bằng `compareTo` | [Bài 1, B.6](bai-01-bien-kieu-du-lieu-va-tien.md#b6-bigdecimal) |
| Kiểu tham chiếu, `null` | Biết biến đối tượng có thể là `null` | [Bài 1, B.3](bai-01-bien-kieu-du-lieu-va-tien.md#b3-kiểu-tham-chiếu-và-null) |
| `throw`, `try`/`catch` | Biết `throw` thoát hàm ngay, lỗi đi ngược lên tới chỗ có `catch` | Đã giải thích ở buổi chữa bài 03/12/2026. Bài 4 học kỹ |
| Code MiniBank hiện tại | Đã đọc qua `Account`, `Money`, `InterestCalculator`, `Main` | Commit `d50ade9` |

### Công cụ cần có

Không cần cài thêm. JUnit 5 đã khai báo sẵn trong `core-java/pom.xml` từ Bài 0.

| Công cụ | Kiểm tra | Kết quả đúng |
|---|---|---|
| JDK 21 | `java -version` | Có chữ `21` |
| VS Code, Extension Pack for Java | Mở `core-java`, đợi **Java: Ready** | Biểu tượng bình thí nghiệm (**Testing**) có ở thanh bên trái |

## A.2. Output sau bài học

### Kiến thức: học xong, anh giải thích được

1. Class khác object thế nào. Mỗi object có dữ liệu riêng ra sao (B.1).
2. Constructor dùng để làm gì, ngoài việc gán giá trị (B.2).
3. 4 mức truy cập `public`, `protected`, mặc định, `private` (B.3).
4. **Đóng gói là gì, chỉ ra được chỗ đóng gói trong `Account`** (B.4).
5. `final` và `static` khác nhau thế nào (B.5).
6. Nạp chồng hàm (overloading) là gì (B.6).
7. Khi nào ném `IllegalArgumentException`, khi nào ném `IllegalStateException` (B.7).
8. Cấu trúc một test JUnit 5, và Failure khác Error thế nào (B.8).
9. Vòng lặp TDD: đỏ, xanh, refactor (B.9).

### Kỹ năng: học xong, anh làm được

1. Đọc hiểu một class có sẵn qua test của nó.
2. Thêm trạng thái mới vào một đối tượng mà không phá quy tắc cũ.
3. Chạy test bằng Maven và bằng VS Code, đọc báo cáo test đỏ.
4. Đổi chữ ký một hàm, để trình biên dịch chỉ ra mọi chỗ cần sửa.

### Sản phẩm cần nộp

| # | Output | Kiểm bằng cách nào |
|---|---|---|
| 1 | `Account` có khóa tài khoản: `lock()`, `unlock()`, `isLocked()` | 7 test trong `AccountLockTest` xanh |
| 2 | `Account` có hạn mức rút 20.000.000 đ/ngày: `withdraw(BigDecimal, LocalDate)` | 7 test trong `AccountDailyLimitTest` xanh |
| 3 | Đã bỏ `withdraw(BigDecimal)` cũ, sửa `Main` và `AccountTest` | `.\mvnw.cmd test` báo **`Tests run: 33, Failures: 0, Errors: 0`** |
| 4 | `Main` có menu khóa/mở khóa | Chạy được kịch bản ở C.7 |
| 5 | Đã làm thí nghiệm ở C.3 | Nói được vì sao `account.balance = ...` không biên dịch được |
| 6 | Commit lên GitHub, cập nhật [tiến độ](../../tien-do.md) | Thấy trên https://github.com/giabaohb99/minibank |
| 7 | Trả lời câu hỏi ôn tập ở D.2 | Tự nói thành tiếng, không mở đáp án |

## A.3. Bản đồ bài học

| # | Kiến thức | Nói gọn | Lý thuyết | Thực hành |
|---|---|---|---|---|
| 1 | Class, object | Class là bản thiết kế, object là vật thật tạo bằng `new` | B.1 | C.2 |
| 2 | Constructor | Tạo object và chặn object sai ngay từ lúc sinh ra | B.2 | C.2, C.3 |
| 3 | Phạm vi truy cập | `private` thì chỉ class đó thấy | B.3 | C.3 |
| 4 | Đóng gói | Dữ liệu `private`, chỉ đổi được qua hàm có kiểm tra | B.4 | C.4, C.5 |
| 5 | `final`, `static` | `final` không gán lại được. `static` thuộc về class, dùng chung | B.5 | C.3, C.5 |
| 6 | Overloading | Cùng tên hàm, khác tham số | B.6 | C.5, C.6 |
| 7 | Hai loại lỗi | Đầu vào sai thì `IllegalArgument`, trạng thái không cho phép thì `IllegalState` | B.7 | C.4, C.5 |
| 8 | JUnit 5 | `@Test`, `@BeforeEach`, `assertEquals`, `assertThrows` | B.8 | C.1, C.4, C.5 |
| 9 | TDD | Test đỏ trước, code cho xanh, rồi dọn code | B.9 | C.4, C.5 |
| 10 | Đổi chữ ký hàm | Xóa hàm cũ, `javac` liệt kê mọi chỗ gọi | B.10 | C.6 |

---

# Phần B. Lý thuyết

> Đọc hết phần này trước khi sang Phần C. Mỗi mục kết thúc bằng một dòng **Tóm lại**.

## B.1. Class và object

- **Class** là bản thiết kế: nói rõ một tài khoản **có gì** (số tài khoản, chủ, số dư) và **làm được gì** (nạp, rút).
- **Object** (đối tượng) là một tài khoản cụ thể, tạo ra từ bản thiết kế bằng `new`.

```java
Account a = new Account("100000001", new Customer("Nguyễn Văn An"));
Account b = new Account("100000002", new Customer("Trần Thị Bình"));
a.deposit(new BigDecimal("1000000"));
// a có 1.000.000 đ, b vẫn 0 đ. Mỗi object giữ dữ liệu riêng.
```

So sánh cú pháp:

| | Python | PHP | Java |
|---|---|---|---|
| Khai báo class | `class Account:` | `class Account {` | `public class Account {` |
| Thuộc tính | gán trong `__init__`: `self.balance = 0` | `private $balance = 0;` | `private BigDecimal balance = BigDecimal.ZERO;` |
| Constructor | `def __init__(self, number):` | `public function __construct($number)` | `public Account(String number)` |
| Tạo object | `Account("1")` | `new Account("1")` | `new Account("1")` |
| Gọi hàm | `a.deposit(100)` | `$a->deposit(100)` | `a.deposit(...)` |
| Chỉ chính object | `self` | `$this` | `this` |

Khác biệt lớn nhất: Java **khai báo trước toàn bộ field cùng kiểu của chúng** ở đầu class. Python thì thêm thuộc tính lúc nào cũng được.

**Tóm lại:** class là bản thiết kế, object là vật thật tạo bằng `new`, mỗi object có dữ liệu riêng.

## B.2. Field, constructor, `this`

```java
public class Account {
    private final String accountNumber;        // field
    private BigDecimal balance = BigDecimal.ZERO;   // field có giá trị ban đầu

    public Account(String accountNumber, Customer owner) {   // constructor
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Số tài khoản không được để trống");
        }
        this.accountNumber = accountNumber;
        ...
    }
}
```

- **Field** (thuộc tính) là dữ liệu mỗi object giữ.
- **Constructor** trùng tên class, không có kiểu trả về, chạy đúng một lần khi `new`.
- **`this.accountNumber = accountNumber`**: tham số và field trùng tên. `this.` chỉ field của object, còn chữ không có `this.` là tham số. Giống `self.x = x` của Python.
- Class **đã có** constructor tự viết thì `javac` **không** sinh constructor mặc định nữa ([Bài 0, B.5](bai-00-java-chay-nhu-the-nao.md#b5-bytecode-và-constructor-mặc-định)). Vì vậy `new Account()` không biên dịch được (thí nghiệm ở C.3).

### Việc quan trọng nhất của constructor: chặn object sai từ lúc sinh ra

Constructor của `Account` kiểm tra số tài khoản và chủ tài khoản **trước khi** gán. Sai thì ném lỗi, object **không được tạo ra**. Nhờ vậy, mọi `Account` tồn tại trong chương trình đều chắc chắn có số tài khoản và có chủ. Các hàm khác không cần kiểm tra lại.

So với cách hay làm trong PHP: tạo object rỗng `new Account()`, rồi gọi `setNumber()`, `setOwner()`. Giữa hai bước đó, object tồn tại ở trạng thái **thiếu dữ liệu**, và nếu quên một setter thì không ai báo.

**Tóm lại:** constructor không chỉ gán giá trị, mà còn là cửa kiểm tra: object sai thì không được sinh ra.

## B.3. Phạm vi truy cập

| Từ khóa | Ai dùng được | Ví dụ trong MiniBank |
|---|---|---|
| `public` | Mọi nơi | `deposit`, `getBalance`, class `Account` |
| `protected` | Cùng package, và class con | Chưa dùng, gặp ở Bài 6 |
| *(không ghi gì)*, gọi là package-private | Chỉ class cùng package | `Main.run()`, các class test như `class AccountTest` |
| `private` | Chỉ chính class đó | Field `balance`, hàm `requireNotLocked()`, constructor của `Money` |

Python không có `private` thật, chỉ có quy ước đặt tên `_balance`, và ai cũng vẫn sửa được. PHP thì có đủ `public`/`protected`/`private` giống Java.

**Quy tắc mặc định:** field luôn để `private`. Hàm thì chỉ để `public` những gì bên ngoài thật sự cần gọi.

**Tóm lại:** `private` chỉ class đó thấy, `public` ai cũng thấy. Field luôn để `private`.

## B.4. Đóng gói và bất biến của đối tượng

### Bất biến (invariant)

**Bất biến** là những điều **luôn đúng** với một object, từ lúc tạo ra đến lúc bỏ đi. Với `Account`:

1. Luôn có số tài khoản và có chủ.
2. Số dư không bao giờ âm.
3. Số dư không có phần lẻ dưới 1 đồng.
4. *(Thêm ở bài này)* Tài khoản đang khóa thì số dư không đổi.
5. *(Thêm ở bài này)* Tổng rút trong một ngày không vượt 20.000.000 đ.

### Đóng gói (encapsulation)

**Đóng gói** là cách giữ cho các bất biến luôn đúng:
- Dữ liệu để `private`, bên ngoài không sửa thẳng được.
- Chỉ đổi dữ liệu qua **hàm công khai có kiểm tra**: `deposit`, `withdraw`, `lock`...
- **Không có setter** kiểu `setBalance()`. Nếu có, ai cũng đặt số dư thành bao nhiêu cũng được, và mọi kiểm tra trong `deposit`/`withdraw` thành vô nghĩa.

Trong `Account`, cách **duy nhất** để số dư thay đổi là đi qua `deposit` hoặc `withdraw`. Hai hàm này luôn kiểm tra trước, đổi sau.

### "Kiểm tra hết, rồi mới đổi"

```java
public void withdraw(...) {
    // 1. Kiểm tra mọi điều kiện. Sai thì ném lỗi, chưa có gì bị đổi.
    // 2. Tất cả đều qua, mới đổi trạng thái.
}
```
Nếu đổi số dư trước rồi mới kiểm tra hạn mức, khi hạn mức báo lỗi thì tiền **đã bị trừ**. Object rơi vào trạng thái sai. Test `rejectedWithdrawalOverLimitDoesNotCount` ở C.5 bắt đúng lỗi này.

### Model "giàu" và model "nghèo"

| | Model nghèo (anemic) | Model giàu (rich) |
|---|---|---|
| Class dữ liệu | Chỉ có field, getter, setter | Có field, và có hàm nghiệp vụ tự kiểm tra |
| Quy tắc nghiệp vụ | Nằm ở service bên ngoài | Nằm ngay trong class |
| Rủi ro | Chỗ nào quên gọi service, gọi thẳng `setBalance` là vỡ quy tắc | Không thể vượt qua quy tắc |
| Hay gặp ở | Nhiều project PHP, Spring kiểu cũ | Thiết kế hướng nghiệp vụ (DDD) |

Code cũ của anh ở Bài 1 nằm giữa hai kiểu này: có hàm nghiệp vụ, nhưng in thẳng ra màn hình và bỏ lọt nhánh lỗi. `Account` hiện tại theo kiểu **giàu**. Sang Spring, quy tắc thuộc về **một** tài khoản (như khóa, hạn mức) vẫn nằm trong `Account`, còn quy tắc liên quan **nhiều** đối tượng (như chuyển tiền giữa 2 tài khoản) sẽ nằm ở service.

### Getter trả về `BigDecimal` có phá đóng gói không?

`getBalance()` trả về chính object `balance`. Vì `BigDecimal` **bất biến** ([Bài 1, B.6](bai-01-bien-kieu-du-lieu-va-tien.md#b6-bigdecimal)), bên ngoài không sửa được nó, nên an toàn. Nếu field là một danh sách có thể sửa (như `List`), trả thẳng ra ngoài sẽ cho phép bên ngoài sửa ruột object. Bài 5 sẽ gặp lại chuyện này.

**Tóm lại:** đóng gói nghĩa là dữ liệu `private`, chỉ đổi qua hàm có kiểm tra, không có setter, kiểm tra hết rồi mới đổi. Mục đích là giữ các bất biến luôn đúng.

## B.5. `final` và `static`

### `final`: gán một lần, không gán lại

```java
private final String accountNumber;   // gán trong constructor, sau đó không đổi được
```
Gán lại ở chỗ khác thì `javac` báo `cannot assign a value to final variable accountNumber` (thí nghiệm ở C.3). Số tài khoản và chủ tài khoản không bao giờ đổi, nên để `final`. Số dư thì thay đổi, nên không `final`.

Chú ý: `final` chỉ khóa **biến**, không khóa **object** bên trong. Một biến `final List` vẫn thêm phần tử được, chỉ là không trỏ sang list khác được.

### `static`: thuộc về class, không thuộc về object

| | Không `static` (thuộc object) | `static` (thuộc class) |
|---|---|---|
| Field | `balance`: mỗi tài khoản một số dư riêng | `DAILY_WITHDRAW_LIMIT`: mọi tài khoản dùng chung một hạn mức |
| Hàm | `account.deposit(...)`: cần một object cụ thể | `Money.parseVnd("1.000")`: gọi thẳng qua tên class |
| Trong hàm dùng được | Field của object (`balance`, `this`) | Chỉ field `static`. Không có `this` |

```java
public static final BigDecimal DAILY_WITHDRAW_LIMIT = new BigDecimal("20000000");
```
`static final` là **hằng số** dùng chung, tên viết `CHỮ_HOA`. `Money` là class chỉ có hàm `static` và có **constructor `private`**, nên không ai tạo được `new Money()`. Đây là cách viết "class tiện ích" trong Java.

**Tóm lại:** `final` là không gán lại được. `static` là thuộc về class, dùng chung cho mọi object. `static final` là hằng số.

## B.6. Nạp chồng hàm (overloading)

Java cho phép **nhiều hàm cùng tên** trong một class, miễn **danh sách tham số khác nhau** (số lượng hoặc kiểu):

```java
public void withdraw(BigDecimal amount) { ... }                   // bản cũ
public void withdraw(BigDecimal amount, LocalDate date) { ... }   // bản mới, có ngày
```
`javac` nhìn vào tham số lúc gọi để chọn đúng hàm. `account.withdraw(x)` gọi bản 1 tham số, `account.withdraw(x, ngay)` gọi bản 2 tham số.

Python và PHP **không có** overloading thật: khai báo trùng tên thì hàm sau đè hàm trước, phải dùng tham số mặc định thay thế.

Chỉ khác **kiểu trả về** thì không tính là nạp chồng, và `javac` báo lỗi.

Bài này dùng overloading để có một giai đoạn chuyển tiếp: bản mới và bản cũ cùng tồn tại, test mới chạy được trên bản mới, rồi ở C.6 mới xóa bản cũ.

**Tóm lại:** cùng tên, khác tham số là nạp chồng. `javac` chọn hàm theo tham số khi gọi.

## B.7. `IllegalArgumentException` và `IllegalStateException`

Cả hai đều là lỗi có sẵn của Java, ý nghĩa khác nhau:

| | `IllegalArgumentException` | `IllegalStateException` |
|---|---|---|
| Nghĩa | **Tham số** truyền vào sai | Tham số đúng, nhưng **trạng thái hiện tại** của object không cho phép |
| Sửa bằng cách | Truyền giá trị khác | Đợi trạng thái thay đổi |
| Ví dụ trong MiniBank | Số tiền âm, có phần lẻ, rút quá số dư | Tài khoản đang khóa, đã hết hạn mức trong ngày |

Ví dụ: rút 1.000.000 đ là một yêu cầu hợp lệ. Nhưng nếu tài khoản đang khóa, hoặc hôm nay đã rút đủ 20 triệu, thì **lúc này** không làm được. Đó là `IllegalStateException`.

Ranh giới không phải lúc nào cũng rõ. "Rút quá số dư" có thể xếp vào loại nào cũng được. MiniBank đang để nó là `IllegalArgumentException`. Bài 4 sẽ thay cả hai bằng **exception nghiệp vụ có mã lỗi**, đúng cách anh vẫn làm: mỗi lỗi một mã, lỗi lạ thì trả mã chung.

**Tóm lại:** đầu vào sai thì `IllegalArgumentException`. Đầu vào đúng nhưng trạng thái không cho phép thì `IllegalStateException`.

## B.8. JUnit 5

### Cấu trúc một class test

```java
class AccountLockTest {                                     // 1

    private static final LocalDate DAY = LocalDate.of(2026, 12, 3);
    private Account account;

    @BeforeEach                                             // 2
    void setUp() {
        account = new Account("100000001", new Customer("Nguyễn Văn An"));
        account.deposit(new BigDecimal("1000000"));
    }

    @Test                                                   // 3
    void depositIntoLockedAccountIsRejectedAndBalanceUnchanged() {
        account.lock();                                     // Arrange: chuẩn bị

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> account.deposit(new BigDecimal("500000")));   // Act: làm

        assertEquals("Tài khoản 100000001 đang bị khóa", error.getMessage());   // Assert: kiểm tra
        assertEquals(new BigDecimal("1000000"), account.getBalance());
    }
}
```

1. Class test nằm trong `src/test/java`, **cùng package** với class được test, tên thường là `TênClassTest`. Không cần `public`.
2. **`@BeforeEach`**: chạy **trước mỗi** test. JUnit tạo **một object test mới cho mỗi hàm test**, nên test này không ảnh hưởng test kia, và thứ tự chạy không quan trọng.
3. **`@Test`**: đánh dấu một hàm test. Tên hàm viết như một câu đặc tả nghiệp vụ, đọc tên là biết quy tắc.

### Mẫu Arrange, Act, Assert (AAA)

Mỗi test có 3 khúc, ngăn nhau bằng một dòng trống: **chuẩn bị**, **làm đúng một việc**, **kiểm tra kết quả**.

### Các hàm kiểm tra hay dùng

| Hàm | Đúng khi |
|---|---|
| `assertEquals(mongDoi, thucTe)` | Hai giá trị bằng nhau theo `equals`. **Giá trị mong đợi đặt trước** |
| `assertTrue(x)` / `assertFalse(x)` | `x` là `true` / `false` |
| `assertThrows(LoaiLoi.class, () -> ...)` | Đoạn code trong `() -> ...` ném đúng loại lỗi đó. Hàm **trả về** lỗi bắt được để kiểm tra tiếp message |

`() -> account.deposit(...)` là **lambda**: một đoạn code được gói lại để `assertThrows` tự chạy và bắt lỗi. Bài 5 học kỹ lambda.

**Chú ý với `BigDecimal`:** `assertEquals` dùng `equals`, mà `equals` so cả scale ([Bài 1, B.6](bai-01-bien-kieu-du-lieu-va-tien.md#b6-bigdecimal)). Test trong MiniBank so được bằng `assertEquals` vì `Money` luôn đưa tiền về scale 0.

### Failure và Error

| | Failure | Error |
|---|---|---|
| Nghĩa | Một lệnh `assert...` không thỏa | Test ném ra lỗi mà không ai chờ đợi |
| Ví dụ khi chạy bài này lần đầu | `assertThrows` chờ `IllegalStateException` nhưng nhận `UnsupportedOperationException` | Gọi `account.lock()` thì hàm khung ném `UnsupportedOperationException` |
| Ý nghĩa | Code chạy nhưng kết quả sai | Code chưa chạy được tới bước kiểm tra |

Cả hai đều là test **đỏ**.

**Tóm lại:** `@Test` đánh dấu test, `@BeforeEach` chuẩn bị trước mỗi test, mỗi test là một object mới. Viết theo Arrange, Act, Assert. Failure là kết quả sai, Error là có lỗi bất ngờ.

## B.9. TDD: đỏ, xanh, refactor

**TDD** (Test-Driven Development) là viết test **trước**, code **sau**:

1. **Đỏ:** viết test cho tính năng chưa có. Chạy thấy đỏ, chứng tỏ test thật sự kiểm tra được điều gì đó.
2. **Xanh:** viết code **ít nhất có thể** để test xanh.
3. **Refactor:** dọn code cho gọn, đẹp. Test vẫn phải xanh.

Lặp lại cho từng quy tắc nhỏ.

Ở bài này, em đã làm bước 1: test đỏ có sẵn, và các hàm mới có sẵn **phần khung**:
```java
public void lock() {
    throw new UnsupportedOperationException("Bài 2: chưa làm");
}
```
Phần khung giúp test **biên dịch được** (nếu hàm chưa tồn tại thì cả project không biên dịch được, không test nào chạy). Anh thay phần thân hàm khung bằng code thật.

**Vì sao viết test trước:**
- Test là **đặc tả có thể chạy được**. Đọc `AccountDailyLimitTest` là biết chính xác hạn mức hoạt động thế nào, kể cả các trường hợp biên.
- Biết lúc nào **xong**: hết đỏ là xong.
- Sau này sửa code, test cũ báo ngay nếu làm hỏng tính năng cũ.

**Tóm lại:** đỏ, xanh, refactor. Test viết trước chính là đặc tả, và báo cho mình biết khi nào xong.

## B.10. Đổi chữ ký hàm với sự trợ giúp của trình biên dịch

**Chữ ký hàm** (signature) gồm tên hàm và danh sách kiểu tham số. Đổi `withdraw(BigDecimal)` thành `withdraw(BigDecimal, LocalDate)` là đổi chữ ký.

Với Python hay PHP, đổi chữ ký hàm thì phải tự tìm mọi chỗ gọi, sót chỗ nào thì lỗi lúc chạy. Với Java, cách an toàn là:
1. Xóa (hoặc đổi) hàm cũ.
2. Biên dịch. `javac` **liệt kê đủ mọi chỗ gọi sai**, kèm số dòng.
3. Sửa từng chỗ cho tới khi biên dịch sạch.

Maven biên dịch `src/main` trước, `src/test` sau. Vì vậy lỗi trong `Main` hiện ra trước, sửa xong mới tới lỗi trong `AccountTest` (thấy ở C.6).

**Tóm lại:** đổi chữ ký hàm rồi để `javac` chỉ ra mọi chỗ cần sửa. Đây là lợi thế lớn của ngôn ngữ kiểu tĩnh khi sửa code cũ.

---

# Phần C. Thực hành

> Mọi kết quả trong phần này được chạy thật trên JDK 21.0.13 ngày 03/12/2026.

| Bước | Làm gì | Lý thuyết liên quan |
|---|---|---|
| C.1 | Lấy code, chạy test, thấy 14 test đỏ | B.8, B.9 |
| C.2 | Đọc hiểu code đang có | B.1 đến B.5 |
| C.3 | Thử phá đóng gói, đọc lỗi biên dịch | B.2, B.3, B.5 |
| C.4 | Nhiệm vụ 1: khóa tài khoản | B.4, B.7 |
| C.5 | Nhiệm vụ 2: hạn mức rút trong ngày | B.4, B.5, B.6, B.7 |
| C.6 | Nhiệm vụ 3: bỏ hàm rút tiền cũ | B.6, B.10 |
| C.7 | Chạy chương trình | |
| C.8 | Commit | Bài 0, B.10 |

## C.1. Lấy code và chạy test

1. Lấy code mới:
   ```powershell
   cd D:\giabao\minibank
   ```
   ```powershell
   git pull
   ```
   Lần pull này có:
   - `Account.java`: thêm hằng số `DAILY_WITHDRAW_LIMIT` và 4 hàm khung `lock`, `unlock`, `isLocked`, `withdraw(BigDecimal, LocalDate)`. Em cũng xóa 3 dòng ghi chú debug anh để lại trong constructor.
   - 2 file test mới: `AccountLockTest.java`, `AccountDailyLimitTest.java`.
2. Chạy toàn bộ test:
   ```powershell
   cd core-java
   ```
   ```powershell
   .\mvnw.cmd test
   ```
3. Kết quả (chỉ giữ các dòng chính, phần thời gian chạy đã bỏ). Đây là **đúng ý đồ**, chưa phải lỗi của anh:
   ```
   [ERROR] Tests run: 7, Failures: 3, Errors: 4, Skipped: 0, ... <<< FAILURE! -- in vn.io.baohuynh.minibank.account.AccountDailyLimitTest
   [ERROR] Tests run: 7, Failures: 0, Errors: 7, Skipped: 0, ... <<< FAILURE! -- in vn.io.baohuynh.minibank.account.AccountLockTest

   [ERROR] Failures:
   [ERROR]   AccountDailyLimitTest.rejectedWithdrawalForLowBalanceDoesNotCount:86 Unexpected exception type thrown, expected: <java.lang.IllegalArgumentException> but was: <java.lang.UnsupportedOperationException>
   [ERROR]   AccountDailyLimitTest.rejectedWithdrawalOverLimitDoesNotCount:74 Unexpected exception type thrown, expected: <java.lang.IllegalStateException> but was: <java.lang.UnsupportedOperationException>
   [ERROR]   AccountDailyLimitTest.singleWithdrawalOverTheLimitIsRejected:39 Unexpected exception type thrown, expected: <java.lang.IllegalStateException> but was: <java.lang.UnsupportedOperationException>
   [ERROR] Errors:
   [ERROR]   AccountDailyLimitTest.aNewDayStartsFromZero:66 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountDailyLimitTest.severalWithdrawalsMayReachTheLimitExactly:58 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountDailyLimitTest.withdrawalsOnTheSameDayAreAddedUp:46 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountDailyLimitTest.withdrawingExactlyTheDailyLimitIsAllowed:32 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.depositIntoLockedAccountIsRejectedAndBalanceUnchanged:52 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.lockIsCheckedBeforeAmount:74 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.lockMakesAccountLocked:37 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.lockingTwiceKeepsAccountLocked:44 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.newAccountIsNotLocked:32 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.unlockMakesAccountUsableAgain:81 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]   AccountLockTest.withdrawFromLockedAccountIsRejectedAndBalanceUnchanged:63 » UnsupportedOperation Bài 2: chưa làm
   [ERROR]
   [ERROR] Tests run: 33, Failures: 3, Errors: 11, Skipped: 0
   [INFO] BUILD FAILURE
   ```
   3 class test cũ (`AccountTest`, `MoneyTest`, `InterestCalculatorTest`) chạy xanh, hiện ở các dòng `[INFO] Tests run: ...` phía trên.

**Đọc báo cáo:**
- 19 test cũ vẫn xanh. 14 test mới đỏ.
- Mỗi dòng có dạng `TênClass.tênTest:sốDòng lý do`. Số dòng chỉ vào dòng trong file test đang chạy thì gặp lỗi.
- 3 test là **Failure**: `assertThrows` chờ một loại lỗi, nhận loại khác. 11 test là **Error**: gọi hàm khung, bị ném lỗi bất ngờ (B.8).

**Chạy test trong VS Code:**
- Bấm biểu tượng **Testing** (bình thí nghiệm) ở thanh bên trái để thấy cây test, có dấu xanh và đỏ.
- Trong file test, phía trên mỗi hàm `@Test` có chữ nhỏ **Run Test | Debug Test**, chạy riêng một test.
- **Debug Test** dừng được ở breakpoint đặt trong `Account`. Rất tiện để xem vì sao test đỏ ([Bài 0, B.9](bai-00-java-chay-nhu-the-nao.md#b9-debug)).

**Chạy riêng một class test bằng Maven** (để trong nháy kép cho PowerShell khỏi hiểu sai):
```powershell
.\mvnw.cmd test "-Dtest=AccountLockTest"
```

## C.2. Đọc hiểu code đang có

**Làm gì:** đọc theo thứ tự dưới đây. Đọc **test trước** để biết class phải làm gì, rồi mới đọc code xem nó làm thế nào.

1. `src/test/java/.../money/MoneyTest.java` → `src/main/java/.../money/Money.java`
2. `src/test/java/.../account/AccountTest.java` → `src/main/java/.../account/Account.java`
3. `src/test/java/.../account/AccountLockTest.java` và `AccountDailyLimitTest.java`: **đặc tả** của 2 tính năng anh sắp làm.

Trong VS Code, giữ `Ctrl` rồi bấm vào tên một class hay một hàm để nhảy tới nơi nó được viết. `Alt + ←` để quay lại.

**Trả lời các câu sau (bằng lời, không cần viết ra):**

1. Có bao nhiêu cách làm thay đổi `balance` của một `Account` từ bên ngoài class?
2. `new Account("", customer)` thì chuyện gì xảy ra? Object có được tạo ra không?
3. Vì sao `Account` không có `setBalance`?
4. Vì sao `accountNumber` có `final`, còn `balance` thì không?
5. Vì sao `Money` có constructor `private`?
6. Trong `AccountDailyLimitTest`, vì sao ngày là `LocalDate.of(2026, 12, 3)` chứ không phải `LocalDate.now()`?
7. Đọc 7 test trong `AccountDailyLimitTest`, nói lại bằng lời 4 quy tắc của hạn mức.

<details>
<summary>Đáp án</summary>

1. Hai cách: `deposit` và `withdraw`. Cả hai đều kiểm tra trước khi đổi.
2. Constructor ném `IllegalArgumentException("Số tài khoản không được để trống")`. Object **không** được tạo ra, biến nhận kết quả của `new` không có gì để gán.
3. Có `setBalance` thì ai cũng đặt số dư tùy ý, bỏ qua mọi kiểm tra của `deposit`/`withdraw`. Phá đóng gói.
4. Số tài khoản không bao giờ đổi sau khi mở. Số dư thì đổi sau mỗi giao dịch.
5. `Money` chỉ có hàm `static`, không có dữ liệu riêng của từng object. Tạo `new Money()` là vô nghĩa, nên chặn luôn.
6. Để test chạy ngày nào cũng ra cùng một kết quả. Với `now()`, test chạy lúc 23:59 và 00:01 có thể khác nhau.
7. (a) Tổng rút trong một ngày tối đa 20.000.000 đ, rút đúng 20 triệu được. (b) Các lần rút cùng ngày cộng dồn. (c) Sang ngày khác tính lại từ 0. (d) Lần rút bị từ chối (vượt hạn mức hay không đủ số dư) thì không tính vào hạn mức.
</details>

## C.3. Thử phá đóng gói

**Làm gì:** cố tình viết code sai để thấy `javac` bảo vệ đóng gói thế nào.

**Cách làm:**
1. Tạo file tạm `src/test/java/vn/io/baohuynh/minibank/account/ThuNghiemTest.java`:
   ```java
   package vn.io.baohuynh.minibank.account;

   import java.math.BigDecimal;
   import org.junit.jupiter.api.Test;
   import vn.io.baohuynh.minibank.customer.Customer;
   import vn.io.baohuynh.minibank.money.Money;

   class ThuNghiemTest {
       @Test
       void thu() {
           Account account = new Account("100000001", new Customer("An"));
           // dòng thí nghiệm đặt ở đây
       }
   }
   ```
2. Mỗi lần thay dòng thí nghiệm bằng một dòng trong bảng dưới, rồi chạy:
   ```powershell
   .\mvnw.cmd test-compile
   ```
   `test-compile` chỉ biên dịch, không chạy test.
3. Xong thì **xóa file `ThuNghiemTest.java`**.

| # | Dòng thí nghiệm | Lỗi thật | Bài học |
|---|---|---|---|
| 1 | `account.balance = new BigDecimal("999999999");` | `balance has private access in vn.io.baohuynh.minibank.account.Account` | Field `private` không sửa thẳng được (B.3) |
| 2 | `account.setBalance(BigDecimal.TEN);` | `cannot find symbol` / `symbol: method setBalance(java.math.BigDecimal)` | Không có setter, nên không có đường vòng (B.4) |
| 3 | `account.getBalance() = BigDecimal.TEN;` | `unexpected type` / `required: variable` / `found: value` | Getter trả về một **giá trị**, không phải biến để gán |
| 4 | `Account empty = new Account();` | `constructor Account in class ... cannot be applied to given types;` / `required: java.lang.String,vn.io.baohuynh.minibank.customer.Customer` / `found: no arguments` | Đã có constructor tự viết thì không còn constructor mặc định (B.2) |
| 5 | `Money money = new Money();` | `Money() has private access in vn.io.baohuynh.minibank.money.Money` | Constructor `private` chặn việc tạo object (B.5) |

Thí nghiệm thứ 6 làm trong `Account.java`. Thêm hàm này vào class, biên dịch bằng `.\mvnw.cmd compile`, đọc lỗi, rồi **xóa hàm đi**:
```java
public void rename() {
    accountNumber = "100000999";
}
```
Lỗi thật: `cannot assign a value to final variable accountNumber`. Field `final` không gán lại được (B.5).

Lỗi trong Maven có dạng `ĐườngDẫn/File.java:[dòng,cột] nội dung`, ví dụ `ThuNghiemTest.java:[12,16]` là dòng 12, cột 16.

## C.4. Nhiệm vụ 1: khóa tài khoản

### 4.1. Yêu cầu (đọc từ `AccountLockTest`)

| Quy tắc | Test |
|---|---|
| Tài khoản mới tạo thì không bị khóa | `newAccountIsNotLocked` |
| `lock()` thì `isLocked()` trả về `true`. Khóa 2 lần vẫn là khóa | `lockMakesAccountLocked`, `lockingTwiceKeepsAccountLocked` |
| Đang khóa thì nạp tiền ném `IllegalStateException`, message đúng là `Tài khoản 100000001 đang bị khóa`, số dư giữ nguyên | `depositIntoLockedAccountIsRejectedAndBalanceUnchanged` |
| Đang khóa thì rút tiền ném `IllegalStateException`, số dư giữ nguyên | `withdrawFromLockedAccountIsRejectedAndBalanceUnchanged` |
| **Kiểm tra khóa trước, số tiền sau**: đang khóa mà nạp `-1` thì vẫn báo khóa | `lockIsCheckedBeforeAmount` |
| `unlock()` thì dùng lại bình thường | `unlockMakesAccountUsableAgain` |

### 4.2. Các bước

1. Thêm một field lưu trạng thái khóa vào `Account`.
2. Viết thân `lock()`, `unlock()`, `isLocked()`.
3. Sửa `deposit` để kiểm tra khóa **trước** mọi thứ khác.
4. Chạy:
   ```powershell
   .\mvnw.cmd test "-Dtest=AccountLockTest"
   ```
   Sẽ còn đỏ `withdrawFromLockedAccountIsRejectedAndBalanceUnchanged`, vì hàm `withdraw(BigDecimal, LocalDate)` còn là khung. Test này sẽ xanh khi làm xong C.5.

### 4.3. Gợi ý (mở dần, chỉ khi bí)

- **Gợi ý 1:** field kiểu `boolean`. Field `boolean` không gán giá trị ban đầu thì mặc định là `false`, đúng với "tài khoản mới không bị khóa".
- **Gợi ý 2:** cả `deposit` và `withdraw` đều cần kiểm tra khóa. Viết một hàm `private void requireNotLocked()` dùng chung, khỏi lặp code.
- **Gợi ý 3:** message cần ghép số tài khoản: `"Tài khoản " + accountNumber + " đang bị khóa"`.

## C.5. Nhiệm vụ 2: hạn mức rút trong ngày

### 5.1. Yêu cầu (đọc từ `AccountDailyLimitTest`)

Viết thân hàm `withdraw(BigDecimal amount, LocalDate date)`:

| Quy tắc | Test |
|---|---|
| Rút đúng 20.000.000 đ trong một ngày thì được | `withdrawingExactlyTheDailyLimitIsAllowed` |
| Một lần rút trên 20.000.000 đ bị từ chối bằng `IllegalStateException` | `singleWithdrawalOverTheLimitIsRejected` |
| Các lần rút cùng ngày cộng dồn. Message khi vượt phải đúng từng ký tự: `Vượt hạn mức rút trong ngày: đã rút 15.000.000 đ, muốn rút 6.000.000 đ, hạn mức 20.000.000 đ` | `withdrawalsOnTheSameDayAreAddedUp` |
| Nhiều lần rút cộng lại vừa đúng hạn mức thì được | `severalWithdrawalsMayReachTheLimitExactly` |
| Sang ngày khác thì hạn mức tính lại từ 0 | `aNewDayStartsFromZero` |
| Lần rút bị từ chối vì vượt hạn mức không được tính | `rejectedWithdrawalOverLimitDoesNotCount` |
| Lần rút bị từ chối vì **không đủ số dư** (`IllegalArgumentException`) cũng không được tính | `rejectedWithdrawalForLowBalanceDoesNotCount` |

Hàm mới **vẫn phải** giữ mọi quy tắc của hàm `withdraw` cũ: kiểm tra khóa, kiểm tra số tiền hợp lệ, kiểm tra đủ số dư.

**Thứ tự kiểm tra:** khóa → số tiền hợp lệ → đủ số dư → hạn mức. **Mọi kiểm tra qua hết mới đổi trạng thái** (B.4).

### 5.2. Phải nhớ những gì

Để biết "hôm nay đã rút bao nhiêu", object phải nhớ thêm thông tin. Tự hỏi: cần nhớ ngày nào? Nhớ tổng của ngày đó? Khi nào thì xóa về 0?

Có nhiều cách đúng. Cách đơn giản nhất cần 2 field mới.

### 5.3. Các bước

1. Thêm field cần nhớ vào `Account`.
2. Viết thân `withdraw(BigDecimal, LocalDate)`. Có thể chép phần kiểm tra từ `withdraw(BigDecimal)` cũ.
3. Chạy:
   ```powershell
   .\mvnw.cmd test "-Dtest=AccountDailyLimitTest"
   ```
   Rồi chạy toàn bộ:
   ```powershell
   .\mvnw.cmd test
   ```
   Phải ra **`Tests run: 33, Failures: 0, Errors: 0`**.

### 5.4. Gợi ý (mở dần, chỉ khi bí)

- **Gợi ý 1:** 2 field mới: `LocalDate lastWithdrawDate` (ngày của lần rút thành công gần nhất) và `BigDecimal withdrawnOnLastDate` (tổng đã rút trong ngày đó, ban đầu là `BigDecimal.ZERO`).
- **Gợi ý 2:** "đã rút hôm nay" = nếu `date.equals(lastWithdrawDate)` thì là `withdrawnOnLastDate`, ngược lại là `0`. Viết gọn bằng toán tử 3 ngôi: `điềuKiện ? giáTrịNếuĐúng : giáTrịNếuSai`. Chú ý: viết `date.equals(lastWithdrawDate)` chứ không phải `lastWithdrawDate.equals(date)`, vì lần rút đầu tiên `lastWithdrawDate` còn là `null`.
- **Gợi ý 3:** "tổng sau lần này" = "đã rút hôm nay" + số tiền. So với `DAILY_WITHDRAW_LIMIT` bằng `compareTo(...) > 0`.
- **Gợi ý 4:** message dùng `Money.format(...)` cho cả 3 số tiền.
- **Gợi ý 5:** chỉ sau khi mọi kiểm tra đều qua, mới cập nhật cả 3 field: `balance`, `lastWithdrawDate`, `withdrawnOnLastDate`.

<details>
<summary>Đáp án nhiệm vụ 1 và 2 (chỉ mở khi đã thử quá 45 phút mà vẫn bí)</summary>

Các phần thêm vào `Account`:

```java
    private BigDecimal balance = BigDecimal.ZERO;
    private boolean locked;
    // Ngày của lần rút thành công gần nhất, và tổng đã rút trong ngày đó.
    private LocalDate lastWithdrawDate;
    private BigDecimal withdrawnOnLastDate = BigDecimal.ZERO;

    ...

    public void deposit(BigDecimal amount) {
        requireNotLocked();
        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        balance = balance.add(validAmount);
    }

    public void lock() {
        locked = true;
    }

    public void unlock() {
        locked = false;
    }

    public boolean isLocked() {
        return locked;
    }

    public void withdraw(BigDecimal amount, LocalDate date) {
        requireNotLocked();
        BigDecimal validAmount = Money.requirePositiveVnd(amount);
        Objects.requireNonNull(date, "Chưa có ngày giao dịch");
        if (validAmount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Số dư không đủ: số dư " + Money.format(balance)
                    + ", muốn rút " + Money.format(validAmount));
        }

        // Cùng ngày với lần rút trước thì cộng dồn, sang ngày mới thì tính lại từ 0.
        BigDecimal withdrawnToday = date.equals(lastWithdrawDate) ? withdrawnOnLastDate : BigDecimal.ZERO;
        BigDecimal totalAfterThis = withdrawnToday.add(validAmount);
        if (totalAfterThis.compareTo(DAILY_WITHDRAW_LIMIT) > 0) {
            throw new IllegalStateException("Vượt hạn mức rút trong ngày: đã rút " + Money.format(withdrawnToday)
                    + ", muốn rút " + Money.format(validAmount)
                    + ", hạn mức " + Money.format(DAILY_WITHDRAW_LIMIT));
        }

        // Mọi kiểm tra đã qua thì mới đổi trạng thái.
        balance = balance.subtract(validAmount);
        lastWithdrawDate = date;
        withdrawnOnLastDate = totalAfterThis;
    }

    private void requireNotLocked() {
        if (locked) {
            throw new IllegalStateException("Tài khoản " + accountNumber + " đang bị khóa");
        }
    }
```
</details>

### 5.5. Thử làm sai để thấy test bắt lỗi

Làm xong và đã xanh, thử từng thay đổi dưới đây, chạy test, xem test nào đỏ, rồi **sửa lại**:
1. Đưa 3 dòng cập nhật trạng thái lên **trước** phần kiểm tra hạn mức. Test nào đỏ? Vì sao?
2. Bỏ điều kiện `date.equals(lastWithdrawDate)`, luôn cộng dồn. Test nào đỏ?
3. Đổi `> 0` thành `>= 0` khi so với hạn mức. Test nào đỏ?

Mỗi thay đổi đều làm ít nhất một test đỏ. Đó là bằng chứng bộ test bảo vệ được đúng các quy tắc đã đặt ra.

## C.6. Nhiệm vụ 3: bỏ hàm rút tiền cũ

**Vì sao:** hàm `withdraw(BigDecimal)` cũ **không kiểm tra hạn mức và không kiểm tra khóa**. Còn giữ nó thì vẫn có đường vòng qua quy tắc mới. Phải xóa, và sửa mọi chỗ đang gọi nó (B.10).

### 6.1. Xóa và để `javac` chỉ chỗ sửa

1. Xóa nguyên hàm `public void withdraw(BigDecimal amount) { ... }` trong `Account`.
2. Biên dịch:
   ```powershell
   .\mvnw.cmd test-compile
   ```
3. Lỗi đầu tiên, nằm trong `Main`:
   ```
   Main.java:[81,20] method withdraw in class vn.io.baohuynh.minibank.account.Account cannot be applied to given types;
     required: java.math.BigDecimal,java.time.LocalDate
     found:    java.math.BigDecimal
     reason: actual and formal argument lists differ in length
   ```

### 6.2. Sửa `Main`

1. Hàm `withdraw()` của `Main`: gọi `account.withdraw(amount, LocalDate.now())`. Chỉ lớp giao diện mới đọc đồng hồ, giống `quoteSaving`.
2. `Account` giờ ném thêm `IllegalStateException`. Trong `deposit()` và `withdraw()` của `Main`, đổi `catch (IllegalArgumentException e)` thành bắt cả hai loại:
   ```java
   } catch (IllegalArgumentException | IllegalStateException e) {
   ```
   Cú pháp `A | B` gọi là **multi-catch**: một khối `catch` bắt được nhiều loại lỗi. Nếu không sửa, nạp tiền vào tài khoản đang khóa sẽ làm chương trình dừng hẳn, vì không có `catch` nào bắt `IllegalStateException`.
3. Thêm menu `k` để khóa/mở khóa:
   - Trong `printMenu()`: thêm dòng `System.out.println("k : Khóa / mở khóa tài khoản");`.
   - Trong `switch` của `run()`: thêm `case "k" -> toggleLock();`.
   - Viết hàm `private void toggleLock()`: đang khóa thì `unlock()`, ngược lại thì `lock()`, in thông báo, rồi gọi `printAccount()`.
   - Trong `printAccount()`: nếu đang khóa thì in thêm ` | ĐANG KHÓA` ở cuối dòng.

### 6.3. Sửa `AccountTest`

Biên dịch lại. Giờ lỗi chuyển sang file test, 4 chỗ:
```
AccountTest.java:[53,16] method withdraw in class vn.io.baohuynh.minibank.account.Account cannot be applied to given types;
AccountTest.java:[60,16] method withdraw in class vn.io.baohuynh.minibank.account.Account cannot be applied to given types;
AccountTest.java:[68,30] method withdraw in class vn.io.baohuynh.minibank.account.Account cannot be applied to given types;
AccountTest.java:[76,67] method withdraw in class vn.io.baohuynh.minibank.account.Account cannot be applied to given types;
```
Sửa:
1. Thêm `import java.time.LocalDate;`.
2. Thêm hằng số ngày trong class test: `private static final LocalDate DAY = LocalDate.of(2026, 12, 3);`.
3. Đổi 4 chỗ `account.withdraw(x)` thành `account.withdraw(x, DAY)`.

Chạy lại toàn bộ:
```powershell
.\mvnw.cmd test
```
Phải ra:
```
[INFO] Tests run: 33, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## C.7. Chạy chương trình

```powershell
.\mvnw.cmd compile
```
```powershell
java -cp target/classes vn.io.baohuynh.minibank.Main
```
Thử theo kịch bản: tên `An` → `n` nạp `100.000.000` → `r` rút `15.000.000` → `r` rút `6.000.000` → `k` khóa → `n` nạp `1.000` → `r` rút `1.000` → `k` mở khóa → `r` rút `5.000.000` → `t`.

Kết quả thật (đã bỏ các dòng menu):
```
MiniBank khởi động
=== MỞ TÀI KHOẢN ===
Họ tên khách hàng: Mở tài khoản thành công!
Tài khoản 100000001 | Chủ: An | Số dư: 0 đ
Nhập lựa chọn: Số tiền nạp: Nạp thành công: +100.000.000 đ
Tài khoản 100000001 | Chủ: An | Số dư: 100.000.000 đ
Nhập lựa chọn: Số tiền rút: Rút thành công: -15.000.000 đ
Tài khoản 100000001 | Chủ: An | Số dư: 85.000.000 đ
Nhập lựa chọn: Số tiền rút: Lỗi: Vượt hạn mức rút trong ngày: đã rút 15.000.000 đ, muốn rút 6.000.000 đ, hạn mức 20.000.000 đ
Nhập lựa chọn: Đã khóa tài khoản.
Tài khoản 100000001 | Chủ: An | Số dư: 85.000.000 đ | ĐANG KHÓA
Nhập lựa chọn: Số tiền nạp: Lỗi: Tài khoản 100000001 đang bị khóa
Nhập lựa chọn: Số tiền rút: Lỗi: Tài khoản 100000001 đang bị khóa
Nhập lựa chọn: Đã mở khóa tài khoản.
Tài khoản 100000001 | Chủ: An | Số dư: 85.000.000 đ
Nhập lựa chọn: Số tiền rút: Rút thành công: -5.000.000 đ
Tài khoản 100000001 | Chủ: An | Số dư: 80.000.000 đ
Nhập lựa chọn: Đã thoát chương trình MiniBank!
```
Khi gõ tay, mỗi câu hỏi sẽ nằm trên dòng riêng, không dính liền như trên.

## C.8. Commit

```powershell
cd D:\giabao\minibank
```
```powershell
git status
```
Phải thấy 3 file sửa: `Account.java`, `Main.java`, `AccountTest.java`. **Không** còn `ThuNghiemTest.java`.
```powershell
git diff
```
Đọc kỹ: không còn hàm `withdraw(BigDecimal)` cũ, không còn hàm thí nghiệm `rename()`, không còn `UnsupportedOperationException`.
```powershell
git add core-java
```
```powershell
git commit -m "feat(core-java): bai 2 - khoa tai khoan va han muc rut trong ngay"
```
```powershell
git push
```

---

# Phần D. Tự kiểm tra

## D.1. Checklist output

- [ ] `.\mvnw.cmd test` ra `Tests run: 33, Failures: 0, Errors: 0`.
- [ ] Trong `Account` không còn chữ `UnsupportedOperationException`, không còn `withdraw(BigDecimal)` 1 tham số.
- [ ] Mọi field mới đều `private`.
- [ ] Trong `withdraw`, mọi kiểm tra nằm **trước** mọi dòng đổi trạng thái.
- [ ] `Main` chạy đúng kịch bản ở C.7.
- [ ] Đã làm thí nghiệm C.3 và đã xóa `ThuNghiemTest.java`.
- [ ] Đã thử 3 thay đổi sai ở 5.5 và đã sửa lại.

## D.2. Câu hỏi ôn tập

1. Class khác object thế nào? (B.1)
2. Ngoài việc gán giá trị, constructor còn làm việc gì quan trọng? (B.2)
3. Đóng gói là gì? Chỉ ra 3 chỗ đóng gói trong `Account`. (B.4)
4. Bất biến của đối tượng là gì? Nêu 3 bất biến của `Account`. (B.4)
5. Vì sao `withdraw` phải "kiểm tra hết rồi mới đổi"? Điều gì xảy ra nếu làm ngược lại? (B.4, C.5)
6. `final` khác `static` thế nào? `static final` dùng khi nào? (B.5)
7. Overloading là gì? Python có không? (B.6)
8. Khi nào ném `IllegalArgumentException`, khi nào ném `IllegalStateException`? (B.7)
9. Trong JUnit, Failure khác Error thế nào? (B.8)
10. TDD là gì? Vì sao viết test trước? (B.9)
11. Vì sao test dùng `LocalDate.of(2026, 12, 3)` chứ không dùng `LocalDate.now()`? (C.2)

<details>
<summary>Đáp án gợi ý</summary>

1. Class là bản thiết kế, mô tả object có dữ liệu gì và làm được gì. Object là một thực thể cụ thể tạo từ class bằng `new`, mỗi object giữ dữ liệu riêng.
2. Kiểm tra dữ liệu đầu vào và chặn không cho tạo object sai. Nhờ vậy mọi object tồn tại đều hợp lệ, các hàm khác không phải kiểm tra lại.
3. Đóng gói là giấu dữ liệu (`private`) và chỉ cho thay đổi qua hàm có kiểm tra. Trong `Account`: field `balance` là `private`; không có `setBalance`; `deposit`/`withdraw` kiểm tra trước khi đổi; `requireNotLocked` là `private`.
4. Bất biến là điều luôn đúng với object suốt đời của nó. `Account`: luôn có số tài khoản và chủ; số dư không âm; số dư không có phần lẻ; đang khóa thì số dư không đổi; tổng rút trong ngày không vượt 20 triệu.
5. Nếu đổi trước rồi kiểm tra sau, khi kiểm tra thất bại và ném lỗi thì trạng thái **đã bị đổi**, object rơi vào trạng thái sai: tiền đã bị trừ dù giao dịch báo lỗi. Test `rejectedWithdrawalOverLimitDoesNotCount` bắt lỗi này.
6. `final` là biến chỉ gán được một lần. `static` là thuộc về class, dùng chung cho mọi object, gọi qua tên class. `static final` là hằng số dùng chung, ví dụ `DAILY_WITHDRAW_LIMIT`.
7. Nhiều hàm cùng tên trong một class, khác danh sách tham số. `javac` chọn hàm theo tham số lúc gọi. Python không có, hàm khai báo sau đè hàm trước.
8. `IllegalArgumentException` khi tham số truyền vào sai (số âm, có phần lẻ). `IllegalStateException` khi tham số đúng nhưng trạng thái hiện tại không cho phép (đang khóa, hết hạn mức).
9. Failure: một lệnh `assert` không thỏa, tức code chạy nhưng kết quả sai. Error: test ném ra lỗi bất ngờ, code chưa chạy tới bước kiểm tra.
10. TDD là viết test trước, chạy thấy đỏ, viết code ít nhất cho xanh, rồi dọn code. Viết test trước vì test là đặc tả chạy được, cho biết khi nào xong, và bảo vệ khi sửa code về sau.
11. Để test cho cùng một kết quả mỗi lần chạy, bất kể chạy ngày nào, giờ nào.
</details>

## D.3. Lỗi hay gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `Tests run: 33, ... Errors: 11` ngay lần chạy đầu | Đúng ý đồ: hàm khung chưa làm (C.1) |
| Test `newAccountIsNotLocked` vẫn đỏ sau khi thêm field | Chưa sửa thân `isLocked()`, nó vẫn ném `UnsupportedOperationException` |
| `lockIsCheckedBeforeAmount` đỏ | Trong `deposit`, kiểm tra số tiền đang nằm trước kiểm tra khóa |
| `NullPointerException` ở lần rút đầu tiên | Viết `lastWithdrawDate.equals(date)` khi `lastWithdrawDate` còn `null`. Đổi thành `date.equals(lastWithdrawDate)` |
| `rejectedWithdrawalOverLimitDoesNotCount` đỏ | Cập nhật `balance` hoặc tổng đã rút **trước** khi kiểm tra hạn mức |
| `aNewDayStartsFromZero` đỏ | Không xóa tổng khi sang ngày mới |
| `withdrawalsOnTheSameDayAreAddedUp` đỏ vì message | So từng ký tự với message trong test. Nhớ dùng `Money.format` |
| `cannot be applied to given types` ở `Main` hoặc `AccountTest` | Đã xóa `withdraw` cũ nhưng chưa sửa chỗ gọi (C.6) |
| Chương trình dừng hẳn khi nạp vào tài khoản đang khóa | `Main.deposit()` chưa bắt `IllegalStateException` (6.2) |
| `-Dtest=...` không có tác dụng trong PowerShell | Để cả cụm trong nháy kép: `"-Dtest=AccountLockTest"` |

---

# Phần E. Nộp bài

1. Commit và push theo C.8.
2. Đánh dấu `[x]` cho Bài 2 trong [tiến độ](../../tien-do.md), thêm một dòng nhật ký. Nếu chưa đánh dấu Bài 1 thì đánh dấu luôn. `git diff` đọc lại rồi commit.
3. Báo em để em chạy lại bài và hỏi thêm 2-3 câu.

---

# Phụ lục 1. Bảng lệnh tra nhanh

### Maven

| Lệnh | Làm gì |
|---|---|
| `.\mvnw.cmd test` | Biên dịch và chạy mọi test |
| `.\mvnw.cmd test "-Dtest=AccountLockTest"` | Chỉ chạy một class test |
| `.\mvnw.cmd test "-Dtest=AccountLockTest#lockMakesAccountLocked"` | Chỉ chạy một hàm test |
| `.\mvnw.cmd test-compile` | Chỉ biên dịch code chính và code test, không chạy |
| `.\mvnw.cmd compile` | Chỉ biên dịch code chính |

### JUnit 5

| Thứ | Dùng để |
|---|---|
| `@Test` | Đánh dấu hàm test |
| `@BeforeEach` | Chạy trước mỗi test |
| `assertEquals(mongDoi, thucTe)` | So bằng |
| `assertTrue(x)`, `assertFalse(x)` | Kiểm tra đúng/sai |
| `assertThrows(Loai.class, () -> ...)` | Kiểm tra có ném đúng loại lỗi, trả về lỗi đó |
| `import static org.junit.jupiter.api.Assertions.*;` | Import các hàm `assert...` |

### VS Code

| Thao tác | Làm gì |
|---|---|
| Biểu tượng bình thí nghiệm ở thanh trái | Mở cây test |
| **Run Test** / **Debug Test** trên hàm `@Test` | Chạy hoặc debug riêng một test |
| `Ctrl` + bấm vào tên | Nhảy tới nơi khai báo |
| `Alt + ←` | Quay lại chỗ cũ |

### Cú pháp mới trong bài

| Cú pháp | Nghĩa |
|---|---|
| `điềuKiện ? a : b` | Toán tử 3 ngôi: đúng thì `a`, sai thì `b` |
| `catch (A \| B e)` | Bắt một trong hai loại lỗi |
| `() -> account.deposit(x)` | Lambda: gói một đoạn code để chạy sau |

---

# Phụ lục 2. Thuật ngữ

| Thuật ngữ | Nghĩa | Xem mục |
|---|---|---|
| Class | Bản thiết kế của object | B.1 |
| Object, instance | Một thực thể cụ thể tạo từ class bằng `new` | B.1 |
| Field | Dữ liệu mỗi object giữ | B.2 |
| Constructor | Hàm chạy khi tạo object, kiểm tra và gán dữ liệu ban đầu | B.2 |
| `this` | Chỉ chính object đang chạy | B.2 |
| Access modifier | `public`, `protected`, mặc định, `private` | B.3 |
| Đóng gói (encapsulation) | Giấu dữ liệu, chỉ đổi qua hàm có kiểm tra | B.4 |
| Bất biến (invariant) | Điều luôn đúng với một object suốt đời của nó | B.4 |
| Anemic model, rich model | Model chỉ có dữ liệu, và model có cả quy tắc nghiệp vụ | B.4 |
| `final` | Biến chỉ gán được một lần | B.5 |
| `static` | Thuộc về class, dùng chung cho mọi object | B.5 |
| Hằng số | `static final`, tên viết hoa | B.5 |
| Overloading | Nhiều hàm cùng tên, khác tham số | B.6 |
| Chữ ký hàm (signature) | Tên hàm và danh sách kiểu tham số | B.10 |
| JUnit | Thư viện viết test cho Java | B.8 |
| Arrange, Act, Assert | Ba khúc của một test: chuẩn bị, làm, kiểm tra | B.8 |
| Failure, Error | Test sai kết quả, và test gặp lỗi bất ngờ | B.8 |
| TDD | Viết test trước, code sau: đỏ, xanh, refactor | B.9 |
| Hàm khung (stub) | Hàm có sẵn chữ ký nhưng chưa có nội dung thật | B.9 |
| Multi-catch | Một `catch` bắt nhiều loại lỗi: `catch (A \| B e)` | C.6 |
