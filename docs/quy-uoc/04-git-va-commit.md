# Quy ước 04: Git, commit và tự review

Repo công khai: https://github.com/giabaohb99/minibank. Nhà tuyển dụng sẽ đọc lịch sử commit, nên lịch sử cũng là một phần của portfolio.

## 1. Nhánh

| Nhánh | Dùng để |
|---|---|
| `main` | Luôn build được, test xanh |
| `feat/<mã>-<tên-ngắn>` | Làm một chức năng, ví dụ `feat/f1-customer` |
| `fix/<tên-ngắn>` | Sửa lỗi |
| `docs/<tên-ngắn>` | Chỉ sửa tài liệu |

Hiện giờ làm một mình nên commit thẳng vào `main` cũng được. Từ F4 trở đi, nên tập làm theo nhánh và mở Pull Request cho chính mình, để luyện đúng quy trình của công ty: tự đọc diff, CI chạy xanh rồi mới merge.

## 2. Commit message

Theo Conventional Commits, viết bằng tiếng Anh:

```
<loại>(<phạm vi>): <việc đã làm, động từ nguyên mẫu, không chấm cuối>

<vì sao làm, cần thì giải thích thêm>
```

| Loại | Khi nào |
|---|---|
| `feat` | Thêm chức năng |
| `fix` | Sửa lỗi |
| `refactor` | Đổi cấu trúc, không đổi hành vi |
| `test` | Thêm hoặc sửa test |
| `docs` | Tài liệu |
| `build` | pom.xml, Docker, CI |
| `chore` | Việc lặt vặt khác |

Phạm vi là module hoặc mã chức năng: `feat(transfer): lock accounts in id order to avoid deadlock`, `docs(adr): add ADR-0006 rate limit fail-open`.

Một commit làm **một việc**, và code tại mỗi commit đều build được.

## 3. Không bao giờ commit

- File `.env`, mật khẩu, khóa API, khóa riêng (`.pem`, `.key`, `.p12`, `.jks`). `.gitignore` đã chặn sẵn, nhưng vẫn phải đọc `git status` trước khi commit.
- Thư mục `target/`, file của IDE.
- Dữ liệu thật của người thật.

Lỡ commit bí mật thì **đổi bí mật đó ngay**. Xóa khỏi lịch sử git là không đủ, vì repo công khai có thể đã bị sao chép.

## 4. Tự review trước khi commit

- [ ] `./mvnw verify` xanh (cần Docker đang chạy).
- [ ] Đọc lại `git diff --staged` từ đầu đến cuối.
- [ ] Tên class, hàm, cột theo [quy ước 01](01-dat-ten-trong-code.md) và [quy ước 02](02-co-so-du-lieu.md).
- [ ] Có test cho luật mới, gồm cả trường hợp sai.
- [ ] Không còn `System.out.println`, code bị comment bỏ, `TODO` không có mã chức năng.
- [ ] Đã cập nhật Postman, đặc tả, tiến độ nếu API thay đổi.
- [ ] Quyết định thiết kế đáng kể thì có ADR.
