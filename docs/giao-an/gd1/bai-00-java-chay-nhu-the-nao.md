# Bài 0: Java chạy như thế nào

**Mục tiêu:** hiểu đoạn đường từ file `.java` đến lúc chương trình chạy, tự chạy được Java bằng tay, và biết cấu trúc một project Maven.

**Kết quả cần nộp:** file `core-java/src/main/java/vn/io/baohuynh/minibank/Main.java` do anh tự viết.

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

> Tự gõ code, **không copy-paste**. Gõ tay là để tay quen cú pháp.

### Bước 1: Kiểm tra cài đặt
Mở **một cửa sổ terminal mới** (cửa sổ cũ chưa nhận biến môi trường mới), rồi chạy:

```powershell
java -version
```
```powershell
javac -version
```

Cả hai lệnh phải báo phiên bản `21`.

### Bước 2: Chạy Java bằng tay, không dùng IDE
1. Tạo thư mục nháp `D:\tmp\bai0`. Trong đó tạo file `Hello.java` theo mẫu ở mục 1.3.
2. Biên dịch, rồi xem trong thư mục vừa sinh ra file gì:
   ```powershell
   javac Hello.java
   ```
3. Chạy. Chú ý: gõ tên class, **không** có đuôi `.class`:
   ```powershell
   java Hello
   ```
4. Xem bytecode mà JVM thực sự chạy:
   ```powershell
   javap -c Hello
   ```
5. **Cố tình làm sai** để quen với các thông báo lỗi:
   - Xóa một dấu `;` rồi `javac` lại. Lỗi được báo ngay **khi biên dịch**, chương trình chưa chạy.
   - Đổi tên class thành `Hello2` nhưng giữ tên file là `Hello.java`. Xem `javac` báo lỗi gì.
   - Bỏ chữ `static` khỏi `main`. Biên dịch được, nhưng chạy thì JVM báo lỗi gì?

### Bước 3: Viết class `Main` đầu tiên trong project Maven
Khung project `core-java/` đã có sẵn. Anh tự tạo file:

`core-java/src/main/java/vn/io/baohuynh/minibank/Main.java`

**Yêu cầu:** khi chạy, chương trình in ra 2 dòng:
```
MiniBank khởi động
Java version: 21.x.x
```

Gợi ý: phiên bản Java lấy bằng `System.getProperty("java.version")`. Nối chuỗi bằng dấu `+`, giống Python.

Biên dịch (lần đầu sẽ hơi lâu vì phải tải Maven), rồi chạy. Trong PowerShell, đứng ở thư mục `core-java`:
```powershell
.\mvnw.cmd compile
```
```powershell
java -cp target/classes vn.io.baohuynh.minibank.Main
```

Dùng Git Bash thì thay bằng `./mvnw compile`.

### Bước 4: Chạy lại bằng IDE
1. Cài và mở IDE theo mục 0.3 (IntelliJ hoặc VS Code).
2. Mở `Main.java`:
   - IntelliJ: bấm nút ▶ màu xanh cạnh hàm `main`.
   - VS Code: bấm chữ **Run** phía trên hàm `main`.
3. Đặt một breakpoint (bấm vào lề trái cạnh số dòng) ở dòng `println`, rồi chạy bằng **Debug**. Chương trình sẽ dừng ở dòng đó. Debugger chính là công cụ mạnh nhất để học Java, dùng nó thay vì in log khắp nơi.
4. So sánh: IDE làm đúng những việc anh vừa tự làm ở Bước 3 (biên dịch ra `target/classes`, rồi chạy `java -cp ...`), chỉ là tự động.

---

## Phần 3: Kiểm

- [ ] `java -version` và `javac -version` đều báo 21.
- [ ] Tự chạy được `Hello` bằng `javac` rồi `java`, và đã xem bytecode bằng `javap -c`.
- [ ] Đã thấy 3 kiểu lỗi ở Bước 2.5 và hiểu mỗi lỗi xảy ra ở bước biên dịch hay bước chạy.
- [ ] `Main` trong `core-java` in đúng 2 dòng, chạy được cả bằng terminal lẫn IntelliJ.

### Lỗi hay gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `'java' is not recognized` | Mở terminal **mới**. Vẫn lỗi thì đăng xuất Windows rồi đăng nhập lại |
| Tiếng Việt in ra bị lỗi ký tự (`kh?i ??ng`) | Chạy `chcp 65001` trong terminal trước. Đây là lỗi bảng mã của console Windows, không phải lỗi Java |
| `Could not find or load main class` | Sai classpath hoặc sai tên đầy đủ của class. Kiểm tra lại `-cp target/classes` và chữ `package` |
| `./mvnw: Permission denied` (Git Bash) | Dùng `.\mvnw.cmd` trong PowerShell |
| VS Code báo không tìm thấy JDK, hoặc terminal trong VS Code không nhận `java` | VS Code đã mở từ trước khi cài JDK nên chưa thấy biến môi trường mới. **Đóng hẳn mọi cửa sổ VS Code rồi mở lại** |

---

## Phần 4: Hỏi (tự trả lời thành tiếng, sau đó mới mở đáp án)

1. JDK, JRE, JVM khác nhau thế nào?
2. Vì sao Java "viết một lần, chạy mọi nơi"? Nhờ cái gì?
3. Vì sao `main` phải là `public static`?
4. Lỗi biên dịch khác lỗi lúc chạy thế nào? Cho ví dụ ở Bước 2.
5. Classpath là gì?

<details>
<summary>Đáp án gợi ý</summary>

1. JVM chạy bytecode. JRE gồm JVM và thư viện chuẩn, đủ để chạy. JDK gồm JRE và công cụ phát triển như `javac`, đủ để viết và biên dịch.
2. Code được biên dịch ra bytecode, không phải mã máy. Mỗi hệ điều hành có JVM riêng để chạy cùng một bytecode đó.
3. `public` để JVM gọi được từ bên ngoài. `static` để JVM gọi được mà không cần tạo đối tượng trước.
4. Lỗi biên dịch do `javac` phát hiện trước khi chạy, ví dụ thiếu `;` hay tên class không khớp tên file. Lỗi lúc chạy chỉ xảy ra khi chương trình đã chạy, ví dụ thiếu `static` ở `main`. Java bắt được nhiều lỗi ở bước biên dịch hơn Python.
5. Danh sách thư mục và file `.jar` mà JVM sẽ tìm class trong đó, truyền vào bằng `-cp`.
</details>

---

## Nộp bài
1. Commit `Main.java`, với message dạng: `feat(core-java): bai 0 - main class`.
2. Đánh dấu Bài 0 trong [tiến độ](../../tien-do.md).
3. Báo em để em xem code và hỏi thêm 2-3 câu.
