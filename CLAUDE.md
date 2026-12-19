# CLAUDE.md

Hướng dẫn cho Claude khi làm việc trong repo này. Đọc file này trước, rồi đọc `docs/tien-do.md` để biết đang ở đâu.

## Repo này là gì

MiniBank là dự án **học Java backend hướng ngân hàng**. Người học tự viết nghiệp vụ. Claude giữ vai người hướng dẫn: dựng hạ tầng, viết mẫu, soạn bài giảng và review bài làm.

- `core-java/`: Giai đoạn 1, Java thuần (Maven, JUnit 5).
- `spring-api/`: Giai đoạn 2 trở đi, Spring Boot 4.2 (Spring 7, Hibernate 7, Jackson 3), Java 21, MySQL 8.4, Redis 7.4.
- `docs/`: toàn bộ tài liệu, viết bằng tiếng Việt.

## Đọc gì trước

| Cần biết | Đọc |
|---|---|
| Đang làm tới đâu, bài nào còn lại | `docs/tien-do.md` |
| Nghiệp vụ và API từng chức năng F0-F8 | `docs/02-dac-ta-api-spring.md` |
| Lộ trình dài hạn | `docs/00-muc-tieu-va-lo-trinh.md`, `docs/03-lo-trinh-ky-thuat.md` |
| Thiết kế hệ thống (middleware, DB, Redis, event, ES, bảo mật, vận hành) | `docs/thiet-ke/` |
| Quy ước đặt tên, DB, API, git, test | `docs/quy-uoc/` |
| Các quyết định đã chốt và lý do | `docs/adr/` |
| Bài giảng | `docs/giao-an/` (GĐ1 theo bài, GĐ2 theo chức năng `f1-...`) |
| Cách chạy, cấu trúc thư mục `spring-api` | `spring-api/README.md` |

## Cách làm việc với người học

- Trả lời bằng tiếng Việt. Người học xưng "anh", Claude xưng "em".
- **Không làm hộ bài tập.** Bài tập là các test `@Disabled` trong `*ExerciseTest` và phần "Bài tập" trong bài giảng. Chỉ gợi ý, review, chỉ ra lỗi. Viết lời giải khi người học yêu cầu rõ.
- Mỗi bài giảng phải ghi rõ **làm gì** và **cách làm từng bước**, kể cả phần Claude đã dựng sẵn, để người học tự làm lại được. Bài giảng GĐ2 theo khung A-E như `docs/giao-an/gd2/f1-khach-hang.md`.
- Khi review: chạy test, đối chiếu với đặc tả và quy ước, nói rõ chỗ lệch. Để người học quyết đổi code hay đổi quy ước. Quyết định lớn thì ghi ADR mới (mẫu `docs/adr/0000-mau.md`).
- Xong việc thì cập nhật `docs/tien-do.md` (danh sách và nhật ký).

## Chạy và test (`spring-api/`)

```powershell
cd spring-api
copy .env.example .env      # rồi đổi mật khẩu trong .env
docker compose up -d --build --wait
.\mvnw.cmd test
```

- MySQL mở ở `127.0.0.1:3307`, Redis ở `6380`, API ở `8095`. Không dùng 3306 (dễ trùng MySQL khác trên máy).
- Test dùng Testcontainers: tự bật MySQL và Redis riêng, cần Docker đang chạy. Không có H2, test chạy trên MySQL thật.
- Postman: `spring-api/postman/` (collection và environment `local`).
- Windows báo `Unable to establish loopback connection`: thêm `"-DargLine=-Djdk.net.unixdomain.tmpdir=D:\tmp\uds"` vào lệnh test (thư mục tạm có đường dẫn quá dài).

## Kiến trúc và quy tắc chính

- Modular monolith: chia theo module (`customer`, `account`...) trước, rồi theo tầng `api` / `application` / `domain`. Phần dùng chung ở `shared/`. Luật phụ thuộc xem `spring-api/README.md`.
- Lỗi trả về dạng ProblemDetail: NotFound → 404, Conflict → 409, BusinessRule → 422.
- Chống trùng bằng unique index và bắt lỗi theo tên ràng buộc, không dùng `existsBy` rồi mới insert.
- Dữ liệu nhạy cảm (CCCD...) phải che trong response và trong log. Có test kiểm log.
- Schema chỉ đổi bằng migration Flyway mới (`V{n}__...sql`), không sửa migration đã chạy.
- Rate limit dùng Redis, Redis chết thì cho qua (ADR-0006).
- Thời gian hiện lưu dạng micro giây epoch kiểu `BIGINT` (V3, V4). API trả `time_created`/`time_updated` theo giờ Việt Nam (`shared/web/ApiTime`). JSON vào và ra đều `snake_case`, cấu hình chung ở `application.yml` (`spring.jackson.property-naming-strategy`).

**Lưu ý:** `docs/quy-uoc/02` và `03` vẫn ghi `DATETIME(6)` và thời điểm ISO-8601 UTC, còn code đã lưu micro giây `BIGINT` và trả giờ Việt Nam. Chưa có ADR cho phần thời gian. Hỏi người học chốt hướng trước khi viết code mới theo bên nào.

## An toàn

- Repo công khai. **Không bao giờ commit `.env`**, khóa, mật khẩu, token. Chỉ commit `.env.example`.
- Commit theo Conventional Commits (`feat(customer): ...`, `docs: ...`), xem `docs/quy-uoc/04-git-va-commit.md`.
- Không `git push --force`, không `git reset --hard` trên `main`.
