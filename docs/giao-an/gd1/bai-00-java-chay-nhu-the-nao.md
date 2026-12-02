# Bài 0: Java chạy như thế nào

**Mục tiêu:** hiểu đoạn đường từ file `.java` đến lúc chương trình chạy, tự chạy được Java bằng tay, và biết cấu trúc một project Maven.

**Kết quả cần nộp:** file `core-java/src/main/java/vn/io/baohuynh/minibank/Main.java` do anh tự viết.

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

### Bước 4: Cài IntelliJ và chạy lại bằng IDE
1. Cài IntelliJ IDEA Community:
   ```powershell
   winget install --id JetBrains.IntelliJIDEA.Community -e
   ```
2. Mở thư mục `core-java/` bằng **File → Open**. IntelliJ sẽ tự nhận ra đây là project Maven.
3. Mở `Main.java`, bấm nút ▶ cạnh hàm `main`.
4. So sánh: IntelliJ làm đúng những việc anh vừa tự làm ở Bước 3, chỉ là tự động.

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
