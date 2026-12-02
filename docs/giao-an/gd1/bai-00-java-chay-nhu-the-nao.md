# Bài 0: Java chạy như thế nào

**Mục tiêu:** hiểu đoạn đường từ file `.java` đến lúc chương trình chạy, tự chạy được Java bằng tay, và biết cấu trúc một project Maven.

## Tóm tắt bài (đọc trước khi làm)

### Kiến thức cốt lõi

Bài này xoay quanh 10 ý dưới đây. Đọc lướt bảng trước để biết mình sắp học gì, rồi làm đến bước nào thì quay lại đối chiếu ý tương ứng.

| # | Kiến thức | Nói gọn | Đọc ở | Thực hành ở |
|---|---|---|---|---|
| 1 | Đường đi của code Java | File `.java` được `javac` biên dịch thành bytecode `.class`, rồi JVM chạy bytecode đó | 1.1 | 2.3, 2.4 |
| 2 | JDK, JRE, JVM | JVM chạy bytecode. JRE = JVM + thư viện. JDK = JRE + công cụ (`javac`, `javap`) | 1.2 | Bước 1 |
| 3 | Hàm `main` | `public static void main(String[] args)` là điểm bắt đầu. Phải `static` vì lúc khởi động chưa có object nào | 1.3, Giải thích 1 | 3.8 |
| 4 | Lỗi biên dịch và lỗi lúc chạy | `javac` chặn lỗi cú pháp, lỗi kiểu. Có lỗi phải chạy mới lộ ra | Tổng kết Bước 3 | Bước 3 |
| 5 | Package và thư mục | `package a.b.c` phải nằm trong thư mục `a/b/c`. Gọi class bằng tên đầy đủ `a.b.c.Main` | 1.4 | 4.2, 4.5 |
| 6 | Classpath | Danh sách thư mục JVM dùng để tìm class. Thiếu thì gặp `ClassNotFoundException` | 1.5, Giải thích 2 | 4.5 |
| 7 | Bytecode và constructor mặc định | `javap -c` xem được bytecode. `javac` tự thêm constructor khi mình không viết | 2.5, Giải thích 3 | 2.5 |
| 8 | Maven | Cấu trúc `src/main/java`, `pom.xml`. `mvnw compile` đặt file `.class` vào `target/classes` | 1.6 | 4.4 |
| 9 | Debug | Breakpoint, xem VARIABLES và CALL STACK, thay cho việc thêm `println` khắp nơi | Bước 5, mục 5.2 | Bước 5, mục 5.2 |
| 10 | Quy trình Git | `git status` → `git diff` → commit → push. Đọc lại thay đổi trước khi commit | Giải thích 4 | Bước 5, mục 5.3 |

### Output cần có

Bài chỉ tính là xong khi đủ các output dưới đây.

| # | Output | Kiểm bằng cách nào |
|---|---|---|
| 1 | `Hello.java` và `Hello.class` trong thư mục nháp, ví dụ `D:\giabao\tmp` | `java Hello` in ra `Xin chao` |
| 2 | Đã làm đủ 8 thí nghiệm của Bước 3 | Nói được lỗi nào báo lúc biên dịch, lỗi nào báo lúc chạy |
| 3 | `core-java/src/main/java/vn/io/baohuynh/minibank/Main.java` do anh tự viết | `java -cp target/classes vn.io.baohuynh.minibank.Main` in đúng từng ký tự 2 dòng: `MiniBank khởi động` và `Java version: 21.0.13.1`. Phiên bản lấy từ JVM, không gõ cứng |
| 4 | Đã debug `Main` một lần | Dừng được ở breakpoint, chỉ ra `args` trong VARIABLES |
| 5 | Commit đã lên GitHub | Thấy `Main.java` trên https://github.com/giabaohb99/minibank |
| 6 | Cập nhật [tiến độ](../../tien-do.md) | Bài 0 có dấu `[x]`, nhật ký có thêm một dòng |
| 7 | Trả lời 6 câu ở Phần 4 | Tự nói thành tiếng bằng lời của mình, không mở đáp án |

---

## Phần 0: Chuẩn bị môi trường

> Trên máy anh, phần này em đã làm sẵn ngày 02/12/2026. Dưới đây ghi lại **từng bước đã làm** để anh hiểu và tự làm lại được trên máy khác, hoặc trên máy công ty.

### 0.1. Cài JDK 21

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

### 0.2. Dựng khung project Maven `core-java/`

**Làm gì:** tạo một project Maven chuẩn để viết code và test trong suốt GĐ1. Có 4 thành phần:

| Thành phần | Vai trò |
|---|---|
| `pom.xml` | Khai báo project: Java 21, thư viện JUnit 5, plugin biên dịch và chạy test |
| `mvnw`, `mvnw.cmd` | Maven wrapper: script tự tải đúng phiên bản Maven về khi chạy lần đầu |
| `.mvn/wrapper/maven-wrapper.properties` | Ghi rõ dùng Maven phiên bản nào (3.9.16) |
| `src/main/java/...`, `src/test/java/...` | Thư mục code chính và code test, theo đúng quy ước của Maven |

**Vì sao dùng wrapper:** ai clone repo về cũng chạy cùng một phiên bản Maven, không cần cài gì thêm. Bên Python, việc này giống như ghim cứng phiên bản pip/poetry cho cả nhóm.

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
5. Viết `pom.xml`. Mở file [`core-java/pom.xml`](../../../core-java/pom.xml) ra xem, trong đó có chú thích tiếng Việt cho từng phần. Có 3 ý chính:
   - `<maven.compiler.release>21</maven.compiler.release>`: biên dịch cho Java 21.
   - Thư viện `junit-jupiter` với `<scope>test</scope>`: chỉ dùng khi chạy test, không đóng gói vào sản phẩm.
   - Hai plugin `maven-compiler-plugin` (biên dịch) và `maven-surefire-plugin` (chạy test), có ghim phiên bản cụ thể.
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

### 0.3. Chọn phần mềm để code (IDE)

| | IntelliJ IDEA Community | VS Code + Extension Pack for Java |
|---|---|---|
| Giá | Miễn phí | Miễn phí |
| Mức hỗ trợ Java | Tốt nhất: gợi ý code, refactor, debug, Maven, chạy test đều sẵn | Đủ dùng, nhẹ, nhưng refactor và debug yếu hơn |
| Công ty Java dùng | Gần như tất cả | Ít |
| Phù hợp khi | Học nghiêm túc, đi phỏng vấn (vòng live coding thường dùng IntelliJ) | Muốn giữ một editor quen thuộc, máy yếu |

**Em khuyên dùng IntelliJ** cho Java. VS Code giữ cho Python/PHP và đọc tài liệu.

**Anh đã chọn VS Code (02/12/2026)**, vì vậy từ đây các bài giảng hướng dẫn theo VS Code.

**Cài IntelliJ IDEA Community:**
```powershell
winget install --id JetBrains.IntelliJIDEA.Community -e
```
Mở IntelliJ, chọn **Open**, trỏ tới thư mục `core-java`. Đợi góc dưới bên phải chạy xong "Indexing" và "Maven import". Vào **File → Project Structure → SDK** kiểm tra đã chọn JDK 21.

**Nếu muốn dùng VS Code:**
```powershell
code --install-extension vscjava.vscode-java-pack
```
Gói này gồm Language Support for Java (Red Hat), Debugger, Test Runner, Maven và Project Manager. Mở thư mục `core-java`, đợi thanh trạng thái báo "Java: Ready". Trên hàm `main` sẽ hiện chữ **Run | Debug** để bấm chạy.

---

## Phần 1: Hiểu

### 1.1. Python chạy khác Java chạy thế nào

| | Python | PHP | Java |
|---|---|---|---|
| Chạy | `python app.py`, chạy thẳng file nguồn | `php index.php`, chạy thẳng file nguồn | **2 bước**: `javac` biên dịch ra bytecode, sau đó `java` mới chạy |
| Lỗi sai kiểu dữ liệu | Chạy đến dòng đó mới báo | Chạy đến dòng đó mới báo | Báo ngay **lúc biên dịch**, chương trình chưa kịp chạy |
| Khai báo kiểu | Không bắt buộc | Không bắt buộc | **Bắt buộc** (hoặc dùng `var` để trình biên dịch tự suy ra) |
| Đơn vị tổ chức code | Module (file) | File / namespace | **Class**. Mọi code đều phải nằm trong một class |

### 1.2. JDK, JRE, JVM

```
 Hello.java  --(javac)-->  Hello.class  --(java)-->  JVM chạy chương trình
 (mã nguồn)                (bytecode)                (máy ảo Java)
```

- **JVM (Java Virtual Machine):** máy ảo chạy bytecode. Mỗi hệ điều hành có một bản JVM riêng. Nhờ vậy cùng một file `.class` chạy được trên Windows, Linux, macOS. Đó là ý nghĩa của câu "viết một lần, chạy mọi nơi".
- **JRE (Java Runtime Environment):** JVM cộng với thư viện chuẩn. Chỉ đủ để *chạy*.
- **JDK (Java Development Kit):** JRE cộng với công cụ phát triển (`javac`, `javap`, `jshell`…). Đủ để *viết và biên dịch*. Máy anh vừa cài **JDK 21**.
- **JIT (Just-In-Time compiler):** khi chạy, JVM tìm những đoạn code chạy nhiều lần rồi dịch chúng ra mã máy thật để chạy nhanh hơn. Vì vậy Java khởi động hơi chậm nhưng chạy lâu thì nhanh.

### 1.3. Đọc từng chữ trong `main`

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Xin chao");
    }
}
```

| Chữ | Nghĩa |
|---|---|
| `public class Hello` | Một class tên `Hello`. Class `public` thì **tên file phải trùng tên class**: `Hello.java` |
| `public` | Ai cũng gọi được. JVM phải gọi được `main` nên `main` phải là `public` |
| `static` | Thuộc về class chứ không thuộc về đối tượng. JVM gọi `main` mà không cần tạo `new Hello()` trước |
| `void` | Không trả về giá trị gì |
| `String[] args` | Mảng tham số truyền từ dòng lệnh, tương tự `sys.argv` của Python |
| `System.out.println` | In ra màn hình rồi xuống dòng |

### 1.4. Package và thư mục

```java
package vn.io.baohuynh.minibank;
```

- Package là "họ" của class, viết theo tên miền đảo ngược (`baohuynh.io.vn` thành `vn.io.baohuynh`) để không trùng với code của người khác.
- **Package phải khớp với thư mục chứa file:** `vn/io/baohuynh/minibank/Main.java`.
- Tên đầy đủ của class là `vn.io.baohuynh.minibank.Main`.

### 1.5. Classpath

Khi gõ `java ...`, JVM cần biết tìm file `.class` ở đâu. Danh sách nơi để tìm gọi là **classpath** (`-cp`), tương tự `PYTHONPATH`. Sau này các lỗi kiểu `ClassNotFoundException` đều liên quan đến classpath.

### 1.6. Maven làm gì

Maven là công cụ build của Java:
- Tải thư viện, tương tự `pip` hoặc `composer`.
- Biên dịch code.
- Chạy test.
- Đóng gói thành file `.jar`.

Cấu trúc chuẩn của một project Maven, thư mục nào cũng theo đúng quy ước này:

```
core-java/
├── pom.xml              Khai báo project: Java 21, thư viện JUnit 5
├── mvnw, mvnw.cmd       Maven wrapper: tự tải Maven, không cần cài riêng
├── .mvn/wrapper/        Cấu hình wrapper (phiên bản Maven)
├── src/main/java/       Code chính
├── src/test/java/       Code test
└── target/              Kết quả build (không commit)
```

---

## Phần 2: Làm

> **Quy tắc:** tự gõ code, **không copy-paste**. Gõ tay cho quen cú pháp. Mọi kết quả và thông báo lỗi trong phần này đều được chạy thật trên JDK 21.0.13 ngày 02/12/2026, nên trên máy anh sẽ thấy giống hệt.

Bài này có 5 bước:

| Bước | Làm gì | Ở đâu |
|---|---|---|
| 1 | Kiểm tra Java đã cài đúng | Terminal |
| 2 | Chạy Java bằng tay: `javac`, `java`, `javap` | Thư mục nháp |
| 3 | Cố tình làm sai 8 kiểu, đọc thông báo lỗi | Thư mục nháp |
| 4 | Viết `Main.java` của MiniBank, chạy bằng Maven | `core-java/` |
| 5 | Chạy và debug bằng VS Code, rồi commit | VS Code, Git |

---

### Bước 1: Kiểm tra Java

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

**Nếu báo `'java' is not recognized`:** xem bảng "Lỗi hay gặp" ở Phần 3.

---

### Bước 2: Chạy Java bằng tay

**Làm gì:** tự đi hết đoạn đường `.java` → `javac` → `.class` → `java`, không có IDE hay Maven làm hộ.

**Vì sao làm ở thư mục nháp ngoài repo:** `Hello` chỉ là bài thử, không phải code MiniBank. `javac` thả file `.class` ngay cạnh file nguồn, và `Hello` không có `package`, nên để trong `core-java/` sẽ lộn xộn. **Thư mục trống nào cũng được**, ví dụ `D:\giabao\tmp`.

#### 2.1. Tạo thư mục và file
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
   - **Chữ H viết hoa.** Tên file phải trùng tên class đến từng chữ hoa, chữ thường. Windows không phân biệt hoa thường nên rất dễ bị lừa, nhưng `javac` thì có phân biệt.
   - Nếu đã lỡ tạo `hello.java`, đổi tên bằng `Rename-Item hello.java Hello.java`.

#### 2.2. Gõ code
Gõ đúng 5 dòng sau. Ý nghĩa từng chữ xem lại ở mục 1.3.
```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Xin chao");
    }
}
```
Lưu file bằng `Ctrl+S`. Trên tab, chấm tròn trắng biến mất nghĩa là đã lưu.

**Chú ý cú pháp, khác Python:**
- Khối code nằm trong `{ }`, không dựa vào thụt đầu dòng. Thụt dòng chỉ để dễ đọc.
- Mỗi câu lệnh kết thúc bằng `;`.
- Chuỗi dùng **nháy kép** `"..."`. Nháy đơn `'a'` chỉ dùng cho **một ký tự** (kiểu `char`).

#### 2.3. Biên dịch
```powershell
javac Hello.java
```
- Thành công thì **không in gì cả**. Trong Java, im lặng nghĩa là không có lỗi.
- Liệt kê lại thư mục:
  ```powershell
  dir
  ```
  Sẽ thấy thêm file **`Hello.class`**. Đây là bytecode, thứ mà JVM thật sự chạy.

#### 2.4. Chạy
```powershell
java Hello
```
Kết quả:
```
Xin chao
```
**Chú ý:** lệnh `java` nhận **tên class**, không nhận tên file. Gõ `java Hello.class` sẽ báo lỗi (xem thí nghiệm 3.6).

#### 2.5. Xem bytecode
```powershell
javap -c Hello
```
Kết quả:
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
**Đọc hiểu:**
- **`public Hello();`**: anh không viết constructor, nhưng `javac` tự thêm một constructor mặc định. Constructor này gọi constructor của `Object`, vì mọi class trong Java đều kế thừa từ `Object`.
- **Trong `main` có 4 lệnh bytecode, đúng với một dòng `println`:**
  - `getstatic`: lấy `System.out`.
  - `ldc`: nạp chuỗi `"Xin chao"`.
  - `invokevirtual`: gọi `println`.
  - `return`: kết thúc.
- JVM chạy đúng các lệnh này. Bytecode như nhau trên mọi hệ điều hành.
- Giải thích kỹ về constructor mặc định: xem Giải thích 3 ở Phần 5.

#### 2.6. Cách chạy nhanh (biết để dùng sau)
Từ Java 11 có thể chạy thẳng file nguồn mà không cần `javac`, giống Python:
```powershell
java Hello.java
```
Lệnh này biên dịch trong bộ nhớ rồi chạy luôn, không sinh file `.class`. Tiện để thử nhanh một đoạn code. Còn project thật thì luôn biên dịch trước, giống Bước 2.3.

---

### Bước 3: Cố tình làm sai, đọc thông báo lỗi

**Làm gì:** gặp trước 8 lỗi người mới hay gặp nhất, để sau này nhìn là biết. Với mỗi lỗi, để ý nó xảy ra **lúc biên dịch** (`javac` báo) hay **lúc chạy** (`java` báo).

**Cách làm mỗi thí nghiệm:**
1. Sửa đúng một chỗ theo hướng dẫn.
2. Lưu file.
3. Chạy lệnh tương ứng.
4. So kết quả với bài.
5. **Sửa lại cho đúng**, chạy `javac Hello.java` cho hết lỗi rồi mới sang thí nghiệm sau.

**Cách đọc một lỗi biên dịch:**
```
Hello.java:3: error: ';' expected        <- tên file : số dòng : nội dung lỗi
        System.out.println("Xin chao")    <- dòng bị lỗi
                                      ^   <- dấu ^ chỉ đúng vị trí lỗi
1 error                                   <- tổng số lỗi
```

#### 3.1. Thiếu dấu `;`
**Sửa:** xóa dấu `;` cuối dòng `println`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: ';' expected
        System.out.println("Xin chao")
                                      ^
1 error
```
**Lúc nào:** biên dịch. **Bài học:** Python không cần `;`, Java thì bắt buộc.

#### 3.2. Viết thường chữ `System`
**Sửa:** `System.out` thành `system.out`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: package system does not exist
        system.out.println("Xin chao");
              ^
1 error
```
**Lúc nào:** biên dịch. **Bài học:** Java phân biệt chữ hoa, chữ thường. Quy ước: **tên class viết hoa chữ đầu** (`System`, `String`). Package thì viết thường hết, nên `javac` tưởng `system` là một package.

#### 3.3. Gõ sai tên hàm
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

#### 3.4. Quên đóng nháy kép
**Sửa:** `"Xin chao");` thành `"Xin chao);`. **Chạy:** `javac Hello.java`
```
Hello.java:3: error: unclosed string literal
        System.out.println("Xin chao);
                           ^
1 error
```
**Lúc nào:** biên dịch.

#### 3.5. Tên class khác tên file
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

#### 3.6. Chạy bằng tên file thay vì tên class
**Sửa:** không sửa code. **Chạy:** `java Hello.class`
```
Error: Could not find or load main class Hello.class
Caused by: java.lang.ClassNotFoundException: Hello.class
```
**Lúc nào:** chạy. **Bài học:** `java` nhận tên class (`Hello`), không nhận tên file.

#### 3.7. Gõ sai hoa thường khi chạy
**Chạy:** `java hello`
```
Error: Could not find or load main class hello
Caused by: java.lang.NoClassDefFoundError: hello (wrong name: Hello)
```
**Lúc nào:** chạy. **Bài học:** trên Windows, JVM vẫn mở được file `Hello.class` vì Windows không phân biệt hoa thường. Nhưng bên trong file ghi tên class là `Hello`, không khớp với `hello` anh gõ, nên báo `wrong name`.

#### 3.8. Bỏ chữ `static` ở `main`
**Sửa:** `public static void main` thành `public void main`.
**Chạy:** `javac Hello.java`. **Không có lỗi**, biên dịch thành công.
**Chạy tiếp:** `java Hello`
```
Error: Main method is not static in class Hello, please define the main method as:
   public static void main(String[] args)
```
**Lúc nào:** **chạy**. Đây là thí nghiệm quan trọng nhất của bài: code đúng cú pháp nên `javac` cho qua, nhưng JVM không chạy được. **Bài học:** JVM gọi `main` mà không tạo đối tượng `new Hello()`, vì vậy `main` phải là `static`. Giải thích kỹ: xem Giải thích 1 ở Phần 5.

> Ghi chú: từ Java 25, `main` không cần `static` nữa (tính năng "instance main methods"). Nhưng Java 21 vẫn bắt buộc, và câu hỏi phỏng vấn "vì sao `main` phải static" vẫn được hỏi rất nhiều.

#### Tổng kết Bước 3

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

**Nhận xét:** 5 trên 8 lỗi bị chặn ngay lúc biên dịch. Với Python, cả 8 lỗi này chỉ lộ ra khi chạy đến đúng dòng đó. Đây là lợi thế lớn nhất của ngôn ngữ có kiểu tĩnh như Java.

---

### Bước 4: Viết `Main.java` của MiniBank

**Làm gì:** viết class đầu tiên của MiniBank trong project Maven `core-java/`, rồi để Maven biên dịch thay cho `javac`.

#### 4.1. Mở project
1. Trong VS Code: **File → Open Folder…**, chọn `D:\giabao\minibank\core-java`. Phải chọn đúng thư mục `core-java`, vì đây là nơi có `pom.xml`.
2. Đợi thanh trạng thái dưới cùng. Biểu tượng ngọn lửa hoặc `{ }` sẽ quay một lúc, rồi báo **Java: Ready**. Lần đầu mất khoảng 1-2 phút.
3. Nếu VS Code hỏi "Do you trust the authors…", chọn **Yes, I trust**.

#### 4.2. Tạo file đúng chỗ
1. Ở khung Explorer, mở lần lượt `src` → `main` → `java` → `vn` → `io` → `baohuynh` → `minibank`. Nếu VS Code gộp lại thành một dòng `vn/io/baohuynh/minibank` thì cứ bấm vào dòng đó.
2. Chuột phải vào thư mục `minibank`, chọn **New File…**, đặt tên `Main.java`.
3. VS Code thường tự điền sẵn khung như sau. Nếu không có thì tự gõ:
   ```java
   package vn.io.baohuynh.minibank;

   public class Main {

   }
   ```
4. **Xóa file `.gitkeep`** trong thư mục này. File đó chỉ để Git giữ thư mục rỗng, giờ thư mục đã có `Main.java` nên không cần nữa.

**Dòng `package` phải khớp với đường dẫn thư mục:** `vn/io/baohuynh/minibank/` tương ứng với `vn.io.baohuynh.minibank`. Thử gõ sai thành `package vn.minibank;` xem: VS Code sẽ gạch đỏ và báo `The declared package "vn.minibank" does not match the expected package "vn.io.baohuynh.minibank"`. Còn Maven thì vẫn biên dịch được, nhưng đặt file `.class` vào `target/classes/vn/minibank/`, tức là sai chỗ, và lệnh chạy ở 4.5 sẽ không tìm thấy class. Thử xong thì sửa lại cho đúng.

#### 4.3. Yêu cầu bài
Khi chạy, chương trình in ra đúng 2 dòng:
```
MiniBank khởi động
Java version: 21.0.13.1
```
- Dòng 2 **không được gõ cứng** số `21.0.13.1`. Phải lấy từ JVM đang chạy.
- **Gợi ý 1:** trong `Main`, viết hàm `main` giống như `Hello`.
- **Gợi ý 2:** `System.getProperty("java.version")` trả về một `String` chứa phiên bản Java.
- **Gợi ý 3:** nối chuỗi bằng dấu `+`, giống Python: `"a" + "b"` ra `"ab"`.
- **Gợi ý 4:** gõ `sysout` rồi bấm `Tab`, VS Code sẽ tự điền `System.out.println();`.

<details>
<summary>Đáp án (chỉ mở khi đã thử quá 15 phút mà vẫn bí)</summary>

```java
package vn.io.baohuynh.minibank;

public class Main {
    public static void main(String[] args) {
        System.out.println("MiniBank khởi động");
        System.out.println("Java version: " + System.getProperty("java.version"));
    }
}
```
</details>

#### 4.4. Biên dịch bằng Maven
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

**So với Bước 2:** Maven làm đúng việc `javac`, nhưng tự tìm tất cả file trong `src/main/java` và đặt kết quả vào `target/classes` theo đúng cây thư mục package.

#### 4.5. Chạy
```powershell
java -cp target/classes vn.io.baohuynh.minibank.Main
```
Kết quả:
```
MiniBank khởi động
Java version: 21.0.13.1
```

**Hai lỗi chạy hay gặp, nên thử để biết:**

1. Quên `-cp`:
   ```powershell
   java vn.io.baohuynh.minibank.Main
   ```
   ```
   Error: Could not find or load main class vn.io.baohuynh.minibank.Main
   Caused by: java.lang.ClassNotFoundException: vn.io.baohuynh.minibank.Main
   ```
   JVM chỉ tìm class trong thư mục hiện tại, mà `Main.class` lại nằm trong `target/classes`. `-cp` (classpath) dùng để chỉ cho JVM biết chỗ tìm. Giải thích kỹ: xem Giải thích 2 ở Phần 5.

2. Chỉ gõ tên ngắn:
   ```powershell
   java -cp target/classes Main
   ```
   ```
   Error: Could not find or load main class Main
   Caused by: java.lang.ClassNotFoundException: Main
   ```
   Class đã có package thì phải gọi bằng **tên đầy đủ** `vn.io.baohuynh.minibank.Main`.

**Nếu tiếng Việt bị lỗi** thành `MiniBank kh?i ??ng`: chạy `chcp 65001` trước, rồi chạy lại. Đây là lỗi bảng mã của console Windows, không phải lỗi code.

---

### Bước 5: Chạy, debug bằng VS Code rồi commit

#### 5.1. Chạy bằng nút bấm
1. Mở `Main.java`. Phía trên dòng `public static void main` có hai chữ nhỏ **Run | Debug**.
2. Bấm **Run**. Kết quả hiện ở khung **Terminal** hoặc **Debug Console** phía dưới.
3. VS Code làm đúng các việc ở Bước 4.4 và 4.5, chỉ là tự động.

#### 5.2. Debug, kỹ năng quan trọng nhất
1. Rê chuột vào lề trái, cạnh số dòng của dòng `println` thứ hai, bấm vào để hiện **chấm đỏ**. Chấm đỏ là breakpoint.
2. Bấm **Debug** (phía trên `main`). Chương trình chạy rồi **dừng ở dòng có chấm đỏ**, dòng đó được tô vàng.
3. Nhìn khung **Run and Debug** bên trái:
   - **VARIABLES** hiện các biến đang có, ví dụ `args` là một mảng rỗng.
   - **CALL STACK** hiện thứ tự các hàm đang được gọi, hiện chỉ có `main`. Đây chính là **Stack** sẽ học ở Bài 3.
4. Bấm `F10` (Step Over) để chạy dòng tiếp theo. Bấm `F5` (Continue) để chạy đến hết.

> Từ bài sau, khi code chạy sai, **đặt breakpoint và nhìn biến** thay vì thêm `println` khắp nơi.

#### 5.3. Commit và đẩy lên GitHub
Trong terminal, chuyển về thư mục gốc của repo:
```powershell
cd D:\giabao\minibank
```
Xem đã thay đổi gì:
```powershell
git status
```
Phải thấy `Main.java` mới, và `.gitkeep` đã bị xóa. **Không** được thấy thư mục `target/`, vì đã bị `.gitignore` chặn.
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

## Phần 3: Kiểm

- [ ] `java -version` và `javac -version` đều báo 21.
- [ ] Tự chạy được `Hello` bằng `javac` rồi `java`, đã xem và đọc hiểu bytecode bằng `javap -c`.
- [ ] Đã làm đủ 8 thí nghiệm ở Bước 3, nói được lỗi nào xảy ra lúc biên dịch, lỗi nào xảy ra lúc chạy.
- [ ] `Main` in đúng 2 dòng, khớp đề từng ký tự, phiên bản Java lấy từ JVM chứ không gõ cứng.
- [ ] Chạy được `Main` bằng 2 cách: terminal (`mvnw` + `java -cp`) và nút Run của VS Code.
- [ ] Đã debug được: dừng ở breakpoint, xem VARIABLES và CALL STACK.
- [ ] `Main.java` đã lên GitHub.

### Lỗi hay gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `'java' is not recognized` | Mở terminal **mới**. Vẫn lỗi thì đăng xuất Windows rồi đăng nhập lại |
| VS Code báo không tìm thấy JDK, hoặc terminal trong VS Code không nhận `java` | VS Code đã mở từ trước khi cài JDK. **Đóng hẳn mọi cửa sổ VS Code rồi mở lại** |
| Không thấy chữ **Run \| Debug** trên `main` | Chưa mở đúng thư mục `core-java`, hoặc chưa đợi xong **Java: Ready**. Kiểm tra dòng `package` có khớp thư mục không |
| VS Code gạch đỏ dòng `package` | Package không khớp đường dẫn thư mục (xem mục 4.2) |
| Tiếng Việt in ra bị lỗi ký tự (`kh?i ??ng`) | Chạy `chcp 65001` trong terminal trước. Đây là lỗi bảng mã của console Windows |
| `Could not find or load main class` | Sai classpath hoặc sai tên đầy đủ của class (xem mục 4.5) |
| `.\mvnw.cmd : The term ... is not recognized` | Terminal không đứng ở thư mục `core-java`. Chạy `cd D:\giabao\minibank\core-java` trước |
| `./mvnw: Permission denied` (Git Bash) | Dùng `.\mvnw.cmd` trong PowerShell |

---

## Phần 4: Hỏi (tự trả lời thành tiếng, sau đó mới mở đáp án)

1. JDK, JRE, JVM khác nhau thế nào?
2. Vì sao Java "viết một lần, chạy mọi nơi"? Nhờ cái gì?
3. Vì sao `main` phải là `public static`?
4. Lỗi biên dịch khác lỗi lúc chạy thế nào? Cho 2 ví dụ từ Bước 3.
5. Classpath là gì? Vì sao `java vn.io.baohuynh.minibank.Main` lại báo lỗi nếu thiếu `-cp target/classes`?
6. Mình không viết constructor cho `Hello`, vậy `public Hello();` trong kết quả `javap` từ đâu ra?

<details>
<summary>Đáp án gợi ý</summary>

1. JVM chạy bytecode. JRE gồm JVM và thư viện chuẩn, đủ để chạy. JDK gồm JRE và công cụ phát triển như `javac`, `javap`, đủ để viết và biên dịch.
2. Code được biên dịch ra bytecode, không phải mã máy. Mỗi hệ điều hành có JVM riêng để chạy cùng một bytecode đó.
3. `public` để JVM gọi được từ bên ngoài class. `static` để JVM gọi được mà không cần tạo đối tượng trước. Ví dụ ở thí nghiệm 3.8: biên dịch qua nhưng chạy thì lỗi.
4. Lỗi biên dịch do `javac` phát hiện trước khi chạy, ví dụ thiếu `;` (3.1) hay tên class khác tên file (3.5). Lỗi lúc chạy do JVM phát hiện khi đã chạy, ví dụ thiếu `static` (3.8) hay sai tên class (3.6). Java chặn được nhiều lỗi ở bước biên dịch hơn Python.
5. Classpath là danh sách thư mục và file `.jar` mà JVM sẽ tìm class trong đó. Mặc định JVM chỉ tìm ở thư mục hiện tại, mà `Main.class` lại nằm trong `target/classes`.
6. `javac` tự thêm một constructor mặc định không có tham số khi class không khai báo constructor nào. Constructor này gọi constructor của `Object`, class cha của mọi class trong Java.
</details>

Đáp án ở trên chỉ là bản rút gọn. Câu 3, 5, 6 có giải thích chi tiết ở Phần 5 ngay dưới đây (Giải thích 1, 2, 3).

---

## Phần 5: Giải thích chi tiết (tổng hợp sau buổi kiểm tra Bài 0)

Phần này viết thêm sau buổi kiểm tra ngày 02/12/2026. Cả 3 câu hỏi dưới đây đều đã có thí nghiệm ở Phần 2, nhưng lúc kiểm tra lại là 3 câu khó trả lời nhất. Mỗi câu gồm 4 phần: thí nghiệm để tự kiểm chứng, câu trả lời, giải thích vì sao, so sánh với Python/PHP. Cuối mỗi câu có một ý rút ra để dùng cho các bài sau.

> **Cách học phần này:** đừng đọc thẳng câu trả lời. Chạy thí nghiệm trước, đoán kết quả, rồi mới đọc phần giải thích để đối chiếu. Mỗi thí nghiệm mất khoảng 2 phút. Làm trong thư mục nháp `D:\giabao\tmp`, nơi đã có `Hello.java` từ Bước 2.

### Giải thích 1: Bỏ `static` khỏi `main` thì lỗi lúc nào? Vì sao `main` phải là `static`?

**Thí nghiệm (giống 3.8):**
1. Mở `Hello.java` và xóa chữ `static`, để còn `public void main(String[] args)`. Lưu file.
2. Biên dịch:
   ```powershell
   javac Hello.java
   ```
   Không báo lỗi gì, và vẫn tạo ra `Hello.class`.
3. Chạy:
   ```powershell
   java Hello
   ```
   ```
   Error: Main method is not static in class Hello, please define the main method as:
      public static void main(String[] args)
   ```
4. Thêm lại chữ `static` rồi lưu file.

**Trả lời:** lỗi xảy ra **lúc chạy**, không phải lúc biên dịch.

**Vì sao `javac` vẫn cho qua:** `javac` chỉ kiểm tra cú pháp và kiểu dữ liệu. Với nó, `public void main(String[] args)` là một hàm bình thường và đúng cú pháp. `javac` không quan tâm hàm này có được dùng làm điểm bắt đầu chương trình hay không.

**Vì sao JVM không chạy được:**
- `java Hello` bắt đầu bằng việc JVM nạp class `Hello` vào bộ nhớ. Lúc đó **chưa có object `Hello` nào** được tạo.
- Hàm `static` thuộc về **class**. JVM gọi thẳng `Hello.main(args)` được, không cần object.
- Hàm không có `static` thuộc về **object**, phải gọi kiểu `obj.main(args)`. Chưa có `obj` thì JVM không biết gọi vào đâu.

**So với Python và PHP:**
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

**Còn `public` thì sao:** JVM gọi `main` từ bên ngoài class `Hello`. Nếu `main` không `public`, JVM không được phép gọi.

**Ý rút ra:** code biên dịch được chưa chắc đã chạy đúng. Có những lỗi phải đến lúc chạy mới lộ ra. Vì vậy từ Bài 2 mình luôn viết test, thay vì chỉ nhìn thấy biên dịch xanh là yên tâm.

> Từ Java 25, `main` được phép không có `static`. Khi đó JVM tự tạo object rồi mới gọi `main`. Dự án này dùng Java 21 nên vẫn bắt buộc có `static`, còn trong phỏng vấn thì câu "vì sao main phải static" vẫn được hỏi rất nhiều.

### Giải thích 2: Thiếu `-cp target/classes` thì lỗi gì? Vì sao?

**Thí nghiệm (giống mục 4.5):** mở terminal trong VS Code, đứng ở `D:\giabao\minibank\core-java`, chạy:
```powershell
java vn.io.baohuynh.minibank.Main
```
```
Error: Could not find or load main class vn.io.baohuynh.minibank.Main
Caused by: java.lang.ClassNotFoundException: vn.io.baohuynh.minibank.Main
```
Sau đó mở File Explorer, tìm xem file `Main.class` thật sự nằm ở đâu.

**Trả lời:** lỗi `ClassNotFoundException`, nghĩa là JVM **không tìm thấy file `.class`**.

**Vì sao:**
- **Classpath** (`-cp`) là danh sách thư mục và file `.jar` mà JVM sẽ tìm class trong đó.
- Nếu không truyền `-cp`, JVM chỉ tìm trong **thư mục hiện tại** (`.`).
- Tên đầy đủ `vn.io.baohuynh.minibank.Main` được đổi thành đường dẫn `vn\io\baohuynh\minibank\Main.class`, tính **từ gốc classpath**.

Đặt hai trường hợp cạnh nhau, đứng ở `core-java`:

| Lệnh | Đường dẫn JVM tìm | Có file không |
|---|---|---|
| `java vn.io.baohuynh.minibank.Main` | `core-java\vn\io\baohuynh\minibank\Main.class` | Không |
| `java -cp target/classes vn.io.baohuynh.minibank.Main` | `core-java\target\classes\vn\io\baohuynh\minibank\Main.class` | Có, Maven đặt ở đây |

**Vì sao bài Hello ở Bước 2 không cần `-cp`:** `Hello` không có `package`, và `Hello.class` nằm ngay trong thư mục hiện tại. Classpath mặc định `.` tìm thấy luôn.

**So với Python:** classpath giống `sys.path` / biến môi trường `PYTHONPATH`. Khi import một module không nằm trong `sys.path`, Python báo `ModuleNotFoundError`. Hai lỗi này cùng một bản chất.

**Ý rút ra:** gặp `ClassNotFoundException` hoặc `NoClassDefFoundError` thì kiểm tra classpath trước tiên. Trong dự án thật, lỗi này xuất hiện khi file jar thiếu thư viện hoặc Docker image đóng gói sai. Đây là câu phỏng vấn hay gặp.

### Giải thích 3: `public Hello();` trong kết quả `javap` từ đâu ra?

**Thí nghiệm (giống 2.5):**
```powershell
javac Hello.java
```
```powershell
javap -c Hello.class
```
Trong file `.java` chỉ có một hàm `main`, nhưng kết quả `javap` có **hai** hàm:
```
  public Hello();
    Code:
       0: aload_0
       1: invokespecial #1                  // Method java/lang/Object."<init>":()V
       4: return
```

**Trả lời:** đó là **constructor mặc định**, do **`javac` tự thêm vào**.

**Vì sao:**
- Hàm trùng tên class và không có kiểu trả về là **constructor**, hàm chạy khi tạo object bằng `new Hello()`.
- Muốn tạo được object thì class phải có ít nhất một constructor.
- Nếu class không khai báo constructor nào, `javac` tự sinh một constructor rỗng, không có tham số.
- Nếu class **đã khai báo** ít nhất một constructor, `javac` **không sinh** nữa.

**Đọc 3 dòng bytecode:**
- `aload_0`: nạp `this`, tức object đang được tạo.
- `invokespecial ... Object."<init>"`: gọi constructor của lớp cha `Object`. Mọi class Java đều ngầm kế thừa `Object`, kể cả khi không viết `extends Object`. `<init>` là tên nội bộ của constructor trong bytecode.
- `return`: kết thúc.

**So với Python và PHP:** constructor giống `__init__` trong Python và `__construct` trong PHP. Khác biệt: Python không viết `__init__` thì dùng luôn hàm của lớp `object`, còn Java sinh hẳn một hàm thật vào file `.class`.

**Ý rút ra:** file `.class` không phải bản dịch y nguyên file `.java`, vì `javac` có thêm code vào. Bài 2 sẽ gặp lại điều này: khi viết `Account(String id)`, constructor mặc định biến mất, và lệnh `new Account()` sẽ báo lỗi biên dịch.

### Giải thích 4: Bài học từ lần nộp bài đầu tiên

Những lỗi dưới đây xảy ra thật ở lần nộp Bài 0. Đây không phải lỗi Java, mà là thói quen làm việc. Người review ở công ty sẽ để ý những chỗ này.

| Đã xảy ra | Thói quen cần tập |
|---|---|
| In `Java version:21.0.13.1`, thiếu dấu cách sau dấu `:` | So kết quả với đề **từng ký tự**. Từ Bài 1, test tự động so chuỗi chính xác, lệch một dấu cách là test đỏ |
| Ghi chú dài viết cuối dòng code | Ghi chú đặt ở dòng riêng phía trên, viết ngắn, nói **vì sao** chứ không đọc lại code |
| Quên xóa `.gitkeep` khi thư mục đã có file | `.gitkeep` chỉ để giữ thư mục rỗng trên git. Thư mục có file rồi thì xóa đi |
| Commit sửa lỗi lỡ xóa mất dòng "Bài 1" trong `tien-do.md` | **Chạy `git diff` trước mỗi lần commit** và đọc từng dòng `-` (bị xóa), `+` (thêm vào) |
| 3 commit liền nhau cùng một message | Mỗi commit ghi đúng việc nó làm. Sửa nhiều lần thì gom lại rồi mới push |

Quy trình trước khi commit, áp dụng từ bài này về sau:
```powershell
git status
```
```powershell
git diff
```
Đọc hết các dòng thay đổi. Chỉ khi chắc chắn mọi thay đổi đều đúng ý mới chạy:
```powershell
git add -A
```
```powershell
git commit -m "loai(pham-vi): viec da lam"
```
```powershell
git push
```

---

## Nộp bài
1. Chạy `git diff`, đọc lại mọi thay đổi (Giải thích 4 ở Phần 5), rồi commit và đẩy `Main.java` (Bước 5.3).
2. Đánh dấu `[x]` cho Bài 0 trong [tiến độ](../../tien-do.md), thêm một dòng vào nhật ký, rồi commit tiếp.
3. Báo em để em xem code và hỏi thêm 2-3 câu như một buổi kiểm tra nhỏ.
