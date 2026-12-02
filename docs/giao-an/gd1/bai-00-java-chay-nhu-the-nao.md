# Bài 0: Java chạy như thế nào

| | |
|---|---|
| **Giai đoạn** | GĐ1: Java thuần ([giáo án](../gd1-java-thuan.md)) |
| **Bài trước** | Không có, đây là bài đầu tiên |
| **Bài sau** | Bài 1: Biến, kiểu dữ liệu và tiền |
| **Cách học** | Đọc Phần A → đọc hết Phần B (lý thuyết) → làm Phần C (thực hành) → tự kiểm tra ở Phần D → nộp bài ở Phần E |

## Mục lục

- [Phần A. Trước khi học](#phần-a-trước-khi-học)
  - [A.1. Điều kiện đầu vào](#a1-điều-kiện-đầu-vào)
  - [A.2. Output sau bài học](#a2-output-sau-bài-học)
  - [A.3. Bản đồ bài học](#a3-bản-đồ-bài-học)
- [Phần B. Lý thuyết](#phần-b-lý-thuyết)
  - [B.1. Java khác Python, PHP ở đâu](#b1-java-khác-python-php-ở-đâu)
  - [B.2. Đường đi của một chương trình Java](#b2-đường-đi-của-một-chương-trình-java)
  - [B.3. Cấu trúc một chương trình Java và hàm `main`](#b3-cấu-trúc-một-chương-trình-java-và-hàm-main)
  - [B.4. Lỗi biên dịch và lỗi lúc chạy](#b4-lỗi-biên-dịch-và-lỗi-lúc-chạy)
  - [B.5. Bytecode và constructor mặc định](#b5-bytecode-và-constructor-mặc-định)
  - [B.6. Package và thư mục](#b6-package-và-thư-mục)
  - [B.7. Classpath](#b7-classpath)
  - [B.8. Maven](#b8-maven)
  - [B.9. Debug](#b9-debug)
  - [B.10. Quy trình Git trước khi commit](#b10-quy-trình-git-trước-khi-commit)
- [Phần C. Thực hành](#phần-c-thực-hành)
  - [C.1. Kiểm tra môi trường](#c1-kiểm-tra-môi-trường)
  - [C.2. Chạy Java bằng tay](#c2-chạy-java-bằng-tay)
  - [C.3. Cố tình làm sai, đọc thông báo lỗi](#c3-cố-tình-làm-sai-đọc-thông-báo-lỗi)
  - [C.4. Viết `Main.java` của MiniBank](#c4-viết-mainjava-của-minibank)
  - [C.5. Chạy, debug bằng VS Code rồi commit](#c5-chạy-debug-bằng-vs-code-rồi-commit)
- [Phần D. Tự kiểm tra](#phần-d-tự-kiểm-tra)
- [Phần E. Nộp bài](#phần-e-nộp-bài)
- [Phụ lục 1. Chuẩn bị môi trường](#phụ-lục-1-chuẩn-bị-môi-trường)
- [Phụ lục 2. Bảng lệnh tra nhanh](#phụ-lục-2-bảng-lệnh-tra-nhanh)
- [Phụ lục 3. Thuật ngữ](#phụ-lục-3-thuật-ngữ)

---

# Phần A. Trước khi học

## A.1. Điều kiện đầu vào

### Kiến thức nền cần có

| Kiến thức | Cần ở mức nào | Nếu chưa có |
|---|---|---|
| Lập trình bằng một ngôn ngữ bất kỳ (Python, PHP...) | Biết biến, hàm, `if`, vòng lặp, class ở mức cơ bản | Bài này vẫn học được, nhưng phần so sánh với Python/PHP sẽ khó hình dung hơn |
| Dùng terminal (PowerShell) | Biết `cd` để chuyển thư mục, `dir` để xem file, chạy một lệnh rồi đọc kết quả | Xem 5 lệnh cơ bản trong [Phụ lục 2](#phụ-lục-2-bảng-lệnh-tra-nhanh) |
| Git cơ bản | Biết `add`, `commit`, `push` | Mục [B.10](#b10-quy-trình-git-trước-khi-commit) có hướng dẫn đủ dùng cho bài này |

**Không cần biết gì về Java trước.** Bài này bắt đầu từ con số 0.

### Công cụ cần có trên máy

| Công cụ | Dùng để | Kiểm tra bằng lệnh | Nếu chưa có |
|---|---|---|---|
| JDK 21 (Eclipse Temurin) | Biên dịch và chạy Java | `java -version` phải thấy `21` | [Phụ lục 1.1](#p11-cài-jdk-21) |
| VS Code + Extension Pack for Java | Viết code, chạy, debug | Mở file `.java`, thanh trạng thái báo **Java: Ready** | [Phụ lục 1.3](#p13-chọn-phần-mềm-để-code-ide) |
| Git | Lưu và đẩy code lên GitHub | `git --version` | Tải ở git-scm.com |
| Repo MiniBank trên máy | Nơi chứa code của cả khóa học | Có thư mục `D:\giabao\minibank\core-java` | `git clone https://github.com/giabaohb99/minibank.git` |

> Trên máy anh, JDK, Extension Pack và khung project `core-java/` em đã cài sẵn ngày 02/12/2026. Cách làm từng bước được ghi lại ở [Phụ lục 1](#phụ-lục-1-chuẩn-bị-môi-trường) để anh tự làm lại được trên máy khác.

## A.2. Output sau bài học

### Kiến thức: học xong, anh giải thích được

1. Một file `.java` đi qua những bước nào để thành chương trình đang chạy (B.2).
2. JDK, JRE, JVM khác nhau thế nào, và vì sao Java "viết một lần, chạy mọi nơi" (B.2).
3. Vì sao `main` phải là `public static void main(String[] args)` (B.3).
4. Lỗi biên dịch khác lỗi lúc chạy thế nào, mỗi loại cho được 2 ví dụ (B.4).
5. Dòng `public Hello();` trong bytecode từ đâu ra (B.5).
6. Package liên quan gì đến thư mục, và classpath là gì (B.6, B.7).
7. Maven làm gì, file `.class` được đặt ở đâu sau khi build (B.8).

### Kỹ năng: học xong, anh làm được

1. Biên dịch và chạy một chương trình Java bằng tay, không cần IDE.
2. Đọc một thông báo lỗi của `javac` và tìm ra đúng dòng bị lỗi.
3. Build project bằng Maven wrapper và chạy class có package.
4. Đặt breakpoint, dừng chương trình, xem biến trong VS Code.
5. Kiểm tra thay đổi bằng `git diff` trước khi commit.

### Sản phẩm cần nộp

Bài chỉ tính là xong khi có đủ các output sau.

| # | Output | Kiểm bằng cách nào |
|---|---|---|
| 1 | `Hello.java` và `Hello.class` trong thư mục nháp, ví dụ `D:\giabao\tmp` | `java Hello` in ra `Xin chao` |
| 2 | Đã làm đủ 8 thí nghiệm ở C.3 | Nói được lỗi nào báo lúc biên dịch, lỗi nào báo lúc chạy |
| 3 | `core-java/src/main/java/vn/io/baohuynh/minibank/Main.java` do anh tự viết | `java -cp target/classes vn.io.baohuynh.minibank.Main` in **đúng từng ký tự** 2 dòng: `MiniBank khởi động` và `Java version: 21.0.13.1`. Phiên bản lấy từ JVM, không gõ cứng |
| 4 | Đã debug `Main` một lần | Dừng được ở breakpoint, chỉ ra `args` trong khung VARIABLES |
| 5 | Commit đã lên GitHub | Thấy `Main.java` trên https://github.com/giabaohb99/minibank |
| 6 | Cập nhật [tiến độ](../../tien-do.md) | Bài 0 có dấu `[x]`, nhật ký có thêm một dòng |
| 7 | Trả lời các câu hỏi ôn tập ở D.2 | Tự nói thành tiếng bằng lời của mình, không mở đáp án |

## A.3. Bản đồ bài học

Mỗi kiến thức đều có một mục lý thuyết và một mục thực hành. Học đến đâu thì đối chiếu theo bảng này.

| # | Kiến thức | Nói gọn | Lý thuyết | Thực hành |
|---|---|---|---|---|
| 1 | Đường đi của code Java | `.java` → `javac` → bytecode `.class` → JVM chạy | B.2 | C.2 |
| 2 | JDK, JRE, JVM | JVM chạy bytecode. JRE = JVM + thư viện. JDK = JRE + công cụ | B.2 | C.1 |
| 3 | Hàm `main` | Điểm bắt đầu chương trình. Phải `static` vì lúc khởi động chưa có object nào | B.3 | C.2, C.3 (3.8) |
| 4 | Lỗi biên dịch và lỗi lúc chạy | `javac` chặn lỗi cú pháp và lỗi kiểu. Có lỗi phải chạy mới lộ ra | B.4 | C.3 |
| 5 | Bytecode và constructor mặc định | `javap -c` xem được bytecode. `javac` tự thêm constructor khi mình không viết | B.5 | C.2 (2.5) |
| 6 | Package và thư mục | `package a.b.c` phải nằm trong thư mục `a/b/c`. Tên đầy đủ là `a.b.c.Main` | B.6 | C.4 |
| 7 | Classpath | Danh sách thư mục JVM dùng để tìm class. Thiếu thì gặp `ClassNotFoundException` | B.7 | C.4 (4.5) |
| 8 | Maven | Cấu trúc `src/main/java`, `pom.xml`. `mvnw compile` đặt `.class` vào `target/classes` | B.8 | C.4 (4.4) |
| 9 | Debug | Breakpoint, VARIABLES, CALL STACK thay cho việc thêm `println` khắp nơi | B.9 | C.5 (5.2) |
| 10 | Quy trình Git | `git status` → `git diff` → commit → push | B.10 | C.5 (5.3) |

---

# Phần B. Lý thuyết

> Đọc hết phần này trước khi sang Phần C. Mỗi mục kết thúc bằng một dòng **Tóm lại** để ôn nhanh. Mục nào chưa hiểu cũng không sao, sang Phần C làm thật rồi quay lại đọc sẽ dễ hơn.

## B.1. Java khác Python, PHP ở đâu

| | Python | PHP | Java |
|---|---|---|---|
| Cách chạy | `python app.py`, chạy thẳng file nguồn | `php index.php`, chạy thẳng file nguồn | **2 bước**: `javac` biên dịch ra bytecode, sau đó `java` mới chạy |
| Lỗi sai kiểu dữ liệu | Chạy đến dòng đó mới báo | Chạy đến dòng đó mới báo | Báo ngay **lúc biên dịch**, chương trình chưa kịp chạy |
| Khai báo kiểu | Không bắt buộc | Không bắt buộc | **Bắt buộc** (hoặc dùng `var` để trình biên dịch tự suy ra) |
| Đơn vị tổ chức code | Module (file) | File, namespace | **Class**. Mọi dòng code đều phải nằm trong một class |
| Khối code | Thụt đầu dòng | `{ }` | `{ }`. Thụt dòng chỉ để dễ đọc |
| Kết thúc câu lệnh | Xuống dòng | `;` | `;` |
| Chuỗi | `'...'` hoặc `"..."` | `'...'` hoặc `"..."` | Chỉ `"..."`. Nháy đơn `'a'` là **một ký tự** (kiểu `char`) |

**Tóm lại:** Java chặt hơn Python, PHP: phải biên dịch trước, phải khai báo kiểu, mọi thứ nằm trong class. Đổi lại, rất nhiều lỗi bị bắt trước khi chương trình chạy.

## B.2. Đường đi của một chương trình Java

```
 Hello.java  --(javac)-->  Hello.class  --(java)-->  JVM chạy chương trình
 (mã nguồn)                (bytecode)                (máy ảo Java)
```

1. **Viết mã nguồn** trong file `.java`. Đây là thứ con người đọc được.
2. **Biên dịch** bằng `javac`. Kết quả là file `.class` chứa **bytecode**, một dạng lệnh trung gian. Bytecode không phải mã máy của Windows hay Linux.
3. **Chạy** bằng `java`. Lệnh này khởi động **JVM**. JVM đọc bytecode và thực thi.

### JDK, JRE, JVM, JIT

| Thành phần | Gồm những gì | Dùng để |
|---|---|---|
| **JVM** (Java Virtual Machine) | Máy ảo chạy bytecode | Chạy file `.class` |
| **JRE** (Java Runtime Environment) | JVM + thư viện chuẩn (`String`, `System`, `List`...) | Đủ để **chạy** chương trình Java |
| **JDK** (Java Development Kit) | JRE + công cụ phát triển (`javac`, `javap`, `jshell`...) | Đủ để **viết và biên dịch**. Máy anh đã cài **JDK 21** |

Thêm một khái niệm: **JIT** (Just-In-Time compiler). Khi chương trình chạy, JVM tìm những đoạn code chạy nhiều lần rồi dịch chúng ra mã máy thật để chạy nhanh hơn. Vì vậy Java khởi động hơi chậm, nhưng chạy càng lâu càng nhanh. Đây là một lý do Java hợp với server chạy liên tục như hệ thống ngân hàng.

### Vì sao "viết một lần, chạy mọi nơi"

Mỗi hệ điều hành có một bản JVM riêng: JVM cho Windows, JVM cho Linux, JVM cho macOS. Cả ba đều hiểu **cùng một bytecode**. Vì vậy file `Hello.class` biên dịch trên Windows mang sang Linux vẫn chạy được, không phải biên dịch lại.

**Tóm lại:** `javac` biến `.java` thành bytecode `.class`, JVM chạy bytecode. JDK có đủ cả hai, JRE chỉ để chạy. Bytecode giống nhau trên mọi hệ điều hành.

## B.3. Cấu trúc một chương trình Java và hàm `main`

### Đọc từng chữ

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Xin chao");
    }
}
```

| Chữ | Nghĩa |
|---|---|
| `public class Hello` | Một class tên `Hello`. Class `public` thì **tên file phải trùng tên class đến từng chữ hoa, chữ thường**: `Hello.java` |
| `public` | Ai cũng gọi được. JVM gọi `main` từ bên ngoài class nên `main` phải là `public` |
| `static` | Thuộc về class chứ không thuộc về object. JVM gọi `main` mà không cần tạo `new Hello()` trước |
| `void` | Không trả về giá trị gì |
| `main` | Tên cố định. JVM tìm đúng hàm tên này để bắt đầu chạy |
| `String[] args` | Mảng tham số truyền từ dòng lệnh, tương tự `sys.argv` của Python |
| `System.out.println` | In ra màn hình rồi xuống dòng. `System` là class, `out` là đối tượng in ra màn hình, `println` là hàm in |

### Vì sao `main` phải là `static`

Hiểu `static` trước:
- Hàm `static` thuộc về **class**. Gọi thẳng bằng tên class: `Hello.main(args)`.
- Hàm không có `static` thuộc về **object**. Phải tạo object trước rồi mới gọi: `new Hello().main(args)`.

Khi gõ `java Hello`, JVM chỉ mới **nạp class `Hello`** vào bộ nhớ. Lúc đó **chưa có object `Hello` nào**. Nếu `main` không `static`, JVM không có object để gọi hàm. Vì vậy `main` phải là `static`.

So với Python và PHP:
```python
class Hello:
    def main(self): ...      # cần object: Hello().main()
    @staticmethod
    def run(): ...           # gọi thẳng: Hello.run()
```
```php
class Hello {
    public function main() {}          // cần object: (new Hello())->main()
    public static function run() {}    // gọi thẳng: Hello::run()
}
```
`static` trong Java giống `@staticmethod` trong Python và `static function` trong PHP.

**Bỏ `static` thì lỗi lúc nào?** Lúc **chạy**, không phải lúc biên dịch. Với `javac`, `public void main(String[] args)` vẫn là một hàm bình thường, đúng cú pháp. Chỉ đến khi `java Hello` thì JVM mới phát hiện không gọi được. Anh sẽ tự thấy ở thí nghiệm 3.8 (C.3).

> Từ Java 25, `main` được phép không có `static`. Khi đó JVM tự tạo object rồi mới gọi `main`. Dự án này dùng Java 21 nên vẫn bắt buộc có `static`, và câu phỏng vấn "vì sao main phải static" vẫn được hỏi rất nhiều.

**Tóm lại:** mọi code nằm trong class, tên file trùng tên class. `main` phải `public` để JVM gọi được từ ngoài, và `static` vì lúc khởi động chưa có object nào.

## B.4. Lỗi biên dịch và lỗi lúc chạy

| | Lỗi biên dịch (compile-time) | Lỗi lúc chạy (runtime) |
|---|---|---|
| Ai phát hiện | `javac` | JVM (`java`) |
| Khi nào | Trước khi chương trình chạy | Khi chương trình đang chạy |
| Có tạo ra file `.class` không | Không | Có, vì biên dịch đã thành công |
| Ví dụ | Thiếu `;`, gõ sai tên hàm, sai kiểu dữ liệu, tên class khác tên file | Thiếu `static` ở `main`, gọi sai tên class, không tìm thấy class (sai classpath) |

**Vì sao điều này quan trọng:** với Python, gần như mọi lỗi chỉ lộ ra khi chạy đến đúng dòng đó. Có những lỗi nằm trong một nhánh `if` ít khi chạy, nên vài tháng sau mới nổ ra trên production. Java chặn được phần lớn các lỗi này ngay lúc biên dịch.

**Nhưng biên dịch được chưa chắc đã đúng.** Thí nghiệm 3.8 cho thấy code đúng cú pháp vẫn có thể lỗi lúc chạy. Đó là lý do từ Bài 2 mình luôn viết test.

### Cách đọc một thông báo lỗi của `javac`

```
Hello.java:3: error: ';' expected        <- tên file : số dòng : nội dung lỗi
        System.out.println("Xin chao")    <- dòng bị lỗi
                                      ^   <- dấu ^ chỉ đúng vị trí lỗi
1 error                                   <- tổng số lỗi
```

Ba thông báo lỗi biên dịch hay gặp nhất:

| Thông báo | Nghĩa |
|---|---|
| `';' expected` | Thiếu dấu `;` |
| `cannot find symbol` | Gõ sai tên (biến, hàm, class) hoặc quên `import`. Dòng `location` cho biết `javac` đã đi tìm ở đâu |
| `class X is public, should be declared in a file named X.java` | Tên class và tên file không khớp |

**Tóm lại:** `javac` báo lỗi thì chưa có file `.class`, phải sửa xong mới chạy được. JVM báo lỗi thì code đã biên dịch, nhưng có vấn đề khi chạy. Đọc lỗi `javac` theo thứ tự: tên file, số dòng, nội dung, vị trí dấu `^`.

## B.5. Bytecode và constructor mặc định

### Xem bytecode bằng `javap`

`javap -c Hello` dịch ngược file `Hello.class` thành dạng đọc được:

```
Compiled from "Hello.java"
public class Hello {
  public Hello();
    Code:
       0: aload_0
       1: invokespecial #1                  // Method java/lang/Object."<init>":()V
       4: return

  public static void main(java.lang.String[]);
    Code:
       0: getstatic     #7                  // Field java/lang/System.out:Ljava/io/PrintStream;
       3: ldc           #13                 // String Xin chao
       5: invokevirtual #15                 // Method java/io/PrintStream.println:(Ljava/lang/String;)V
       8: return
}
```

Một dòng `println` trong mã nguồn thành 4 lệnh bytecode:

| Lệnh | Làm gì |
|---|---|
| `getstatic` | Lấy `System.out` |
| `ldc` | Nạp chuỗi `"Xin chao"` |
| `invokevirtual` | Gọi hàm `println` |
| `return` | Kết thúc hàm |

JVM chạy đúng các lệnh này, và bytecode giống nhau trên mọi hệ điều hành.

### `public Hello();` từ đâu ra

Trong file `.java` chỉ có một hàm `main`, nhưng bytecode có **hai** hàm. Hàm thứ hai là `public Hello();`.

- Hàm trùng tên class và không có kiểu trả về gọi là **constructor**. Nó chạy mỗi khi tạo object bằng `new Hello()`.
- Muốn tạo được object thì class phải có ít nhất một constructor.
- Nếu class **không khai báo** constructor nào, `javac` tự sinh một **constructor mặc định**: rỗng, không có tham số.
- Nếu class **đã khai báo** ít nhất một constructor, `javac` **không sinh** nữa.

Đọc 3 dòng bytecode của constructor này:
- `aload_0`: nạp `this`, tức object đang được tạo.
- `invokespecial ... Object."<init>"`: gọi constructor của lớp cha `Object`. Mọi class Java đều ngầm kế thừa `Object`, kể cả khi không viết `extends Object`. `<init>` là tên nội bộ của constructor trong bytecode.
- `return`: kết thúc.

So với Python và PHP: constructor giống `__init__` trong Python và `__construct` trong PHP. Khác ở chỗ Python không viết `__init__` thì dùng luôn hàm của lớp `object`, còn Java sinh hẳn một hàm thật vào file `.class`.

**Bài 2 sẽ gặp lại:** khi viết `Account(String id)`, constructor mặc định biến mất, và `new Account()` sẽ báo lỗi biên dịch.

**Tóm lại:** file `.class` không phải bản dịch y nguyên file `.java`, vì `javac` có thêm code vào, ví dụ constructor mặc định. Dùng `javap -c` để xem.

## B.6. Package và thư mục

```java
package vn.io.baohuynh.minibank;
```

- **Package** là "họ" của class, giống namespace trong PHP. Package dùng để nhóm các class liên quan và tránh trùng tên.
- Quy ước đặt tên theo **tên miền đảo ngược**: `baohuynh.io.vn` thành `vn.io.baohuynh`. Tên miền là duy nhất nên package không trùng với code của người khác.
- **Package phải khớp với thư mục chứa file:** package `vn.io.baohuynh.minibank` thì file phải nằm trong `vn/io/baohuynh/minibank/`.
- **Tên đầy đủ** (fully qualified name) của class gồm package và tên class: `vn.io.baohuynh.minibank.Main`. Class có package thì phải gọi bằng tên đầy đủ khi chạy.
- Class không có dòng `package` (như `Hello`) thuộc "package mặc định". Chỉ dùng để thử, không dùng trong project thật.

**Viết sai package thì sao:** VS Code gạch đỏ và báo `The declared package "vn.minibank" does not match the expected package "vn.io.baohuynh.minibank"`. Maven vẫn biên dịch được, nhưng đặt file `.class` vào `target/classes/vn/minibank/`, tức là sai chỗ, nên lệnh chạy sẽ không tìm thấy class.

**Tóm lại:** package = thư mục. Tên đầy đủ của class = package + tên class.

## B.7. Classpath

**Classpath** (`-cp`) là danh sách thư mục và file `.jar` mà JVM dùng để tìm class.

Khi chạy `java vn.io.baohuynh.minibank.Main`, JVM làm 2 việc:
1. Đổi tên đầy đủ thành đường dẫn: `vn\io\baohuynh\minibank\Main.class`.
2. Tìm đường dẫn đó **tính từ gốc của từng mục trong classpath**.

Nếu không truyền `-cp`, classpath mặc định là **thư mục hiện tại** (`.`).

Ví dụ khi đứng ở thư mục `core-java`:

| Lệnh | Đường dẫn JVM tìm | Có file không |
|---|---|---|
| `java vn.io.baohuynh.minibank.Main` | `core-java\vn\io\baohuynh\minibank\Main.class` | Không, báo `ClassNotFoundException` |
| `java -cp target/classes vn.io.baohuynh.minibank.Main` | `core-java\target\classes\vn\io\baohuynh\minibank\Main.class` | Có, Maven đặt ở đây |

**Vì sao bài `Hello` không cần `-cp`:** `Hello` không có package, và `Hello.class` nằm ngay trong thư mục hiện tại. Classpath mặc định `.` tìm thấy luôn.

So với Python: classpath giống `sys.path` / biến môi trường `PYTHONPATH`. Import một module không nằm trong `sys.path` thì Python báo `ModuleNotFoundError`. Hai lỗi này cùng một bản chất.

**Trong thực tế:** gặp `ClassNotFoundException` hoặc `NoClassDefFoundError` thì kiểm tra classpath trước tiên. Ở dự án thật, lỗi này xuất hiện khi file `.jar` thiếu thư viện hoặc Docker image đóng gói sai. Đây là câu phỏng vấn hay gặp.

**Tóm lại:** classpath là nơi JVM tìm class. Mặc định chỉ tìm ở thư mục hiện tại. Class nằm chỗ khác thì phải chỉ bằng `-cp`.

## B.8. Maven

### Maven làm gì

Maven là **công cụ build** của Java. Nó làm 4 việc:
- Tải thư viện, tương tự `pip` của Python hay `composer` của PHP.
- Biên dịch code, tức là gọi `javac` thay cho mình.
- Chạy test.
- Đóng gói thành file `.jar`.

### Cấu trúc chuẩn của một project Maven

Project Maven nào cũng theo đúng quy ước này:

```
core-java/
├── pom.xml              Khai báo project: Java 21, thư viện JUnit 5
├── mvnw, mvnw.cmd       Maven wrapper: tự tải Maven, không cần cài riêng
├── .mvn/wrapper/        Cấu hình wrapper (phiên bản Maven)
├── src/main/java/       Code chính
├── src/test/java/       Code test
└── target/              Kết quả build (không commit)
```

### `pom.xml`

File khai báo project, giống `requirements.txt` + `setup.py` của Python, hay `composer.json` của PHP. Trong `core-java/pom.xml` có 3 ý chính:
- `<maven.compiler.release>21</maven.compiler.release>`: biên dịch cho Java 21.
- Thư viện `junit-jupiter` với `<scope>test</scope>`: chỉ dùng khi chạy test, không đóng gói vào sản phẩm.
- Hai plugin `maven-compiler-plugin` (biên dịch) và `maven-surefire-plugin` (chạy test), có ghim phiên bản cụ thể.

### Maven wrapper (`mvnw`)

Script tự tải đúng phiên bản Maven (3.9.16) về khi chạy lần đầu. Ai clone repo về cũng dùng cùng một phiên bản, không phải cài Maven riêng. Bên Python, việc này giống ghim cứng phiên bản pip/poetry cho cả nhóm.

Trên Windows PowerShell dùng `.\mvnw.cmd`, trên Linux/macOS/Git Bash dùng `./mvnw`.

### Các lệnh Maven dùng trong GĐ1

| Lệnh | Làm gì | Kết quả |
|---|---|---|
| `.\mvnw.cmd compile` | Biên dịch mọi file trong `src/main/java` | File `.class` trong `target/classes`, đúng cây thư mục package |
| `.\mvnw.cmd test` | Biên dịch rồi chạy mọi test trong `src/test/java` | Báo số test đạt, số test lỗi |
| `.\mvnw.cmd clean` | Xóa thư mục `target/` | Build lại từ đầu ở lần sau |

**Tóm lại:** Maven làm hộ `javac`, tải thư viện, chạy test. Code để trong `src/main/java`, test để trong `src/test/java`, kết quả nằm trong `target/classes`.

## B.9. Debug

**Debug** là chạy chương trình rồi cho nó **dừng lại** ở một dòng chọn trước, để xem lúc đó các biến đang có giá trị gì.

| Khái niệm | Nghĩa |
|---|---|
| **Breakpoint** (chấm đỏ) | Dòng mà chương trình sẽ dừng lại khi chạy tới |
| **VARIABLES** | Khung hiện các biến đang có và giá trị của chúng |
| **CALL STACK** | Khung hiện thứ tự các hàm đang được gọi, hàm gọi sau nằm trên. Đây chính là **Stack** sẽ học ở Bài 3 |
| **Step Over** (`F10`) | Chạy dòng hiện tại rồi dừng ở dòng tiếp theo |
| **Step Into** (`F11`) | Đi vào bên trong hàm đang được gọi ở dòng hiện tại |
| **Continue** (`F5`) | Chạy tiếp cho đến breakpoint sau, hoặc đến hết chương trình |

**Vì sao quan trọng:** thêm `print` khắp nơi để dò lỗi (cách hay làm với Python, PHP) vừa chậm vừa phải xóa lại sau đó. Debug cho thấy toàn bộ trạng thái chương trình mà không sửa một dòng code nào. Từ bài sau, khi code chạy sai, **đặt breakpoint và nhìn biến**.

**Tóm lại:** đặt breakpoint, chạy Debug, xem VARIABLES và CALL STACK, đi từng dòng bằng `F10`.

## B.10. Quy trình Git trước khi commit

Năm thói quen dưới đây rút ra từ lần nộp Bài 0 đầu tiên. Đây không phải kiến thức Java, nhưng người review code ở công ty sẽ để ý đúng những chỗ này.

| Thói quen | Vì sao |
|---|---|
| So kết quả với đề **từng ký tự** | Từ Bài 1, test tự động so chuỗi chính xác. Thiếu một dấu cách là test đỏ |
| Ghi chú đặt ở dòng riêng phía trên code, viết ngắn, nói **vì sao** | Ghi chú dài ở cuối dòng khó đọc. Ghi chú đọc lại code thì thừa |
| Thư mục đã có file thì xóa `.gitkeep` | `.gitkeep` chỉ để Git giữ thư mục rỗng |
| **Chạy `git diff` trước mỗi lần commit** | Đọc từng dòng `-` (bị xóa), `+` (thêm vào). Tránh lỡ xóa dòng không định xóa |
| Mỗi commit ghi đúng việc nó làm | Không tạo nhiều commit liền nhau cùng một message. Sửa nhiều lần thì gom lại rồi mới push |

Quy trình chuẩn:
1. `git status`: xem file nào đã đổi.
2. `git diff`: đọc hết các dòng thay đổi.
3. `git add ...`: chọn file đưa vào commit.
4. `git commit -m "loai(pham-vi): viec da lam"`: ví dụ `feat(core-java): bai 0 - main class`. `feat` là thêm tính năng, `fix` là sửa lỗi, `docs` là sửa tài liệu.
5. `git push`: đẩy lên GitHub.

**Tóm lại:** luôn đọc `git diff` trước khi commit, và commit message nói đúng việc đã làm.

---

# Phần C. Thực hành

> **Quy tắc:** tự gõ code, **không copy-paste**. Gõ tay cho quen cú pháp. Mọi kết quả và thông báo lỗi trong phần này đều được chạy thật trên JDK 21.0.13 ngày 02/12/2026, nên trên máy anh sẽ thấy giống hệt.

| Bước | Làm gì | Ở đâu | Lý thuyết liên quan |
|---|---|---|---|
| C.1 | Kiểm tra Java đã cài đúng | Terminal | B.2 |
| C.2 | Chạy Java bằng tay: `javac`, `java`, `javap` | Thư mục nháp | B.2, B.3, B.5 |
| C.3 | Cố tình làm sai 8 kiểu, đọc thông báo lỗi | Thư mục nháp | B.4 |
| C.4 | Viết `Main.java` của MiniBank, chạy bằng Maven | `core-java/` | B.6, B.7, B.8 |
| C.5 | Chạy và debug bằng VS Code, rồi commit | VS Code, Git | B.9, B.10 |

## C.1. Kiểm tra môi trường

**Làm gì:** chắc chắn máy đã nhận JDK 21 trước khi viết code.

1. **Đóng hẳn mọi cửa sổ VS Code rồi mở lại.** VS Code mở từ trước khi cài JDK sẽ không thấy JDK.
2. Mở terminal trong VS Code: menu **Terminal → New Terminal**, hoặc phím tắt `` Ctrl+` `` (phím ` nằm dưới phím Esc). Terminal mặc định là PowerShell.
3. Gõ từng lệnh:
   ```powershell
   java -version
   ```
   Kết quả đúng (3 dòng, quan trọng là chữ `21`):
   ```
   openjdk version "21.0.13.1" 2026-11-17 LTS
   OpenJDK Runtime Environment Temurin-21.0.13.1+2 (build 21.0.13.1+2-LTS)
   OpenJDK 64-Bit Server VM Temurin-21.0.13.1+2 (build 21.0.13.1+2-LTS, mixed mode, sharing)
   ```
   ```powershell
   javac -version
   ```
   Kết quả đúng: `javac 21.0.13.1`

`java` là JVM (có trong JRE), `javac` là trình biên dịch (chỉ có trong JDK). Thấy cả hai nghĩa là máy đã có đủ JDK (B.2).

**Nếu báo `'java' is not recognized`:** xem bảng "Lỗi hay gặp" ở D.3.

## C.2. Chạy Java bằng tay

**Làm gì:** tự đi hết đoạn đường `.java` → `javac` → `.class` → `java` (B.2), không có IDE hay Maven làm hộ.

**Vì sao làm ở thư mục nháp ngoài repo:** `Hello` chỉ là bài thử, không phải code MiniBank. `javac` thả file `.class` ngay cạnh file nguồn, và `Hello` không có `package`, nên để trong `core-java/` sẽ lộn xộn. **Thư mục trống nào cũng được**, ví dụ `D:\giabao\tmp`.

### 2.1. Tạo thư mục và file
1. Trong terminal:
   ```powershell
   mkdir D:\giabao\tmp -Force
   ```
   ```powershell
   cd D:\giabao\tmp
   ```
   ```powershell
   code .
   ```
   Lệnh `code .` mở thư mục hiện tại trong một cửa sổ VS Code mới.
2. Ở khung **Explorer** bên trái, bấm biểu tượng **New File**, đặt tên là **`Hello.java`**.
   - **Chữ H viết hoa.** Tên file phải trùng tên class đến từng chữ hoa, chữ thường (B.3). Windows không phân biệt hoa thường nên rất dễ bị lừa, nhưng `javac` thì có phân biệt.
   - Nếu đã lỡ tạo `hello.java`, đổi tên bằng `Rename-Item hello.java Hello.java`.

### 2.2. Gõ code
Gõ đúng 5 dòng sau. Ý nghĩa từng chữ xem lại ở B.3.
```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Xin chao");
    }
}
```
Lưu file bằng `Ctrl+S`. Trên tab, chấm tròn trắng biến mất nghĩa là đã lưu.

### 2.3. Biên dịch
```powershell
javac Hello.java
```
- Thành công thì **không in gì cả**. Trong Java, im lặng nghĩa là không có lỗi.
- Liệt kê lại thư mục:
  ```powershell
  dir
  ```
  Sẽ thấy thêm file **`Hello.class`**. Đây là bytecode, thứ mà JVM thật sự chạy.

### 2.4. Chạy
```powershell
java Hello
```
Kết quả:
```
Xin chao
```
**Chú ý:** lệnh `java` nhận **tên class**, không nhận tên file. Gõ `java Hello.class` sẽ báo lỗi (thí nghiệm 3.6).

### 2.5. Xem bytecode
```powershell
javap -c Hello
```
So kết quả trên máy với bản trong B.5. Tìm 2 chỗ:
1. Dòng `public Hello();`: constructor mặc định mà `javac` tự thêm vào.
2. 4 lệnh `getstatic`, `ldc`, `invokevirtual`, `return` trong `main`: chính là dòng `println` anh đã gõ.

### 2.6. Cách chạy nhanh (biết để dùng sau)
Từ Java 11 có thể chạy thẳng file nguồn mà không cần `javac`, giống Python:
```powershell
java Hello.java
```
Lệnh này biên dịch trong bộ nhớ rồi chạy luôn, không sinh file `.class`. Tiện để thử nhanh một đoạn code. Còn project thật thì luôn biên dịch trước, giống 2.3.

## C.3. Cố tình làm sai, đọc thông báo lỗi

**Làm gì:** gặp trước 8 lỗi người mới hay gặp nhất, để sau này nhìn là biết. Với mỗi lỗi, để ý nó xảy ra **lúc biên dịch** (`javac` báo) hay **lúc chạy** (`java` báo). Lý thuyết ở B.4.

**Cách làm mỗi thí nghiệm:**
1. Sửa đúng một chỗ theo hướng dẫn.
2. Lưu file.
3. Chạy lệnh tương ứng.
4. So kết quả với bài.
5. **Sửa lại cho đúng**, chạy `javac Hello.java` cho hết lỗi rồi mới sang thí nghiệm sau.

### 3.1. Thiếu dấu `;`
**Sửa:** xóa dấu `;` cuối dòng `println`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: ';' expected
        System.out.println("Xin chao")
                                      ^
1 error
```
**Lúc nào:** biên dịch. **Bài học:** Python không cần `;`, Java thì bắt buộc.

### 3.2. Viết thường chữ `System`
**Sửa:** `System.out` thành `system.out`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: package system does not exist
        system.out.println("Xin chao");
              ^
1 error
```
**Lúc nào:** biên dịch. **Bài học:** Java phân biệt chữ hoa, chữ thường. Quy ước: **tên class viết hoa chữ đầu** (`System`, `String`). Package thì viết thường hết, nên `javac` tưởng `system` là một package.

### 3.3. Gõ sai tên hàm
**Sửa:** `println` thành `printLn`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: cannot find symbol
        System.out.printLn("Xin chao");
                  ^
  symbol:   method printLn(String)
  location: variable out of type PrintStream
1 error
```
**Lúc nào:** biên dịch. **Bài học:** `cannot find symbol` là lỗi gặp nhiều nhất, có nghĩa là gõ sai tên hoặc quên `import`. Dòng `location` cho biết `javac` đã đi tìm ở đâu: trong biến `out` có kiểu `PrintStream`.

### 3.4. Quên đóng nháy kép
**Sửa:** `"Xin chao");` thành `"Xin chao);`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: unclosed string literal
        System.out.println("Xin chao);
                           ^
1 error
```
**Lúc nào:** biên dịch.

### 3.5. Tên class khác tên file
**Sửa:** `public class Hello` thành `public class Hello2`, giữ nguyên tên file. **Chạy:** `javac Hello.java`
```
Hello.java:1: error: class Hello2 is public, should be declared in a file named Hello2.java
public class Hello2 {
       ^
1 error
```
Trường hợp ngược lại: file tên `hello.java` (h thường) nhưng class là `Hello`:
```
hello.java:1: error: class Hello is public, should be declared in a file named Hello.java
public class Hello {
       ^
1 error
```
**Lúc nào:** biên dịch. **Bài học:** class `public` phải nằm trong file trùng tên đến từng chữ.

### 3.6. Chạy bằng tên file thay vì tên class
**Sửa:** không sửa code. **Chạy:** `java Hello.class`
```
Error: Could not find or load main class Hello.class
Caused by: java.lang.ClassNotFoundException: Hello.class
```
**Lúc nào:** chạy. **Bài học:** `java` nhận tên class (`Hello`), không nhận tên file.

### 3.7. Gõ sai hoa thường khi chạy
**Chạy:** `java hello`
```
Error: Could not find or load main class hello
Caused by: java.lang.NoClassDefFoundError: hello (wrong name: Hello)
```
**Lúc nào:** chạy. **Bài học:** trên Windows, JVM vẫn mở được file `Hello.class` vì Windows không phân biệt hoa thường. Nhưng bên trong file ghi tên class là `Hello`, không khớp với `hello` anh gõ, nên báo `wrong name`.

### 3.8. Bỏ chữ `static` ở `main`
**Sửa:** `public static void main` thành `public void main`.
**Chạy:** `javac Hello.java`. **Không có lỗi**, biên dịch thành công, vẫn có `Hello.class`.
**Chạy tiếp:** `java Hello`
```
Error: Main method is not static in class Hello, please define the main method as:
   public static void main(String[] args)
```
**Lúc nào:** **chạy**. Đây là thí nghiệm quan trọng nhất của bài: code đúng cú pháp nên `javac` cho qua, nhưng JVM không chạy được, vì chưa có object nào để gọi `main` (B.3). Làm xong nhớ **thêm lại `static`**.

### Tổng kết C.3

| # | Lỗi | Biên dịch hay chạy |
|---|---|---|
| 3.1 | Thiếu `;` | Biên dịch |
| 3.2 | `system` viết thường | Biên dịch |
| 3.3 | `printLn` sai tên | Biên dịch |
| 3.4 | Thiếu nháy kép | Biên dịch |
| 3.5 | Tên class khác tên file | Biên dịch |
| 3.6 | `java Hello.class` | Chạy |
| 3.7 | `java hello` | Chạy |
| 3.8 | Thiếu `static` | **Chạy**, dù biên dịch thành công |

**Nhận xét:** 5 trên 8 lỗi bị chặn ngay lúc biên dịch. Với Python, cả 8 lỗi này chỉ lộ ra khi chạy đến đúng dòng đó.

## C.4. Viết `Main.java` của MiniBank

**Làm gì:** viết class đầu tiên của MiniBank trong project Maven `core-java/`, rồi để Maven biên dịch thay cho `javac`. Lý thuyết ở B.6, B.7, B.8.

### 4.1. Mở project
1. Trong VS Code: **File → Open Folder…**, chọn `D:\giabao\minibank\core-java`. Phải chọn đúng thư mục `core-java`, vì đây là nơi có `pom.xml`.
2. Đợi thanh trạng thái dưới cùng. Biểu tượng ngọn lửa hoặc `{ }` sẽ quay một lúc, rồi báo **Java: Ready**. Lần đầu mất khoảng 1-2 phút.
3. Nếu VS Code hỏi "Do you trust the authors…", chọn **Yes, I trust**.

### 4.2. Tạo file đúng chỗ
1. Ở khung Explorer, mở lần lượt `src` → `main` → `java` → `vn` → `io` → `baohuynh` → `minibank`. Nếu VS Code gộp lại thành một dòng `vn/io/baohuynh/minibank` thì cứ bấm vào dòng đó.
2. Chuột phải vào thư mục `minibank`, chọn **New File…**, đặt tên `Main.java`.
3. VS Code thường tự điền sẵn khung như sau. Nếu không có thì tự gõ:
   ```java
   package vn.io.baohuynh.minibank;

   public class Main {

   }
   ```
4. **Xóa file `.gitkeep`** trong thư mục này (B.10).

**Thử sai package:** gõ `package vn.minibank;` rồi xem VS Code gạch đỏ thế nào (B.6). Thử xong thì sửa lại cho đúng.

### 4.3. Yêu cầu bài
Khi chạy, chương trình in ra **đúng từng ký tự** 2 dòng:
```
MiniBank khởi động
Java version: 21.0.13.1
```
- Dòng 2 **không được gõ cứng** số `21.0.13.1`. Phải lấy từ JVM đang chạy.
- **Gợi ý 1:** trong `Main`, viết hàm `main` giống như `Hello`.
- **Gợi ý 2:** `System.getProperty("java.version")` trả về một `String` chứa phiên bản Java.
- **Gợi ý 3:** nối chuỗi bằng dấu `+`, giống Python: `"a" + "b"` ra `"ab"`. Để ý dấu cách sau dấu `:`.
- **Gợi ý 4:** gõ `sysout` rồi bấm `Tab`, VS Code sẽ tự điền `System.out.println();`.

<details>
<summary>Đáp án (chỉ mở khi đã thử quá 15 phút mà vẫn bí)</summary>

```java
package vn.io.baohuynh.minibank;

public class Main {
    public static void main(String[] args) {
        System.out.println("MiniBank khởi động");
        // System.getProperty đọc thông tin hệ thống lúc chạy. Ở đây lấy phiên bản Java.
        System.out.println("Java version: " + System.getProperty("java.version"));
    }
}
```
</details>

### 4.4. Biên dịch bằng Maven
Mở terminal trong VS Code (`` Ctrl+` ``). Terminal đã đứng sẵn ở thư mục `core-java`. Chạy:
```powershell
.\mvnw.cmd compile
```
- Lần đầu, Maven tải các plugin về nên in khá nhiều dòng `Downloading...`. Đó là bình thường.
- Hai dòng quan trọng cần tìm:
  ```
  [INFO] Compiling 1 source file with javac [debug release 21] to target\classes
  [INFO] BUILD SUCCESS
  ```
- Kiểm tra file `.class` đã được tạo:
  ```powershell
  dir target\classes\vn\io\baohuynh\minibank
  ```
  Phải thấy `Main.class`.

**So với C.2:** Maven làm đúng việc `javac`, nhưng tự tìm tất cả file trong `src/main/java` và đặt kết quả vào `target/classes` theo đúng cây thư mục package.

### 4.5. Chạy
```powershell
java -cp target/classes vn.io.baohuynh.minibank.Main
```
Kết quả:
```
MiniBank khởi động
Java version: 21.0.13.1
```

**Hai lỗi chạy hay gặp, nên thử để biết (B.7):**

1. Quên `-cp`:
   ```powershell
   java vn.io.baohuynh.minibank.Main
   ```
   ```
   Error: Could not find or load main class vn.io.baohuynh.minibank.Main
   Caused by: java.lang.ClassNotFoundException: vn.io.baohuynh.minibank.Main
   ```
   JVM chỉ tìm ở thư mục hiện tại, mà `Main.class` lại nằm trong `target/classes`. Mở File Explorer tìm `Main.class` để tự thấy đường dẫn thật.

2. Chỉ gõ tên ngắn:
   ```powershell
   java -cp target/classes Main
   ```
   ```
   Error: Could not find or load main class Main
   Caused by: java.lang.ClassNotFoundException: Main
   ```
   Class đã có package thì phải gọi bằng **tên đầy đủ** `vn.io.baohuynh.minibank.Main` (B.6).

**Nếu tiếng Việt bị lỗi** thành `MiniBank kh?i ??ng`: chạy `chcp 65001` trước, rồi chạy lại. Đây là lỗi bảng mã của console Windows, không phải lỗi code.

## C.5. Chạy, debug bằng VS Code rồi commit

### 5.1. Chạy bằng nút bấm
1. Mở `Main.java`. Phía trên dòng `public static void main` có hai chữ nhỏ **Run | Debug**.
2. Bấm **Run**. Kết quả hiện ở khung **Terminal** hoặc **Debug Console** phía dưới.
3. VS Code làm đúng các việc ở 4.4 và 4.5, chỉ là tự động.

### 5.2. Debug
Lý thuyết ở B.9.
1. Rê chuột vào lề trái, cạnh số dòng của dòng `println` thứ hai, bấm vào để hiện **chấm đỏ** (breakpoint).
2. Bấm **Debug** (phía trên `main`). Chương trình chạy rồi **dừng ở dòng có chấm đỏ**, dòng đó được tô vàng.
3. Nhìn khung **Run and Debug** bên trái:
   - **VARIABLES** hiện các biến đang có, ví dụ `args` là một mảng rỗng.
   - **CALL STACK** hiện thứ tự các hàm đang được gọi, hiện chỉ có `main`.
4. Bấm `F10` (Step Over) để chạy dòng tiếp theo. Bấm `F5` (Continue) để chạy đến hết.

### 5.3. Commit và đẩy lên GitHub
Theo đúng quy trình ở B.10. Trong terminal, chuyển về thư mục gốc của repo:
```powershell
cd D:\giabao\minibank
```
Xem file nào đã đổi:
```powershell
git status
```
Phải thấy `Main.java` mới, và `.gitkeep` đã bị xóa. **Không** được thấy thư mục `target/`, vì đã bị `.gitignore` chặn.

Đọc lại từng dòng thay đổi:
```powershell
git diff
```
Chắc chắn mọi thay đổi đều đúng ý rồi mới commit:
```powershell
git add core-java
```
```powershell
git commit -m "feat(core-java): bai 0 - main class"
```
```powershell
git push
```
Mở https://github.com/giabaohb99/minibank để kiểm tra `Main.java` đã lên.

---

# Phần D. Tự kiểm tra

## D.1. Checklist output

- [ ] `java -version` và `javac -version` đều báo 21.
- [ ] Tự chạy được `Hello` bằng `javac` rồi `java`, đã xem và đọc hiểu bytecode bằng `javap -c`.
- [ ] Đã làm đủ 8 thí nghiệm ở C.3, nói được lỗi nào xảy ra lúc biên dịch, lỗi nào xảy ra lúc chạy.
- [ ] `Main` in đúng 2 dòng, khớp đề từng ký tự, phiên bản Java lấy từ JVM chứ không gõ cứng.
- [ ] Chạy được `Main` bằng 2 cách: terminal (`mvnw` + `java -cp`) và nút Run của VS Code.
- [ ] Đã debug được: dừng ở breakpoint, xem VARIABLES và CALL STACK.
- [ ] Đã đọc `git diff` trước khi commit, `Main.java` đã lên GitHub.

## D.2. Câu hỏi ôn tập

Tự trả lời thành tiếng, sau đó mới mở đáp án. Đáp án đầy đủ nằm ở mục lý thuyết ghi trong ngoặc.

1. JDK, JRE, JVM khác nhau thế nào? (B.2)
2. Vì sao Java "viết một lần, chạy mọi nơi"? Nhờ cái gì? (B.2)
3. Vì sao `main` phải là `public static`? Bỏ `static` thì lỗi lúc biên dịch hay lúc chạy? (B.3)
4. Lỗi biên dịch khác lỗi lúc chạy thế nào? Cho 2 ví dụ mỗi loại. (B.4)
5. Classpath là gì? Vì sao `java vn.io.baohuynh.minibank.Main` lại báo lỗi nếu thiếu `-cp target/classes`? (B.7)
6. Mình không viết constructor cho `Hello`, vậy `public Hello();` trong kết quả `javap` từ đâu ra? (B.5)
7. Package liên quan gì đến thư mục? Tên đầy đủ của class `Main` là gì? (B.6)
8. Maven đặt file `.class` ở đâu sau khi chạy `compile`? (B.8)

<details>
<summary>Đáp án gợi ý</summary>

1. JVM chạy bytecode. JRE gồm JVM và thư viện chuẩn, đủ để chạy. JDK gồm JRE và công cụ phát triển như `javac`, `javap`, đủ để viết và biên dịch.
2. Code được biên dịch ra bytecode, không phải mã máy. Mỗi hệ điều hành có JVM riêng để chạy cùng một bytecode đó.
3. `public` để JVM gọi được từ bên ngoài class. `static` vì lúc khởi động JVM mới nạp class, chưa có object nào để gọi hàm. Bỏ `static` thì **biên dịch vẫn qua**, đến lúc chạy mới lỗi (thí nghiệm 3.8).
4. Lỗi biên dịch do `javac` phát hiện trước khi chạy, ví dụ thiếu `;` (3.1), tên class khác tên file (3.5). Lỗi lúc chạy do JVM phát hiện khi đã chạy, ví dụ thiếu `static` (3.8), `java Hello.class` (3.6).
5. Classpath là danh sách thư mục và file `.jar` mà JVM tìm class trong đó. Mặc định JVM chỉ tìm ở thư mục hiện tại, tức là tìm `core-java\vn\io\...\Main.class`, trong khi file thật nằm ở `core-java\target\classes\vn\io\...\Main.class`.
6. `javac` tự thêm một constructor mặc định không có tham số khi class không khai báo constructor nào. Constructor này gọi constructor của `Object`, lớp cha của mọi class trong Java.
7. Package phải khớp với đường dẫn thư mục chứa file. Tên đầy đủ là `vn.io.baohuynh.minibank.Main`.
8. Trong `target/classes`, theo đúng cây thư mục package: `target/classes/vn/io/baohuynh/minibank/Main.class`.
</details>

## D.3. Lỗi hay gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `'java' is not recognized` | Mở terminal **mới**. Vẫn lỗi thì đăng xuất Windows rồi đăng nhập lại |
| VS Code báo không tìm thấy JDK, hoặc terminal trong VS Code không nhận `java` | VS Code đã mở từ trước khi cài JDK. **Đóng hẳn mọi cửa sổ VS Code rồi mở lại** |
| Không thấy chữ **Run \| Debug** trên `main` | Chưa mở đúng thư mục `core-java`, hoặc chưa đợi xong **Java: Ready**. Kiểm tra dòng `package` có khớp thư mục không |
| VS Code gạch đỏ dòng `package` | Package không khớp đường dẫn thư mục (B.6) |
| Tiếng Việt in ra bị lỗi ký tự (`kh?i ??ng`) | Chạy `chcp 65001` trong terminal trước. Đây là lỗi bảng mã của console Windows |
| `Could not find or load main class` | Sai classpath hoặc sai tên đầy đủ của class (B.7, 4.5) |
| `.\mvnw.cmd : The term ... is not recognized` | Terminal không đứng ở thư mục `core-java`. Chạy `cd D:\giabao\minibank\core-java` trước |
| `./mvnw: Permission denied` (Git Bash) | Dùng `.\mvnw.cmd` trong PowerShell |

---

# Phần E. Nộp bài

1. Chạy `git diff`, đọc lại mọi thay đổi (B.10), rồi commit và đẩy `Main.java` (C.5, mục 5.3).
2. Đánh dấu `[x]` cho Bài 0 trong [tiến độ](../../tien-do.md), thêm một dòng vào nhật ký, rồi commit tiếp.
3. Báo em để em xem code và hỏi thêm 2-3 câu như một buổi kiểm tra nhỏ.

---

# Phụ lục 1. Chuẩn bị môi trường

> Trên máy anh, phần này em đã làm sẵn ngày 02/12/2026. Dưới đây ghi lại **từng bước đã làm** để anh hiểu và tự làm lại được trên máy khác, hoặc trên máy công ty.

## P1.1. Cài JDK 21

**Làm gì:** cài bộ công cụ phát triển Java (JDK). Em chọn bản **Eclipse Temurin**: miễn phí, mã nguồn mở, được dùng nhiều nhất. Bản JDK của Oracle có điều khoản giấy phép phức tạp hơn.

**Cách làm:**
1. Mở PowerShell, tìm gói JDK 21 trên winget (trình quản lý phần mềm có sẵn trong Windows 10/11):
   ```powershell
   winget search --id EclipseAdoptium.Temurin.21.JDK
   ```
2. Cài đặt. `-e` là tìm đúng tên gói, `--silent` là cài không hiện cửa sổ:
   ```powershell
   winget install --id EclipseAdoptium.Temurin.21.JDK -e --silent --accept-package-agreements --accept-source-agreements
   ```
   winget tải file `.msi` từ GitHub của Adoptium, kiểm tra mã băm (hash) của file rồi mới cài. JDK được cài vào `C:\Program Files\Eclipse Adoptium\jdk-21...`.
3. Bộ cài tự đặt 2 biến môi trường:
   - `JAVA_HOME` trỏ tới thư mục JDK. Maven, IntelliJ và nhiều công cụ khác đọc biến này để biết JDK nằm ở đâu.
   - `PATH` được thêm `...\bin`, nhờ vậy gõ `java` hay `javac` ở thư mục nào cũng chạy được.
4. **Mở terminal mới** rồi kiểm tra. Terminal đang mở từ trước sẽ không thấy biến môi trường mới.
   ```powershell
   java -version
   ```
   ```powershell
   echo $env:JAVA_HOME
   ```

**Nếu không có winget:** tải file `.msi` ở trang adoptium.net, chọn **JDK 21 - Windows x64**. Khi cài, nhớ tích ô "Set JAVA_HOME variable".

## P1.2. Dựng khung project Maven `core-java/`

**Làm gì:** tạo một project Maven chuẩn để viết code và test trong suốt GĐ1. Có 4 thành phần:

| Thành phần | Vai trò |
|---|---|
| `pom.xml` | Khai báo project: Java 21, thư viện JUnit 5, plugin biên dịch và chạy test |
| `mvnw`, `mvnw.cmd` | Maven wrapper: script tự tải đúng phiên bản Maven về khi chạy lần đầu |
| `.mvn/wrapper/maven-wrapper.properties` | Ghi rõ dùng Maven phiên bản nào (3.9.16) |
| `src/main/java/...`, `src/test/java/...` | Thư mục code chính và code test, theo đúng quy ước của Maven |

**Cách làm:**
1. Tạo thư mục project và thư mục theo package. Package `vn.io.baohuynh.minibank` tương ứng với thư mục `vn/io/baohuynh/minibank`:
   ```powershell
   mkdir core-java\src\main\java\vn\io\baohuynh\minibank, core-java\src\test\java\vn\io\baohuynh\minibank, core-java\.mvn\wrapper
   ```
2. Tải bộ script wrapper chính thức từ **Maven Central**, kho thư viện chính thức của Java, rồi đối chiếu mã SHA-1 để chắc file không bị sửa:
   ```powershell
   curl.exe -LO https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.3.4/maven-wrapper-distribution-3.3.4-only-script.zip
   ```
   ```powershell
   curl.exe -s https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.3.4/maven-wrapper-distribution-3.3.4-only-script.zip.sha1
   ```
   ```powershell
   Get-FileHash maven-wrapper-distribution-3.3.4-only-script.zip -Algorithm SHA1
   ```
   Hai mã phải giống nhau. Mã lúc em làm là `640f7c39ee902b630ada7e77086a6ddb9fceae56`.
3. Giải nén, rồi chép `mvnw` và `mvnw.cmd` vào `core-java/`.
4. Tạo file `core-java/.mvn/wrapper/maven-wrapper.properties` với nội dung:
   ```properties
   wrapperVersion=3.3.4
   distributionType=only-script
   distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.16/apache-maven-3.9.16-bin.zip
   ```
5. Viết `pom.xml`. Mở file [`core-java/pom.xml`](../../../core-java/pom.xml) ra xem, trong đó có chú thích tiếng Việt cho từng phần. Ý nghĩa các phần chính xem ở B.8.
6. Chạy thử. Lần đầu wrapper sẽ tải Maven về thư mục `%USERPROFILE%\.m2\wrapper`:
   ```powershell
   cd core-java
   ```
   ```powershell
   .\mvnw.cmd -v
   ```
   ```powershell
   .\mvnw.cmd test
   ```
   Kết quả `BUILD SUCCESS` là khung đã đúng.

**Cách nhanh hơn ngoài thực tế:** IntelliJ (New Project → Maven), hoặc trang start.spring.io (từ GĐ2), sẽ tạo khung này chỉ bằng vài cú bấm. Ở đây làm tay một lần để hiểu từng file sinh ra để làm gì.

## P1.3. Chọn phần mềm để code (IDE)

| | IntelliJ IDEA Community | VS Code + Extension Pack for Java |
|---|---|---|
| Giá | Miễn phí | Miễn phí |
| Mức hỗ trợ Java | Tốt nhất: gợi ý code, refactor, debug, Maven, chạy test đều sẵn | Đủ dùng, nhẹ, nhưng refactor và debug yếu hơn |
| Công ty Java dùng | Gần như tất cả | Ít |
| Phù hợp khi | Học nghiêm túc, đi phỏng vấn (vòng live coding thường dùng IntelliJ) | Muốn giữ một editor quen thuộc, máy yếu |

**Anh đã chọn VS Code (02/12/2026)**, vì vậy các bài giảng hướng dẫn theo VS Code.

**Cài Extension Pack for Java cho VS Code:**
```powershell
code --install-extension vscjava.vscode-java-pack
```
Gói này gồm Language Support for Java (Red Hat), Debugger, Test Runner, Maven và Project Manager. Mở thư mục `core-java`, đợi thanh trạng thái báo "Java: Ready". Trên hàm `main` sẽ hiện chữ **Run | Debug** để bấm chạy.

**Nếu sau này muốn thử IntelliJ IDEA Community:**
```powershell
winget install --id JetBrains.IntelliJIDEA.Community -e
```
Mở IntelliJ, chọn **Open**, trỏ tới thư mục `core-java`. Đợi góc dưới bên phải chạy xong "Indexing" và "Maven import". Vào **File → Project Structure → SDK** kiểm tra đã chọn JDK 21.

---

# Phụ lục 2. Bảng lệnh tra nhanh

### Terminal (PowerShell)

| Lệnh | Làm gì |
|---|---|
| `cd D:\giabao\minibank` | Chuyển vào thư mục |
| `cd ..` | Lùi ra thư mục cha |
| `dir` | Liệt kê file trong thư mục hiện tại |
| `mkdir ten-thu-muc -Force` | Tạo thư mục (không báo lỗi nếu đã có) |
| `code .` | Mở thư mục hiện tại bằng VS Code |
| `chcp 65001` | Chuyển console sang UTF-8 để in tiếng Việt |

### Java

| Lệnh | Làm gì | Xem mục |
|---|---|---|
| `java -version` | Xem phiên bản JVM | C.1 |
| `javac -version` | Xem phiên bản trình biên dịch | C.1 |
| `javac Hello.java` | Biên dịch ra `Hello.class` | C.2 |
| `java Hello` | Chạy class `Hello` (tên class, không phải tên file) | C.2 |
| `javap -c Hello` | Xem bytecode | B.5, C.2 |
| `java Hello.java` | Biên dịch trong bộ nhớ rồi chạy luôn (Java 11+) | C.2 |
| `java -cp target/classes vn.io.baohuynh.minibank.Main` | Chạy class có package, chỉ rõ classpath | B.7, C.4 |

### Maven (đứng ở thư mục `core-java`)

| Lệnh | Làm gì | Xem mục |
|---|---|---|
| `.\mvnw.cmd -v` | Xem phiên bản Maven và Java | P1.2 |
| `.\mvnw.cmd compile` | Biên dịch code vào `target/classes` | B.8, C.4 |
| `.\mvnw.cmd test` | Biên dịch rồi chạy test | B.8 |
| `.\mvnw.cmd clean` | Xóa `target/` | B.8 |

### Git (đứng ở thư mục gốc repo)

| Lệnh | Làm gì | Xem mục |
|---|---|---|
| `git pull` | Lấy bản mới nhất từ GitHub về | |
| `git status` | Xem file nào đã đổi | B.10 |
| `git diff` | Xem từng dòng thay đổi | B.10 |
| `git add <file>` | Chọn file đưa vào commit | B.10 |
| `git commit -m "..."` | Tạo commit | B.10 |
| `git push` | Đẩy lên GitHub | B.10 |

### VS Code

| Phím, thao tác | Làm gì |
|---|---|
| `` Ctrl+` `` | Mở terminal |
| `Ctrl+S` | Lưu file |
| Gõ `sysout` rồi `Tab` | Điền `System.out.println();` |
| Bấm lề trái cạnh số dòng | Đặt hoặc bỏ breakpoint |
| `F5` | Debug: chạy tiếp |
| `F10` | Debug: chạy dòng tiếp theo |
| `F11` | Debug: đi vào trong hàm |

---

# Phụ lục 3. Thuật ngữ

| Thuật ngữ | Nghĩa | Xem mục |
|---|---|---|
| Biên dịch (compile) | Dịch mã nguồn `.java` thành bytecode `.class` | B.2 |
| Bytecode | Lệnh trung gian trong file `.class`, JVM chạy được, không phụ thuộc hệ điều hành | B.2, B.5 |
| JVM | Máy ảo Java, chạy bytecode | B.2 |
| JRE | JVM + thư viện chuẩn, đủ để chạy | B.2 |
| JDK | JRE + công cụ phát triển, đủ để viết và biên dịch | B.2 |
| JIT | Bộ phận trong JVM dịch đoạn code chạy nhiều thành mã máy để chạy nhanh hơn | B.2 |
| Class | Đơn vị tổ chức code trong Java. Mọi code đều nằm trong class | B.3 |
| Object (đối tượng) | Một thể hiện cụ thể của class, tạo bằng `new` | B.3 |
| `static` | Thuộc về class, gọi được mà không cần object | B.3 |
| Constructor | Hàm trùng tên class, chạy khi tạo object | B.5 |
| Constructor mặc định | Constructor rỗng `javac` tự thêm khi class không khai báo constructor nào | B.5 |
| Package | Nhóm các class, phải khớp với thư mục | B.6 |
| Tên đầy đủ (fully qualified name) | Package + tên class, ví dụ `vn.io.baohuynh.minibank.Main` | B.6 |
| Classpath | Danh sách thư mục và `.jar` mà JVM tìm class trong đó | B.7 |
| Maven | Công cụ build: tải thư viện, biên dịch, chạy test, đóng gói | B.8 |
| `pom.xml` | File khai báo project Maven | B.8 |
| Maven wrapper | Script `mvnw` tự tải đúng phiên bản Maven | B.8 |
| Breakpoint | Dòng mà chương trình sẽ dừng lại khi debug | B.9 |
| Call stack | Thứ tự các hàm đang được gọi | B.9 |
| Lỗi biên dịch | Lỗi `javac` phát hiện trước khi chạy | B.4 |
| Lỗi lúc chạy (runtime) | Lỗi JVM phát hiện khi chương trình đang chạy | B.4 |
