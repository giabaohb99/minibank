# Bài 1: Biến, kiểu dữ liệu và tiền

| | |
|---|---|
| **Giai đoạn** | GĐ1: Java thuần ([giáo án](../gd1-java-thuan.md)) |
| **Bài trước** | [Bài 0: Java chạy như thế nào](bai-00-java-chay-nhu-the-nao.md) |
| **Bài sau** | Bài 2: Class, object, đóng gói và test đầu tiên |
| **Cách học** | Đọc Phần A → đọc hết Phần B (lý thuyết) → làm Phần C (thực hành) → tự kiểm tra ở Phần D → nộp bài ở Phần E |
| **Câu hỏi trung tâm** | Vì sao ngân hàng không bao giờ dùng `double` để tính tiền? |

## Mục lục

- [Phần A. Trước khi học](#phần-a-trước-khi-học)
  - [A.1. Điều kiện đầu vào](#a1-điều-kiện-đầu-vào)
  - [A.2. Output sau bài học](#a2-output-sau-bài-học)
  - [A.3. Bản đồ bài học](#a3-bản-đồ-bài-học)
- [Phần B. Lý thuyết](#phần-b-lý-thuyết)
  - [B.1. Biến và khai báo kiểu](#b1-biến-và-khai-báo-kiểu)
  - [B.2. Tám kiểu nguyên thủy](#b2-tám-kiểu-nguyên-thủy)
  - [B.3. Kiểu tham chiếu và `null`](#b3-kiểu-tham-chiếu-và-null)
  - [B.4. Đổi kiểu, chia số nguyên, tràn số](#b4-đổi-kiểu-chia-số-nguyên-tràn-số)
  - [B.5. Vì sao `double` tính sai](#b5-vì-sao-double-tính-sai)
  - [B.6. `BigDecimal`](#b6-bigdecimal)
  - [B.7. Làm tròn](#b7-làm-tròn)
  - [B.8. Tiền trong hệ thống ngân hàng thật](#b8-tiền-trong-hệ-thống-ngân-hàng-thật)
  - [B.9. Wrapper class và autoboxing](#b9-wrapper-class-và-autoboxing)
  - [B.10. Cú pháp đủ dùng cho bài này](#b10-cú-pháp-đủ-dùng-cho-bài-này)
  - [B.11. `jshell`: thử Java như Python](#b11-jshell-thử-java-như-python)
- [Phần C. Thực hành](#phần-c-thực-hành)
  - [C.1. Mở `jshell`](#c1-mở-jshell)
  - [C.2. Thí nghiệm số nguyên](#c2-thí-nghiệm-số-nguyên)
  - [C.3. Thí nghiệm `double`](#c3-thí-nghiệm-double)
  - [C.4. Thí nghiệm `BigDecimal`](#c4-thí-nghiệm-bigdecimal)
  - [C.5. Thí nghiệm wrapper class](#c5-thí-nghiệm-wrapper-class)
  - [C.6. Viết `InterestDemo` của MiniBank](#c6-viết-interestdemo-của-minibank)
  - [C.7. Cố tình làm sai với `InterestDemo`](#c7-cố-tình-làm-sai-với-interestdemo)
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
| Biên dịch và chạy Java | Biết `.java` → `javac` → `.class` → JVM | [Bài 0, B.2](bai-00-java-chay-nhu-the-nao.md#b2-đường-đi-của-một-chương-trình-java) |
| Hàm `main`, class, tên file | Tự viết được một class có `main` | [Bài 0, B.3](bai-00-java-chay-nhu-the-nao.md#b3-cấu-trúc-một-chương-trình-java-và-hàm-main) |
| Package và thư mục | Biết tạo file đúng thư mục theo package | [Bài 0, B.6](bai-00-java-chay-nhu-the-nao.md#b6-package-và-thư-mục) |
| Maven và classpath | Biết chạy `.\mvnw.cmd compile` rồi `java -cp target/classes ...` | [Bài 0, B.7, B.8](bai-00-java-chay-nhu-the-nao.md#b7-classpath) |
| Git | Biết `git status` → `git diff` → commit → push | [Bài 0, B.10](bai-00-java-chay-nhu-the-nao.md#b10-quy-trình-git-trước-khi-commit) |
| Toán phần trăm | Biết 0,45% = 0,0045 | |

### Công cụ cần có

**Không cần cài thêm gì.** Bài này dùng đúng những thứ đã có từ Bài 0. Riêng `jshell` là công cụ có sẵn trong JDK, không phải cài.

| Công cụ | Kiểm tra bằng lệnh | Kết quả đúng |
|---|---|---|
| JDK 21 | `java -version` | Có chữ `21` |
| `jshell` | `jshell --version` | `jshell 21.0.13.1` |
| Project `core-java` | `cd D:\giabao\minibank\core-java` rồi `.\mvnw.cmd compile` | `BUILD SUCCESS` |

Trước khi bắt đầu, lấy bản mới nhất của repo về:
```powershell
cd D:\giabao\minibank
```
```powershell
git pull
```

## A.2. Output sau bài học

### Kiến thức: học xong, anh giải thích được

1. Java bắt khai báo kiểu thì được lợi gì so với Python (B.1).
2. 8 kiểu nguyên thủy, và vì sao số tiền VND không được dùng `int` (B.2, B.4).
3. Kiểu nguyên thủy khác kiểu tham chiếu thế nào (B.3).
4. **Vì sao không dùng `double` cho tiền**, và khi nào lỗi của `double` làm lệch tiền VND (B.5).
5. Dùng `BigDecimal` đúng cách: tạo từ chuỗi, bất biến, phải chỉ rõ cách làm tròn khi chia (B.6, B.7).
6. Ngân hàng thật lưu tiền và tính lãi thế nào (B.8).
7. `int` khác `Integer` thế nào, autoboxing là gì, và 2 cái bẫy của nó (B.9).

### Kỹ năng: học xong, anh làm được

1. Dùng `jshell` để thử nhanh một đoạn Java.
2. Chọn đúng kiểu dữ liệu cho số lượng, số tiền, lãi suất.
3. Tính tiền bằng `BigDecimal`: nhân, cộng, làm tròn đến đồng.
4. Viết vòng lặp `for` và câu lệnh `if` trong Java.

### Sản phẩm cần nộp

| # | Output | Kiểm bằng cách nào |
|---|---|---|
| 1 | Đã làm các thí nghiệm `jshell` ở C.2 đến C.5 | Giải thích được vì sao `0.1 + 0.2` ra `0.30000000000000004` |
| 2 | `core-java/src/main/java/vn/io/baohuynh/minibank/lab/InterestDemo.java` do anh tự viết | Chạy ra **đúng từng ký tự** kết quả ở mục 6.2 |
| 3 | Đã làm 2 thí nghiệm làm sai ở C.7 | Giải thích được vì sao kết quả sai |
| 4 | Commit đã lên GitHub | Thấy `InterestDemo.java` trên https://github.com/giabaohb99/minibank |
| 5 | Cập nhật [tiến độ](../../tien-do.md) | Bài 1 có dấu `[x]`, nhật ký có thêm một dòng |
| 6 | Trả lời các câu hỏi ôn tập ở D.2 | Tự nói thành tiếng bằng lời của mình, không mở đáp án |

## A.3. Bản đồ bài học

| # | Kiến thức | Nói gọn | Lý thuyết | Thực hành |
|---|---|---|---|---|
| 1 | Khai báo kiểu | Biến Java có kiểu cố định, sai kiểu thì `javac` báo ngay | B.1 | C.2 |
| 2 | Kiểu nguyên thủy | 8 kiểu có sẵn. Tiền VND tính bằng số nguyên thì dùng `long`, không dùng `int` | B.2 | C.2 |
| 3 | Kiểu tham chiếu | Biến chứa "địa chỉ" của đối tượng, có thể là `null` | B.3 | C.5 |
| 4 | Đổi kiểu, tràn số | Đổi sang kiểu nhỏ hơn phải ép kiểu. `int` vượt 2,1 tỷ thì quay về số âm | B.4 | C.2 |
| 5 | Lỗi của `double` | `double` lưu số ở hệ nhị phân nên không biểu diễn chính xác 0,1 hay 0,0045 | B.5 | C.3, C.6 |
| 6 | `BigDecimal` | Số thập phân chính xác. Tạo từ chuỗi, bất biến, có nhiều cách làm tròn | B.6 | C.4, C.6 |
| 7 | Làm tròn | `HALF_UP`, `HALF_EVEN`, `DOWN`. Quy tắc làm tròn là quy định nghiệp vụ | B.7 | C.4 |
| 8 | Tiền ở ngân hàng thật | VND không có đơn vị lẻ. Công thức tính lãi theo quy định NHNN | B.8 | C.6 |
| 9 | Wrapper, autoboxing | `int` ↔ `Integer` tự đổi qua lại. Bẫy: `==` và `null` | B.9 | C.5 |
| 10 | `if`, `for`, mảng | Cú pháp giống C/PHP, khác Python | B.10 | C.6 |

---

# Phần B. Lý thuyết

> Đọc hết phần này trước khi sang Phần C. Mỗi mục kết thúc bằng một dòng **Tóm lại** để ôn nhanh.

## B.1. Biến và khai báo kiểu

So sánh cùng một việc ở 3 ngôn ngữ:

```python
so_du = 1000000          # Python: không khai báo kiểu
so_du = "một triệu"      # vẫn chạy, giờ so_du là chuỗi
```
```php
$soDu = 1000000;         // PHP: không khai báo kiểu
$soDu = "một triệu";     // vẫn chạy
```
```java
long soDu = 1000000;     // Java: kiểu long, cố định suốt đời biến
soDu = "một triệu";      // javac báo lỗi: incompatible types
```

Trong Java, **mỗi biến có một kiểu cố định**. Gán sai kiểu thì `javac` báo lỗi ngay lúc biên dịch (Bài 0, B.4). Với hệ thống tiền bạc, đây là điều tốt: không có chuyện số dư tự nhiên biến thành chuỗi.

### `var`: để trình biên dịch tự suy ra kiểu

```java
var soDu = 1000000L;     // trình biên dịch tự hiểu là long
```
`var` **không** làm Java thành Python. Kiểu vẫn cố định, chỉ là không phải gõ ra. Chỉ dùng `var` cho biến cục bộ trong hàm, và khi nhìn vế phải đã rõ kiểu.

### Quy ước đặt tên

| Loại | Quy ước | Ví dụ |
|---|---|---|
| Biến, hàm | camelCase, chữ đầu viết thường | `soDu`, `interestRate`, `calculateInterest()` |
| Class | PascalCase, chữ đầu viết hoa | `InterestDemo`, `BigDecimal` |
| Hằng số | CHỮ_HOA_GẠCH_DƯỚI | `MONTHLY_RATE` |
| Package | chữ thường hết | `vn.io.baohuynh.minibank.lab` |

Python dùng `so_du` (snake_case). Java dùng `soDu` (camelCase). Code trong repo này đặt tên bằng tiếng Anh: `balance`, `interest`, `principal`.

Số dài có thể viết dấu `_` cho dễ đọc: `100_000_000` giống hệt `100000000`. Python cũng có cách viết này.

**Tóm lại:** biến Java có kiểu cố định, sai kiểu thì không biên dịch được. `var` chỉ là viết tắt, kiểu vẫn cố định.

## B.2. Tám kiểu nguyên thủy

Java có đúng 8 kiểu **nguyên thủy** (primitive). Chúng lưu thẳng giá trị, không phải đối tượng.

| Kiểu | Kích thước | Khoảng giá trị | Dùng khi |
|---|---|---|---|
| `byte` | 8 bit | -128 đến 127 | Xử lý dữ liệu nhị phân, file |
| `short` | 16 bit | -32.768 đến 32.767 | Hiếm dùng |
| `int` | 32 bit | khoảng **±2,1 tỷ** (chính xác: -2.147.483.648 đến 2.147.483.647) | Đếm: số lần, số tháng, chỉ số mảng |
| `long` | 64 bit | khoảng ±9,2 × 10¹⁸ | Số lớn: mã giao dịch, mili giây, **số tiền tính bằng đồng** |
| `float` | 32 bit | khoảng 7 chữ số có nghĩa | Hầu như không dùng trong backend |
| `double` | 64 bit | khoảng 15-17 chữ số có nghĩa | Đo đạc, khoa học, thống kê. **Không dùng cho tiền** |
| `char` | 16 bit | Một ký tự Unicode | `'A'`, `'đ'`. Nháy đơn |
| `boolean` | | `true` hoặc `false` | Cờ, điều kiện |

**Hằng số nguyên** viết trong code mặc định là `int`. Số vượt quá 2,1 tỷ phải thêm chữ `L` ở cuối để thành `long`: `3_000_000_000L`. Thiếu `L` thì `javac` báo `integer number too large`.

**Vì sao số tiền VND không dùng `int`:** `int` chỉ chứa được tới khoảng 2,1 tỷ. Một tài khoản doanh nghiệp, một khoản vay mua nhà, hay tổng tiền gửi của một chi nhánh đều vượt con số này rất dễ. Nếu lưu tiền bằng số nguyên thì phải dùng `long`. Còn MiniBank dùng `BigDecimal` (B.6, B.8).

So với Python: `int` của Python **không có giới hạn**, số lớn bao nhiêu cũng được. Java thì có giới hạn cứng theo kiểu.

**Tóm lại:** đếm dùng `int`, số lớn dùng `long`, `double` không dùng cho tiền. Số vượt 2,1 tỷ phải có `L` ở cuối.

## B.3. Kiểu tham chiếu và `null`

Mọi kiểu **không** nằm trong 8 kiểu ở B.2 đều là **kiểu tham chiếu** (reference type): `String`, `BigDecimal`, `Integer`, mảng, và mọi class do mình viết như `Main`, `InterestDemo`.

| | Kiểu nguyên thủy | Kiểu tham chiếu |
|---|---|---|
| Biến chứa gì | Chính giá trị: `5` | **Địa chỉ** của đối tượng nằm ở nơi khác trong bộ nhớ |
| Có thể là `null` không | Không | Có. `null` nghĩa là "không trỏ tới đối tượng nào" |
| Có hàm để gọi không | Không: `5.length()` là sai | Có: `"MiniBank".length()` |
| Tên kiểu | Viết thường: `int`, `long` | Viết hoa chữ đầu: `String`, `BigDecimal` |

```java
long soDu = 1000;                              // biến chứa số 1000
BigDecimal tien = new BigDecimal("1000");      // biến chứa địa chỉ của một đối tượng BigDecimal
String ten = null;                             // chưa trỏ tới chuỗi nào
ten.length();                                  // lỗi lúc chạy: NullPointerException
```

**`NullPointerException`** (NPE) là lỗi lúc chạy hay gặp nhất trong Java: gọi hàm trên một biến đang là `null`. Bài 3 sẽ học kỹ về bộ nhớ, heap, stack và tham chiếu. Ở bài này chỉ cần nhớ: biến kiểu tham chiếu có thể là `null`, kiểu nguyên thủy thì không.

So với Python: trong Python **mọi thứ** đều là đối tượng, kể cả số `5`. Java tách riêng 8 kiểu nguyên thủy cho nhanh.

**Tóm lại:** 8 kiểu nguyên thủy chứa giá trị. Mọi kiểu khác chứa địa chỉ, có thể là `null`, và gọi hàm trên `null` thì gặp `NullPointerException`.

## B.4. Đổi kiểu, chia số nguyên, tràn số

### Đổi kiểu tự động và ép kiểu

- **Từ kiểu nhỏ sang kiểu lớn** (`int` → `long` → `double`): Java tự đổi, vì không mất dữ liệu.
  ```java
  int i = 5;
  long l = i;      // được
  double d = i;    // được, d = 5.0
  ```
- **Từ kiểu lớn sang kiểu nhỏ**: `javac` không cho, vì có thể mất dữ liệu. Phải **ép kiểu** (cast) bằng cách ghi kiểu trong ngoặc:
  ```java
  int back = l;          // lỗi: possible lossy conversion from long to int
  int back2 = (int) l;   // được, mình tự chịu trách nhiệm
  int x = (int) 3.99;    // x = 3, phần thập phân bị CẮT BỎ, không làm tròn
  ```

### Chia số nguyên

| Phép tính | Java | Python 3 |
|---|---|---|
| `10 / 3` | `3` (hai số nguyên thì kết quả là số nguyên, cắt bỏ phần lẻ) | `3.3333333333333335` |
| `10 / 3.0` | `3.3333333333333335` | `3.3333333333333335` |
| `1 / 0` | Lỗi lúc chạy: `ArithmeticException: / by zero` | `ZeroDivisionError` |
| `1.0 / 0` | `Infinity`, **không báo lỗi** | `ZeroDivisionError` |

Phép `/` của Java với hai số nguyên giống phép `//` của Python. Đây là nguồn bug quen thuộc khi tính phần trăm: `45 / 100` ra `0`.

### Tràn số (overflow)

Khi kết quả vượt giới hạn của kiểu, Java **không báo lỗi** mà quay vòng sang số âm:
```java
int soDu = 2_000_000_000;
soDu + 500_000_000          // ra -1794967296, không báo lỗi gì
```

Với tiền, tràn số là thảm họa: số dư 2,5 tỷ bỗng thành âm 1,79 tỷ. Hai cách phòng:
- Dùng kiểu đủ lớn: `long` hoặc `BigDecimal`.
- Dùng `Math.addExact(a, b)`: nếu tràn thì ném lỗi `ArithmeticException: integer overflow` thay vì im lặng ra số sai.

**Tóm lại:** kiểu nhỏ sang kiểu lớn thì tự đổi, ngược lại phải ép kiểu và ép kiểu số thực sang số nguyên là cắt bỏ chứ không làm tròn. Hai số nguyên chia nhau ra số nguyên. Tràn số không báo lỗi, chỉ ra số sai.

## B.5. Vì sao `double` tính sai

### Gốc rễ: máy tính lưu số ở hệ nhị phân

Ở hệ thập phân, 1/3 không viết chính xác được: 0,3333... kéo dài mãi, phải cắt ở đâu đó. Ở hệ nhị phân (hệ 2), **0,1 cũng không viết chính xác được**:

```
0,1 (thập phân) = 0,0001100110011001100110011... (nhị phân, lặp mãi)
```

`double` chỉ có 64 bit, nên phải cắt và làm tròn về số nhị phân gần nhất. Số thật sự được lưu khi viết `0.1` là:
```
0.1000000000000000055511151231257827021181583404541015625
```
Còn `0.0045` (lãi suất 0,45%) được lưu thành:
```
0.004499999999999999659994198708545809495262801647186279296875
```
Hai con số này anh sẽ tự in ra được ở C.4.

### Hậu quả

| Hiện tượng | Ví dụ | Kết quả |
|---|---|---|
| Phép tính "đơn giản" ra số lạ | `0.1 + 0.2` | `0.30000000000000004` |
| So sánh bằng `==` sai | `0.1 + 0.2 == 0.3` | `false` |
| Sai số cộng dồn | Cộng `0.1` mười lần | `0.9999999999999999` |
| Kết quả tiền in ra xấu | `100_000_000 * 0.0045` | `449999.99999999994` |
| Số lớn in ra dạng khoa học | `double x = 105535676;` | `1.05535676E8` |
| **Làm tròn sai, lệch tiền** | `12_345_000 * 0.0045` đáng lẽ là `55552.5` | `55552.49999999999`, làm tròn ra **55552** thay vì **55553** |

### Khi nào `double` làm lệch tiền VND

Tiền VND là số nguyên, nên sai số cực nhỏ của `double` (khoảng phần triệu tỷ) thường biến mất khi làm tròn đến đồng. **Nhưng** có một chỗ nguy hiểm: khi kết quả đúng rơi **đúng vào ranh giới `,5`**.

Ví dụ: lãi 0,45%/tháng trên gốc 12.345.000 đ.
- Đúng: 12.345.000 × 0,0045 = **55.552,5** đ → làm tròn lên **55.553** đ.
- `double`: ra `55552.49999999999` → làm tròn xuống **55.552** đ.
- **Lệch 1 đồng.**

1 đồng nghe thì nhỏ. Nhưng MiniBank có 50.000 khách, tính lãi mỗi tháng, thì có hàng nghìn sổ bị lệch. Đến bước **đối soát** (so tổng tiền lãi đã trả với tổng tiền lãi đúng), con số không khớp, và kiểm toán sẽ hỏi. Với ngoại tệ có đơn vị lẻ như USD (cent), lỗi này còn xảy ra thường xuyên hơn nhiều.

**Quy tắc nghề:** tiền và lãi suất **không bao giờ** dùng `double` hay `float`.

So với Python: `float` của Python chính là `double` của Java, nên Python cũng in `0.1 + 0.2` ra `0.30000000000000004`. Python giải quyết bằng `decimal.Decimal`, Java bằng `BigDecimal`.

**Tóm lại:** `double` lưu số ở hệ nhị phân nên 0,1 hay 0,0045 không chính xác. Sai số nhỏ, nhưng đủ làm phép so sánh sai và làm tròn lệch ở ranh giới `,5`. Tiền thì dùng `BigDecimal`.

## B.6. `BigDecimal`

`java.math.BigDecimal` lưu số ở **hệ thập phân**, nên `0.1` là đúng `0.1`. Nó giống `decimal.Decimal` của Python.

### Cấu tạo: giá trị không dấu phẩy + số chữ số sau dấu phẩy

Một `BigDecimal` gồm 2 phần:
- **unscaled value**: dãy chữ số, bỏ dấu phẩy.
- **scale**: số chữ số nằm sau dấu phẩy.

| Số | unscaled value | scale |
|---|---|---|
| `55552.5000` | 555525000 | 4 |
| `55553` | 55553 | 0 |
| `0.0045` | 45 | 4 |

Vì không dùng nhị phân cho phần lẻ, `BigDecimal` không bao giờ có sai số kiểu `double`.

### Tạo `BigDecimal`: luôn từ chuỗi hoặc `valueOf`

| Cách tạo | Kết quả | Dùng không |
|---|---|---|
| `new BigDecimal("0.0045")` | `0.0045` | **Có.** Cách chuẩn |
| `BigDecimal.valueOf(0.0045)` | `0.0045` | Được. Nó đổi `double` thành chuỗi ngắn nhất trước rồi mới tạo |
| `BigDecimal.valueOf(12_345_000L)` | `12345000` | **Có**, với số nguyên kiểu `long` |
| `new BigDecimal(0.0045)` | `0.004499999999999999659994198708545809495262801647186279296875` | **Không bao giờ.** Nó chép nguyên cái sai của `double` vào |

Các hằng có sẵn: `BigDecimal.ZERO`, `BigDecimal.ONE`, `BigDecimal.TEN`.

### Tính toán bằng hàm, không bằng dấu

`BigDecimal` là đối tượng, nên không dùng được `+ - * /`. Phải gọi hàm:

| Phép tính | Viết |
|---|---|
| a + b | `a.add(b)` |
| a − b | `a.subtract(b)` |
| a × b | `a.multiply(b)` |
| a ÷ b | `a.divide(b, scale, RoundingMode.HALF_UP)` |
| So sánh | `a.compareTo(b)`: âm nếu a < b, `0` nếu bằng, dương nếu a > b |
| Làm tròn | `a.setScale(0, RoundingMode.HALF_UP)` |
| Đổi sang `long` | `a.longValueExact()`: ném lỗi nếu còn phần lẻ hoặc quá lớn |

### Bất biến (immutable): kết quả là đối tượng MỚI

`BigDecimal` **không bao giờ thay đổi** sau khi tạo. Mọi hàm `add`, `multiply`... đều **trả về một đối tượng mới**, đối tượng cũ giữ nguyên.

```java
BigDecimal soDu = new BigDecimal("1000");
soDu.add(new BigDecimal("500"));          // SAI: tạo ra 1500 rồi vứt đi, soDu vẫn là 1000
soDu = soDu.add(new BigDecimal("500"));   // ĐÚNG: gán kết quả lại vào biến
```

Đây là bug **phổ biến nhất** với `BigDecimal`: `javac` không báo lỗi, chương trình vẫn chạy, chỉ là tiền không được cộng. Anh sẽ tự gây ra bug này ở C.7.

`String` cũng bất biến như vậy (Bài 3).

### Phép chia phải nói rõ làm tròn thế nào

```java
new BigDecimal("0.065").divide(new BigDecimal("12"))
```
0,065 ÷ 12 = 0,005416666... kéo dài mãi. `BigDecimal` không chịu tự cắt nên ném lỗi:
```
ArithmeticException: Non-terminating decimal expansion; no exact representable decimal result.
```
Cách đúng: nói rõ lấy bao nhiêu chữ số sau dấu phẩy và làm tròn kiểu gì:
```java
BigDecimal.ONE.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP)   // 0.33
```
Mẹo nghề: khi có thể, **nhân trước, chia sau**, và chỉ làm tròn một lần ở cuối.

### `equals` khác `compareTo`

```java
new BigDecimal("2.0").equals(new BigDecimal("2.00"))      // false, vì scale khác nhau (1 và 2)
new BigDecimal("2.0").compareTo(new BigDecimal("2.00"))   // 0, tức là bằng nhau về giá trị
```
**So sánh tiền luôn dùng `compareTo`**, ví dụ kiểm tra đủ số dư: `soDu.compareTo(soTienRut) >= 0`.

### Cái giá phải trả

`BigDecimal` chậm hơn `double` nhiều lần và code dài hơn. Với tiền, chính xác quan trọng hơn tốc độ, nên đánh đổi này luôn đáng.

**Tóm lại:** tạo `BigDecimal` từ chuỗi hoặc `valueOf`, không bao giờ `new BigDecimal(double)`. Nó bất biến nên phải gán lại kết quả. Chia thì phải nói rõ cách làm tròn. So sánh dùng `compareTo`.

## B.7. Làm tròn

`java.math.RoundingMode` quy định cách làm tròn. Ví dụ làm tròn đến đồng (scale 0):

| RoundingMode | Ý nghĩa | 55552,5 | 55552,4 | 55552,6 | -2,5 |
|---|---|---|---|---|---|
| `HALF_UP` | Từ ,5 trở lên thì làm tròn ra xa số 0. Cách học ở trường | 55553 | 55552 | 55553 | -3 |
| `HALF_EVEN` | Đúng ,5 thì làm tròn về số **chẵn** gần nhất. Còn gọi là "banker's rounding" | 55552 | 55552 | 55553 | -2 |
| `HALF_DOWN` | Đúng ,5 thì làm tròn về phía số 0 | 55552 | 55552 | 55553 | -2 |
| `DOWN` | Luôn cắt bỏ phần lẻ (về phía số 0) | 55552 | 55552 | 55552 | -2 |
| `UP` | Có phần lẻ là làm tròn ra xa số 0 | 55553 | 55553 | 55553 | -3 |
| `FLOOR` | Luôn làm tròn xuống (về phía âm vô cùng) | 55552 | 55552 | 55552 | -3 |
| `CEILING` | Luôn làm tròn lên (về phía dương vô cùng) | 55553 | 55553 | 55553 | -2 |
| `UNNECESSARY` | Khẳng định không cần làm tròn. Nếu có phần lẻ thì ném lỗi | lỗi | lỗi | lỗi | lỗi |

**Vì sao có `HALF_EVEN`:** với `HALF_UP`, mọi số ,5 đều bị đẩy lên. Cộng hàng triệu lần thì tổng bị lệch lên một chút. `HALF_EVEN` lúc lên lúc xuống nên tổng cân bằng hơn. Nhiều hệ thống tài chính và chuẩn kế toán dùng cách này.

**Gọi `setScale` mà không nói cách làm tròn:** nếu số có phần lẻ thì ném lỗi `ArithmeticException: Rounding necessary`. Java không tự đoán thay mình.

**Quan trọng:** chọn cách làm tròn nào là **quy định nghiệp vụ**, do ngân hàng quyết định và phải ghi thành văn bản, không phải lập trình viên tự chọn. MiniBank quy định: **lãi làm tròn `HALF_UP` đến đồng, mỗi kỳ tính lãi một lần.**

**Tóm lại:** làm tròn phải chọn rõ `RoundingMode`. `HALF_UP` là cách học ở trường, `HALF_EVEN` cân bằng hơn khi cộng nhiều lần. Chọn cách nào là việc của nghiệp vụ, và phải ghi lại.

## B.8. Tiền trong hệ thống ngân hàng thật

### Đơn vị nhỏ nhất của tiền

- **VND** không có đơn vị nhỏ hơn đồng (hào, xu đã không còn lưu hành). Số tiền VND luôn làm tròn đến đồng, tức là **scale 0**.
- **USD** có cent, tức là **scale 2**. **Lãi suất** thì cần nhiều chữ số hơn, ví dụ `0.0045` có scale 4.

### Hai cách lưu tiền phổ biến

| Cách | Ví dụ | Ưu | Nhược |
|---|---|---|---|
| `BigDecimal` trong Java, kiểu `NUMERIC`/`DECIMAL` trong cơ sở dữ liệu | `new BigDecimal("12345000")` | Chính xác, tính lãi và chia tiện | Chậm hơn, code dài hơn |
| Số nguyên `long` theo đơn vị nhỏ nhất (đồng, cent) | `12345000L` | Nhanh, đơn giản | Nhân lãi suất hay chia vẫn phải đổi sang `BigDecimal`. Dễ nhầm đơn vị khi có nhiều loại tiền |

**MiniBank chọn `BigDecimal`** cho cả số tiền và lãi suất. Từ GĐ2, cột tiền trong PostgreSQL sẽ là kiểu `NUMERIC`.

### Ghi rõ đơn vị của lãi suất

`0.45` là 0,45% hay 45%? Nhầm đơn vị thì tiền lãi sai gấp 100 lần. MiniBank quy ước: **lãi suất lưu dưới dạng tỷ lệ**. 0,45% lưu là `0.0045`, kèm ghi rõ theo tháng hay theo năm.

### Công thức tính lãi theo quy định

Theo Thông tư 14/2017/TT-NHNN của Ngân hàng Nhà nước về phương pháp tính lãi, tiền lãi tiền gửi tính theo **ngày**, cơ sở **365 ngày**:

```
Số tiền lãi = Σ (Số dư thực tế × Số ngày duy trì số dư thực tế × Lãi suất năm) / 365
```

Bài này **đơn giản hóa** để tập trung vào `BigDecimal`: dùng lãi suất **theo tháng** và tính mỗi tháng một lần. Module tiết kiệm ở GĐ2 sẽ làm đúng theo ngày. Văn bản pháp luật có thể đã được sửa đổi, nên khi làm hệ thống thật luôn tra văn bản đang có hiệu lực.

### Lãi nhập gốc

Sổ tiết kiệm kỳ hạn 1 tháng, đến hạn tự tái tục cả gốc lẫn lãi: lãi tháng này được cộng vào số dư, và tháng sau tính lãi trên số dư mới. Đó là **lãi kép**. Bài tập C.6 tính đúng việc này trong 12 tháng.

**Tóm lại:** VND làm tròn đến đồng (scale 0). MiniBank dùng `BigDecimal` cho tiền và lãi suất, lãi suất lưu dạng tỷ lệ (`0.0045`). Lãi thật tính theo ngày trên cơ sở 365 ngày, bài này đơn giản hóa thành theo tháng.

## B.9. Wrapper class và autoboxing

### Wrapper class

Mỗi kiểu nguyên thủy có một class "bọc" tương ứng:

| Nguyên thủy | Wrapper |
|---|---|
| `int` | `Integer` |
| `long` | `Long` |
| `double` | `Double` |
| `boolean` | `Boolean` |
| `char` | `Character` |
| `byte`, `short`, `float` | `Byte`, `Short`, `Float` |

**Vì sao cần:** nhiều chỗ trong Java chỉ nhận đối tượng, không nhận kiểu nguyên thủy. Ví dụ danh sách `List<Integer>` (Bài 5) không viết được thành `List<int>`. Wrapper cũng dùng được khi cần biểu diễn "không có giá trị" bằng `null`.

### Autoboxing và unboxing

Java **tự đổi qua lại** giữa nguyên thủy và wrapper:
```java
Integer a = 5;       // autoboxing: int 5 được tự bọc thành Integer
int b = a;           // unboxing: Integer được tự mở ra thành int
```
Tiện, nhưng có 2 cái bẫy.

### Bẫy 1: so sánh wrapper bằng `==`

```java
Integer x = 127, y = 127;
x == y               // true

Integer m = 128, n = 128;
m == n               // false !
m.equals(n)          // true
```
`==` với kiểu tham chiếu so **địa chỉ**, không so giá trị. Java có sẵn bộ nhớ đệm cho các `Integer` từ -128 đến 127, nên `127` dùng chung một đối tượng và `==` ra `true`. Từ `128` thì mỗi lần là một đối tượng mới, nên `==` ra `false`.

**Quy tắc:** so sánh đối tượng luôn dùng `equals` (hoặc `compareTo` với `BigDecimal`). Bài 3 sẽ học kỹ `==` và `equals`.

### Bẫy 2: unboxing `null`

```java
Integer z = null;
int w = z;           // lỗi lúc chạy: NullPointerException
```
Java phải gọi `z.intValue()` để mở hộp, mà `z` là `null`. Bug này hay gặp khi đọc dữ liệu từ cơ sở dữ liệu: cột không có giá trị trả về `null`, rồi gán vào biến `int`.

**Tóm lại:** wrapper là phiên bản đối tượng của kiểu nguyên thủy, Java tự đổi qua lại (autoboxing). Hai bẫy: so sánh bằng `==` chỉ đúng từ -128 đến 127, và mở hộp `null` thì gặp `NullPointerException`.

## B.10. Cú pháp đủ dùng cho bài này

### `if`

```java
if (diff != 0) {
    line += " | LỆCH " + diff + " đồng";
} else {
    // không làm gì
}
```
Khác Python: điều kiện nằm trong `( )`, khối lệnh nằm trong `{ }`, không có dấu `:`. Phép so sánh `==`, `!=`, `<`, `>=` giống Python. "Và", "hoặc", "phủ định" viết là `&&`, `||`, `!` (Python viết `and`, `or`, `not`).

### Mảng

```java
long[] principals = {10_000_000L, 12_345_000L};   // mảng long có 2 phần tử
principals[0]          // 10000000, chỉ số bắt đầu từ 0
principals.length      // 2
```
Mảng Java có **kích thước cố định** và mọi phần tử **cùng một kiểu**. Muốn danh sách co giãn như `list` của Python thì dùng `ArrayList` (Bài 5).

### `for`

```java
// Kiểu đếm, giống for (i = 1; i <= 12; i++) của PHP
for (int month = 1; month <= 12; month++) {
    System.out.println(month);
}

// Kiểu duyệt từng phần tử, giống "for p in principals:" của Python
for (long p : principals) {
    System.out.println(p);
}
```
`month++` nghĩa là `month = month + 1`. `x += 5` nghĩa là `x = x + 5`.

### Nối chuỗi với số

```java
"Gốc " + 12345000 + " | lãi: " + 55553   // "Gốc 12345000 | lãi: 55553"
```
Chỉ cần một vế là `String` thì cả biểu thức thành nối chuỗi, Java tự gọi `toString()` cho số và `BigDecimal`. Python thì báo lỗi nếu cộng chuỗi với số.

`System.out.println()` không có tham số thì in ra một dòng trống.

### `import`

`BigDecimal` và `RoundingMode` nằm trong package `java.math`, nên đầu file phải có:
```java
import java.math.BigDecimal;
import java.math.RoundingMode;
```
`String`, `System`, `Math`, `Integer` nằm trong `java.lang`, Java tự import sẵn.

**Tóm lại:** `if`, `for`, `{ }`, `;` giống PHP và C. Mảng có kích thước cố định. Một vế là chuỗi thì `+` thành nối chuỗi. Class ngoài `java.lang` phải `import`.

## B.11. `jshell`: thử Java như Python

`jshell` là **REPL** của Java (gõ lệnh, chạy ngay, in kết quả), giống gõ `python` không kèm tên file. Có sẵn trong JDK từ Java 9.

```
jshell> 0.1 + 0.2
$1 ==> 0.30000000000000004
```
- Dòng `jshell>` là chỗ gõ lệnh.
- `$1 ==> ...` là kết quả. `$1` là tên biến tạm `jshell` tự đặt. Số thứ tự trên máy anh có thể khác trong bài, không sao.
- Trong `jshell` được bỏ dấu `;` cuối dòng, và không cần viết class hay `main`.
- `java.math.*` đã được `jshell` import sẵn, gõ thẳng `BigDecimal` là được.

Dùng `jshell` để thử nhanh một ý. Viết chương trình thật thì vẫn dùng file `.java` và Maven.

**Tóm lại:** `jshell` để thử nhanh, giống Python REPL. Thoát bằng `/exit`.

---

# Phần C. Thực hành

> **Quy tắc:** tự gõ, **không copy-paste**. Mọi kết quả trong phần này đều được chạy thật trên JDK 21.0.13 ngày 02/12/2026. Ở `jshell`, số thứ tự `$1`, `$2`... trên máy anh có thể khác, giá trị thì phải giống.

| Bước | Làm gì | Ở đâu | Lý thuyết liên quan |
|---|---|---|---|
| C.1 | Mở `jshell` | Terminal | B.11 |
| C.2 | Thí nghiệm số nguyên: tràn số, chia, ép kiểu | `jshell` | B.2, B.4 |
| C.3 | Thí nghiệm `double` | `jshell` | B.5 |
| C.4 | Thí nghiệm `BigDecimal` và làm tròn | `jshell` | B.6, B.7 |
| C.5 | Thí nghiệm wrapper class | `jshell` | B.3, B.9 |
| C.6 | Viết `InterestDemo` | `core-java/` | B.6 đến B.10 |
| C.7 | Cố tình làm sai với `InterestDemo` | `core-java/` | B.6 |
| C.8 | Commit | Git | Bài 0, B.10 |

## C.1. Mở `jshell`

1. Mở terminal trong VS Code (`` Ctrl+` ``).
2. Chuyển bảng mã để in được tiếng Việt:
   ```powershell
   chcp 65001
   ```
3. Mở `jshell`:
   ```powershell
   jshell
   ```
   Kết quả:
   ```
   |  Welcome to JShell -- Version 21.0.13.1
   |  For an introduction type: /help intro

   jshell>
   ```
4. Gõ từng dòng ở C.2 đến C.5, mỗi dòng xong bấm `Enter`. Gõ sai thì bấm phím mũi tên lên để gọi lại dòng trước rồi sửa.
5. Làm xong thì thoát bằng `/exit`.

## C.2. Thí nghiệm số nguyên

**Làm gì:** tận mắt thấy giới hạn của `int`, phép chia số nguyên và ép kiểu (B.2, B.4).

### 2.1. Giới hạn của `int` và tràn số
```
jshell> Integer.MAX_VALUE
$1 ==> 2147483647

jshell> Integer.MAX_VALUE + 1
$2 ==> -2147483648

jshell> int soDuInt = 2_000_000_000
soDuInt ==> 2000000000

jshell> soDuInt + 500_000_000
$4 ==> -1794967296

jshell> Math.addExact(soDuInt, 500_000_000)
|  Exception java.lang.ArithmeticException: integer overflow
|        at Math.addExact (Math.java:911)
|        at (#5:1)
```
**Nhận xét:** 2 tỷ cộng 500 triệu ra **âm 1,79 tỷ**, không có cảnh báo gì. `Math.addExact` thì ném lỗi ngay. Ở hệ thống tiền, thà báo lỗi còn hơn ra số sai.

### 2.2. Số lớn phải dùng `long` và có chữ `L`
```
jshell> long tien = 3_000_000_000
|  Error:
|  integer number too large
|  long tien = 3_000_000_000;
|              ^

jshell> long tien = 3_000_000_000L
tien ==> 3000000000

jshell> long soDuLong = 2_000_000_000L
soDuLong ==> 2000000000

jshell> soDuLong + 500_000_000
$8 ==> 2500000000
```
**Nhận xét:** dù biến là `long`, số viết trong code mặc định vẫn là `int`, nên 3 tỷ phải có `L`. Đổi sang `long` thì 2 tỷ + 500 triệu ra đúng 2,5 tỷ.

### 2.3. Chia số nguyên và chia cho 0
```
jshell> int a = 10
a ==> 10

jshell> a / 3
$10 ==> 3

jshell> a / 3.0
$11 ==> 3.3333333333333335

jshell> 1 / 0
|  Exception java.lang.ArithmeticException: / by zero
|        at (#12:1)

jshell> 1.0 / 0
$13 ==> Infinity
```
**Nhận xét:** `10 / 3` ra `3` vì hai số nguyên. `1.0 / 0` ra `Infinity`, không báo lỗi gì, nên rất dễ lọt vào dữ liệu.

### 2.4. Đổi kiểu và ép kiểu
```
jshell> int i = 5
i ==> 5

jshell> long l = i
l ==> 5

jshell> double dd = i
dd ==> 5.0

jshell> int back = l
|  Error:
|  incompatible types: possible lossy conversion from long to int
|  int back = l;
|             ^

jshell> int back2 = (int) l
back2 ==> 5

jshell> (int) 3.99
$18 ==> 3
```
**Nhận xét:** `int` → `long` → `double` tự đổi được. Chiều ngược lại phải ép kiểu. `(int) 3.99` ra `3`: **cắt bỏ**, không làm tròn.

## C.3. Thí nghiệm `double`

**Làm gì:** tận mắt thấy `double` tính sai (B.5).

```
jshell> 0.1 + 0.2
$19 ==> 0.30000000000000004

jshell> 0.1 + 0.2 == 0.3
$20 ==> false

jshell> double tong = 0
tong ==> 0.0

jshell> for (int k = 0; k < 10; k++) tong += 0.1;

jshell> tong
tong ==> 0.9999999999999999
```
**Nhận xét:** cộng 0,1 mười lần không ra 1.

Giờ thử với tiền của MiniBank, lãi suất 0,45%/tháng:
```
jshell> 100_000_000 * 0.0045
$24 ==> 449999.99999999994

jshell> 12_345_000 * 0.0045
$25 ==> 55552.49999999999

jshell> Math.round(12_345_000 * 0.0045)
$26 ==> 55552

jshell> double big = 105535676
big ==> 1.05535676E8
```
**Nhận xét:**
- Lãi trên gốc 100 triệu đáng lẽ là đúng 450.000, nhưng `double` ra `449999.99999999994`.
- Lãi trên gốc 12.345.000 đáng lẽ là 55.552,5, làm tròn lên 55.553. `double` ra `55552.49999999999` nên `Math.round` làm tròn xuống thành **55.552**. **Lệch 1 đồng.**
- Số dư 105.535.676 đ in ra thành `1.05535676E8` (tức 1,05535676 × 10⁸), không thể đưa lên sao kê cho khách.

## C.4. Thí nghiệm `BigDecimal`

**Làm gì:** làm lại các phép tính ở C.3 bằng `BigDecimal`, và thử các cách tạo, làm tròn, chia (B.6, B.7).

### 4.1. Tạo từ `double` hay từ chuỗi
```
jshell> new BigDecimal(0.1)
$28 ==> 0.1000000000000000055511151231257827021181583404541015625

jshell> new BigDecimal("0.1")
$29 ==> 0.1

jshell> new BigDecimal("0.1").add(new BigDecimal("0.2"))
$30 ==> 0.3

jshell> new BigDecimal(0.0045)
$31 ==> 0.004499999999999999659994198708545809495262801647186279296875

jshell> new BigDecimal("0.0045")
$32 ==> 0.0045

jshell> BigDecimal.valueOf(0.0045)
$33 ==> 0.0045
```
**Nhận xét:** `new BigDecimal(0.1)` cho thấy con số thật mà `double` đang lưu. Tạo từ chuỗi thì `0.1 + 0.2` ra đúng `0.3`.

### 4.2. Tính lãi và làm tròn
```
jshell> BigDecimal lai = new BigDecimal("12345000").multiply(new BigDecimal("0.0045"))
lai ==> 55552.5000

jshell> lai.setScale(0, RoundingMode.HALF_UP)
$35 ==> 55553

jshell> lai.setScale(0, RoundingMode.HALF_EVEN)
$36 ==> 55552

jshell> lai.setScale(0, RoundingMode.DOWN)
$37 ==> 55552

jshell> lai.setScale(0)
|  Exception java.lang.ArithmeticException: Rounding necessary
|        at BigDecimal.commonNeedIncrement (BigDecimal.java:4997)
|        at BigDecimal.needIncrement (BigDecimal.java:5047)
|        at BigDecimal.divideAndRound (BigDecimal.java:4961)
|        at BigDecimal.setScale (BigDecimal.java:2943)
|        at BigDecimal.setScale (BigDecimal.java:3003)
|        at (#38:1)
```
**Nhận xét:**
- Kết quả nhân là `55552.5000`, chính xác tuyệt đối. Scale là 4 vì 0,0045 có 4 chữ số sau dấu phẩy.
- Cùng một số, 3 cách làm tròn cho 2 kết quả khác nhau. Vì vậy cách làm tròn phải được quy định rõ (B.7).
- Không nói cách làm tròn thì Java ném lỗi chứ không tự đoán.

### 4.3. Bất biến: quên gán lại
```
jshell> BigDecimal soDu = new BigDecimal("1000")
soDu ==> 1000

jshell> soDu.add(new BigDecimal("500"))
$40 ==> 1500

jshell> soDu
soDu ==> 1000

jshell> soDu = soDu.add(new BigDecimal("500"))
soDu ==> 1500
```
**Nhận xét:** `soDu.add(...)` tính ra 1500 nhưng **không sửa `soDu`**. Phải gán lại `soDu = soDu.add(...)`.

### 4.4. Chia phải nói rõ làm tròn
```
jshell> new BigDecimal("0.065").divide(new BigDecimal("12"))
|  Exception java.lang.ArithmeticException: Non-terminating decimal expansion; no exact representable decimal result.
|        at BigDecimal.divide (BigDecimal.java:1783)
|        at (#43:1)

jshell> BigDecimal.ONE.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP)
$44 ==> 0.33
```

### 4.5. `equals` và `compareTo`
```
jshell> new BigDecimal("2.0").equals(new BigDecimal("2.00"))
$45 ==> false

jshell> new BigDecimal("2.0").compareTo(new BigDecimal("2.00"))
$46 ==> 0
```
**Nhận xét:** cùng giá trị 2 nhưng `equals` ra `false` vì scale khác nhau. So sánh tiền luôn dùng `compareTo`.

## C.5. Thí nghiệm wrapper class

**Làm gì:** gặp 2 cái bẫy của autoboxing (B.9).

```
jshell> Integer x = 127, y = 127;
x ==> 127
y ==> 127

jshell> x == y
$49 ==> true

jshell> Integer m = 128, n = 128;
m ==> 128
n ==> 128

jshell> m == n
$51 ==> false

jshell> m.equals(n)
$52 ==> true

jshell> Integer z = null
z ==> null

jshell> int w = z
|  Exception java.lang.NullPointerException: Cannot invoke "java.lang.Integer.intValue()" because "REPL.$JShell$37.z" is null
|        at (#54:1)
```
**Nhận xét:**
- `127 == 127` ra `true`, nhưng `128 == 128` ra `false`. So sánh đối tượng phải dùng `equals`.
- Gán `Integer` đang `null` vào `int` thì gặp `NullPointerException`. Thông báo lỗi nói rõ Java đã gọi `intValue()` để mở hộp. Phần `REPL.$JShell$37` là tên nội bộ của `jshell`, trên máy anh có thể khác.

Gõ `/exit` để thoát `jshell`.

## C.6. Viết `InterestDemo` của MiniBank

**Làm gì:** viết chương trình so sánh tiền lãi tính bằng `double` và bằng `BigDecimal`, rồi tính lãi nhập gốc 12 tháng.

**Vì sao package `lab`:** đây là chương trình thí nghiệm của bài học, chưa phải code nghiệp vụ. Code thí nghiệm của các bài sẽ để trong `vn.io.baohuynh.minibank.lab`, tách khỏi code nghiệp vụ từ Bài 2.

### 6.1. Tạo file
1. Mở VS Code ở thư mục `D:\giabao\minibank\core-java`, đợi **Java: Ready**.
2. Ở khung Explorer, chuột phải vào thư mục `src/main/java/vn/io/baohuynh/minibank`, chọn **New Folder…**, đặt tên `lab`.
3. Chuột phải vào thư mục `lab` vừa tạo, chọn **New File…**, đặt tên `InterestDemo.java`.
4. Dòng đầu tiên phải là `package vn.io.baohuynh.minibank.lab;` (Bài 0, B.6).

### 6.2. Yêu cầu bài

**Nghiệp vụ:**
- Lãi suất: **0,45%/tháng**, lưu dạng tỷ lệ `0.0045` (B.8).
- Quy tắc làm tròn của MiniBank: lãi làm tròn **`HALF_UP` đến đồng** (B.7).

**Phần 1. Lãi 1 tháng của 5 sổ tiết kiệm.** Số tiền gốc lần lượt là:
`10_000_000`, `12_345_000`, `100_000_000`, `25_001_000`, `7_777_000`.

Với mỗi sổ, tính tiền lãi 1 tháng bằng 2 cách:
- **Cách `double`:** `Math.round(gốc * 0.0045)`.
- **Cách `BigDecimal`:** gốc × `0.0045`, rồi làm tròn `HALF_UP` đến đồng.

In mỗi sổ một dòng. Nếu 2 cách cho kết quả khác nhau, thêm ` | LỆCH n đồng` vào cuối dòng, với `n` = kết quả `BigDecimal` trừ kết quả `double`. Cuối cùng in dòng tổng với cùng quy tắc.

**Phần 2. Lãi nhập gốc 12 tháng.** Sổ gốc `100000000`, mỗi tháng: lãi = số dư × `0.0045`, làm tròn `HALF_UP` đến đồng, rồi cộng lãi vào số dư. Chỉ dùng `BigDecimal`. In mỗi tháng một dòng.

**Kết quả phải ra đúng từng ký tự:**
```
Lãi 1 tháng, lãi suất 0.45%/tháng
Gốc 10000000 | double: 45000 | BigDecimal: 45000
Gốc 12345000 | double: 55552 | BigDecimal: 55553 | LỆCH 1 đồng
Gốc 100000000 | double: 450000 | BigDecimal: 450000
Gốc 25001000 | double: 112504 | BigDecimal: 112505 | LỆCH 1 đồng
Gốc 7777000 | double: 34997 | BigDecimal: 34997
Tổng | double: 698053 | BigDecimal: 698055 | LỆCH 2 đồng

Lãi nhập gốc 12 tháng, gốc 100000000
Tháng 1 | lãi: 450000 | số dư: 100450000
Tháng 2 | lãi: 452025 | số dư: 100902025
Tháng 3 | lãi: 454059 | số dư: 101356084
Tháng 4 | lãi: 456102 | số dư: 101812186
Tháng 5 | lãi: 458155 | số dư: 102270341
Tháng 6 | lãi: 460217 | số dư: 102730558
Tháng 7 | lãi: 462288 | số dư: 103192846
Tháng 8 | lãi: 464368 | số dư: 103657214
Tháng 9 | lãi: 466457 | số dư: 104123671
Tháng 10 | lãi: 468557 | số dư: 104592228
Tháng 11 | lãi: 470665 | số dư: 105062893
Tháng 12 | lãi: 472783 | số dư: 105535676
```
Có **một dòng trống** giữa Phần 1 và Phần 2.

### 6.3. Gợi ý (mở dần từng cái, chỉ khi bí)

- **Gợi ý 1, khung chương trình:** một class `InterestDemo` có hàm `main` (Bài 0). Đầu file `import java.math.BigDecimal;` và `import java.math.RoundingMode;` (B.10).
- **Gợi ý 2, dữ liệu:** để 5 số gốc trong một mảng `long[]`, duyệt bằng `for (long p : principals)` (B.10).
- **Gợi ý 3, cách `double`:** `Math.round(p * 0.0045)` trả về `long`.
- **Gợi ý 4, cách `BigDecimal`:** `BigDecimal.valueOf(p).multiply(rate).setScale(0, RoundingMode.HALF_UP)`, với `rate` là `new BigDecimal("0.0045")` (B.6).
- **Gợi ý 5, tính lệch:** `interest.longValueExact() - interestDouble`. Dùng `if (diff != 0)` để quyết định có nối thêm ` | LỆCH ...` không.
- **Gợi ý 6, cộng tổng:** tổng `double` là biến `long`, cộng bằng `+=`. Tổng `BigDecimal` bắt đầu từ `BigDecimal.ZERO` và phải **gán lại**: `total = total.add(interest)` (B.6, bất biến).
- **Gợi ý 7, Phần 2:** `for (int month = 1; month <= 12; month++)`. Trong vòng lặp: tính lãi từ `balance`, rồi `balance = balance.add(interest)`.
- **Gợi ý 8, dòng trống:** `System.out.println();`.

<details>
<summary>Đáp án (chỉ mở khi đã thử quá 30 phút mà vẫn bí)</summary>

```java
package vn.io.baohuynh.minibank.lab;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InterestDemo {
    public static void main(String[] args) {
        long[] principals = {10_000_000L, 12_345_000L, 100_000_000L, 25_001_000L, 7_777_000L};
        double rateDouble = 0.0045;
        // Tạo từ chuỗi, không dùng new BigDecimal(0.0045)
        BigDecimal rate = new BigDecimal("0.0045");

        System.out.println("Lãi 1 tháng, lãi suất 0.45%/tháng");
        long totalDouble = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (long p : principals) {
            long interestDouble = Math.round(p * rateDouble);
            BigDecimal interest = BigDecimal.valueOf(p).multiply(rate).setScale(0, RoundingMode.HALF_UP);
            totalDouble += interestDouble;
            // BigDecimal bất biến: phải gán lại
            total = total.add(interest);
            String line = "Gốc " + p + " | double: " + interestDouble + " | BigDecimal: " + interest;
            long diff = interest.longValueExact() - interestDouble;
            if (diff != 0) {
                line += " | LỆCH " + diff + " đồng";
            }
            System.out.println(line);
        }
        String totalLine = "Tổng | double: " + totalDouble + " | BigDecimal: " + total;
        long totalDiff = total.longValueExact() - totalDouble;
        if (totalDiff != 0) {
            totalLine += " | LỆCH " + totalDiff + " đồng";
        }
        System.out.println(totalLine);

        System.out.println();
        System.out.println("Lãi nhập gốc 12 tháng, gốc 100000000");
        BigDecimal balance = new BigDecimal("100000000");
        for (int month = 1; month <= 12; month++) {
            BigDecimal interest = balance.multiply(rate).setScale(0, RoundingMode.HALF_UP);
            balance = balance.add(interest);
            System.out.println("Tháng " + month + " | lãi: " + interest + " | số dư: " + balance);
        }
    }
}
```
</details>

### 6.4. Biên dịch và chạy
Terminal đứng ở `core-java`:
```powershell
.\mvnw.cmd compile
```
Phải thấy `BUILD SUCCESS`. Rồi chạy:
```powershell
java -cp target/classes vn.io.baohuynh.minibank.lab.InterestDemo
```
So kết quả với 6.2 **từng ký tự**. Tiếng Việt bị lỗi thì chạy `chcp 65001` trước.

Cũng có thể bấm **Run** phía trên hàm `main` trong VS Code.

## C.7. Cố tình làm sai với `InterestDemo`

Làm xong C.6 và kết quả đã đúng, thử 2 lỗi dưới đây. Mỗi lỗi: sửa, `.\mvnw.cmd compile`, chạy lại, so kết quả, rồi **sửa lại cho đúng**.

### 7.1. Tạo lãi suất từ `double`
**Sửa:** `new BigDecimal("0.0045")` thành `new BigDecimal(0.0045)` (bỏ dấu nháy).
**Kết quả Phần 1:**
```
Lãi 1 tháng, lãi suất 0.45%/tháng
Gốc 10000000 | double: 45000 | BigDecimal: 45000
Gốc 12345000 | double: 55552 | BigDecimal: 55552
Gốc 100000000 | double: 450000 | BigDecimal: 450000
Gốc 25001000 | double: 112504 | BigDecimal: 112504
Gốc 7777000 | double: 34997 | BigDecimal: 34996 | LỆCH -1 đồng
Tổng | double: 698053 | BigDecimal: 698052 | LỆCH -1 đồng
```
**Bài học:** `BigDecimal` không tự sửa được cái sai của `double`. Tạo từ `double` thì `rate` thực ra là `0.00449999...`, nên 2 sổ trước đây đúng giờ cũng sai, và sổ 7.777.000 còn sai theo kiểu mới: 34.996 thay vì 34.997. **Lỗi này `javac` không báo, chương trình vẫn chạy.** Chỉ có kiểm tra kết quả (test) mới bắt được.

### 7.2. Quên gán lại kết quả `add`
**Sửa:** trong Phần 2, `balance = balance.add(interest);` thành `balance.add(interest);`.
**Kết quả Phần 2:**
```
Lãi nhập gốc 12 tháng, gốc 100000000
Tháng 1 | lãi: 450000 | số dư: 100000000
Tháng 2 | lãi: 450000 | số dư: 100000000
Tháng 3 | lãi: 450000 | số dư: 100000000
...
```
**Bài học:** `BigDecimal` bất biến. `add` trả về số mới, không sửa `balance`. Khách gửi 12 tháng mà số dư không tăng đồng nào, trong khi `javac` vẫn cho qua.

## C.8. Commit

Theo quy trình ở Bài 0, B.10:
```powershell
cd D:\giabao\minibank
```
```powershell
git status
```
Phải thấy thư mục mới `core-java/src/main/java/vn/io/baohuynh/minibank/lab/`. Không thấy `target/`.
```powershell
git diff
```
`git diff` không hiện file **mới**, chỉ hiện file đã có mà bị sửa. Vì vậy mở `InterestDemo.java` đọc lại một lượt trước khi commit.
```powershell
git add core-java
```
```powershell
git commit -m "feat(core-java): bai 1 - interest demo double vs BigDecimal"
```
```powershell
git push
```

---

# Phần D. Tự kiểm tra

## D.1. Checklist output

- [ ] Đã làm hết thí nghiệm `jshell` ở C.2 đến C.5.
- [ ] `InterestDemo` chạy ra đúng từng ký tự kết quả ở 6.2.
- [ ] Đã làm 2 thí nghiệm ở C.7, và đã sửa lại cho đúng.
- [ ] Trong code không có chỗ nào `new BigDecimal(` mà bên trong là số không có dấu nháy.
- [ ] Mọi chỗ gọi `add`, `multiply`, `setScale` đều gán kết quả vào một biến.
- [ ] `InterestDemo.java` đã lên GitHub.

## D.2. Câu hỏi ôn tập

Tự trả lời thành tiếng, sau đó mới mở đáp án. Đáp án đầy đủ nằm ở mục lý thuyết ghi trong ngoặc.

1. Vì sao không dùng `double` cho tiền? Với tiền VND, khi nào lỗi của `double` thật sự làm lệch tiền? (B.5)
2. `int` khác `Integer` thế nào? (B.3, B.9)
3. Autoboxing là gì? Nêu 2 cái bẫy của nó. (B.9)
4. Vì sao `new BigDecimal(0.0045)` sai? Phải viết thế nào? (B.6)
5. `BigDecimal` bất biến nghĩa là gì? Bug hay gặp nhất do nó là gì? (B.6)
6. So sánh 2 số tiền `BigDecimal` thì dùng `equals` hay `compareTo`? Vì sao? (B.6)
7. `HALF_UP` khác `HALF_EVEN` thế nào? Ai quyết định dùng cách nào? (B.7)
8. Nếu lưu số tiền VND bằng số nguyên, dùng `int` hay `long`? Vì sao? Điều gì xảy ra khi `int` bị tràn? (B.2, B.4)
9. `10 / 3` và `(int) 3.99` trong Java ra bao nhiêu? (B.4)

<details>
<summary>Đáp án gợi ý</summary>

1. `double` lưu số ở hệ nhị phân nên các số như 0,1 hay 0,0045 không được lưu chính xác. Hậu quả: so sánh bằng `==` sai, sai số cộng dồn, in ra số xấu. Với VND, sai số thường biến mất khi làm tròn đến đồng, **trừ khi kết quả đúng rơi vào ranh giới ,5**: ví dụ 12.345.000 × 0,0045 = 55.552,5 nhưng `double` ra 55552,49999… nên làm tròn thành 55.552 thay vì 55.553. Nhân lên hàng chục nghìn sổ thì đối soát không khớp.
2. `int` là kiểu nguyên thủy, chứa thẳng giá trị, không thể là `null`, không có hàm. `Integer` là class bọc `int`, là kiểu tham chiếu, có thể là `null`, có hàm như `equals`, và dùng được trong `List<Integer>`.
3. Autoboxing là Java tự đổi `int` thành `Integer` (và ngược lại là unboxing). Bẫy 1: so sánh 2 `Integer` bằng `==` chỉ đúng từ -128 đến 127, vì ngoài khoảng đó là 2 đối tượng khác nhau. Bẫy 2: mở hộp một `Integer` đang `null` thì gặp `NullPointerException`.
4. Số `0.0045` đã bị `double` lưu sai thành 0,00449999…, `new BigDecimal(double)` chép nguyên cái sai đó vào. Phải viết `new BigDecimal("0.0045")` hoặc `BigDecimal.valueOf(0.0045)`.
5. Sau khi tạo, một `BigDecimal` không bao giờ thay đổi. `add`, `multiply`... trả về đối tượng mới. Bug hay gặp: viết `balance.add(x);` mà không gán lại, số dư không đổi, `javac` không báo lỗi.
6. Dùng `compareTo`. `equals` so cả scale, nên `2.0` và `2.00` bị coi là khác nhau. `compareTo` chỉ so giá trị.
7. Với số đúng ,5: `HALF_UP` luôn làm tròn ra xa số 0 (55.552,5 → 55.553), `HALF_EVEN` làm tròn về số chẵn gần nhất (55.552,5 → 55.552). `HALF_EVEN` giúp tổng của rất nhiều phép làm tròn không bị lệch về một phía. Cách làm tròn là quy định nghiệp vụ của ngân hàng, phải ghi thành văn bản, không phải lập trình viên tự chọn.
8. Dùng `long`. `int` chỉ chứa tới khoảng 2,1 tỷ, số dư tài khoản hay khoản vay vượt mức này rất dễ. Khi tràn, `int` không báo lỗi mà quay vòng thành số âm: 2 tỷ + 500 triệu ra -1.794.967.296. Muốn bị báo lỗi thì dùng `Math.addExact`.
9. `10 / 3` ra `3`, vì hai số nguyên chia nhau thì kết quả là số nguyên. `(int) 3.99` ra `3`, vì ép kiểu cắt bỏ phần lẻ chứ không làm tròn.
</details>

## D.3. Lỗi hay gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `cannot find symbol ... class BigDecimal` | Thiếu `import java.math.BigDecimal;` ở đầu file |
| `cannot find symbol ... variable RoundingMode` | Thiếu `import java.math.RoundingMode;` |
| `bad operand types for binary operator '*'` | Dùng dấu `*` với `BigDecimal`. Phải dùng `.multiply(...)` |
| `integer number too large` | Số vượt 2,1 tỷ mà thiếu chữ `L` ở cuối |
| `ArithmeticException: Rounding necessary` | Gọi `setScale(0)` mà không có `RoundingMode` |
| `ArithmeticException: Non-terminating decimal expansion` | Gọi `divide` mà không có scale và `RoundingMode` |
| Số dư không tăng | Quên gán lại kết quả `add` (C.7, mục 7.2) |
| Kết quả `BigDecimal` vẫn lệch giống `double` | Tạo `BigDecimal` từ `double` (C.7, mục 7.1) |
| Kết quả `BigDecimal` in ra `55552.5000` thay vì `55553` | Quên `setScale(0, RoundingMode.HALF_UP)` |
| `The declared package ... does not match` | File không nằm trong thư mục `lab`, hoặc dòng `package` sai |
| `Could not find or load main class` | Gõ thiếu `.lab` trong tên đầy đủ, hoặc chưa `compile` |
| Tiếng Việt in ra thành `?` | Chạy `chcp 65001` trước |

---

# Phần E. Nộp bài

1. Commit và đẩy `InterestDemo.java` theo C.8.
2. Đánh dấu `[x]` cho Bài 1 trong [tiến độ](../../tien-do.md), thêm một dòng vào nhật ký. Chạy `git diff` đọc lại rồi mới commit.
3. Báo em để em chạy lại bài và hỏi thêm 2-3 câu.

---

# Phụ lục 1. Bảng lệnh tra nhanh

### `jshell`

| Lệnh | Làm gì |
|---|---|
| `jshell` | Mở `jshell` |
| `/exit` | Thoát |
| `/vars` | Xem các biến đã tạo |
| `/list` | Xem các dòng đã gõ |
| `/reset` | Xóa hết, làm lại từ đầu |
| Phím mũi tên lên | Gọi lại dòng trước |
| `Tab` | Gợi ý tên hàm. Ví dụ gõ `lai.set` rồi bấm `Tab` |

### `BigDecimal`

| Việc | Viết |
|---|---|
| Tạo từ chuỗi | `new BigDecimal("0.0045")` |
| Tạo từ `long` | `BigDecimal.valueOf(12_345_000L)` |
| Hằng số | `BigDecimal.ZERO`, `BigDecimal.ONE`, `BigDecimal.TEN` |
| Cộng, trừ, nhân | `a.add(b)`, `a.subtract(b)`, `a.multiply(b)` |
| Chia | `a.divide(b, 2, RoundingMode.HALF_UP)` |
| Làm tròn đến đồng | `a.setScale(0, RoundingMode.HALF_UP)` |
| So sánh | `a.compareTo(b) > 0`, `== 0`, `< 0` |
| Đổi sang `long` | `a.longValueExact()` |
| Import | `import java.math.BigDecimal;` và `import java.math.RoundingMode;` |

### Số nguyên

| Việc | Viết |
|---|---|
| Giá trị lớn nhất của `int` | `Integer.MAX_VALUE` (2147483647) |
| Số `long` | `3_000_000_000L` |
| Cộng có kiểm tra tràn | `Math.addExact(a, b)` |
| Làm tròn `double` thành `long` | `Math.round(x)` |
| Ép kiểu | `(int) x` |

### Chạy bài
| Lệnh | Làm gì |
|---|---|
| `chcp 65001` | Cho terminal in được tiếng Việt |
| `.\mvnw.cmd compile` | Biên dịch |
| `java -cp target/classes vn.io.baohuynh.minibank.lab.InterestDemo` | Chạy bài |

---

# Phụ lục 2. Thuật ngữ

| Thuật ngữ | Nghĩa | Xem mục |
|---|---|---|
| Kiểu nguyên thủy (primitive) | 8 kiểu có sẵn chứa thẳng giá trị: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean` | B.2 |
| Kiểu tham chiếu (reference) | Mọi kiểu còn lại. Biến chứa địa chỉ của đối tượng | B.3 |
| `null` | Biến kiểu tham chiếu không trỏ tới đối tượng nào | B.3 |
| `NullPointerException` (NPE) | Lỗi lúc chạy khi gọi hàm trên biến đang `null` | B.3, B.9 |
| Ép kiểu (cast) | Đổi kiểu bằng `(int) x`. Từ số thực sang số nguyên thì cắt bỏ phần lẻ | B.4 |
| Tràn số (overflow) | Kết quả vượt giới hạn kiểu, quay vòng thành số sai mà không báo lỗi | B.4 |
| Số thực dấu phẩy động (floating point) | Cách `float`, `double` lưu số ở hệ nhị phân, có sai số | B.5 |
| `BigDecimal` | Class lưu số thập phân chính xác, dùng cho tiền | B.6 |
| Scale | Số chữ số sau dấu phẩy của một `BigDecimal` | B.6 |
| Bất biến (immutable) | Đối tượng không thay đổi sau khi tạo, mọi phép tính trả về đối tượng mới | B.6 |
| `RoundingMode` | Cách làm tròn: `HALF_UP`, `HALF_EVEN`, `DOWN`... | B.7 |
| Banker's rounding | Tên gọi khác của `HALF_EVEN` | B.7 |
| Lãi nhập gốc (lãi kép) | Lãi kỳ này cộng vào số dư để tính lãi kỳ sau | B.8 |
| Đối soát (reconciliation) | So khớp số liệu giữa hai nguồn, ví dụ tổng lãi đã trả và tổng lãi đúng | B.5 |
| Wrapper class | Class bọc kiểu nguyên thủy: `Integer`, `Long`, `Double`... | B.9 |
| Autoboxing, unboxing | Java tự đổi kiểu nguyên thủy sang wrapper và ngược lại | B.9 |
| REPL | Chế độ gõ lệnh, chạy ngay, in kết quả. `jshell` là REPL của Java | B.11 |
