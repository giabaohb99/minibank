# Thiết kế 03: Cơ sở dữ liệu (MySQL 8.4, InnoDB)

Đây là tài liệu quan trọng nhất cho phần "đúng về tiền". Nội dung: transaction và commit, mức cô lập, khóa, deadlock, index, mô hình sổ cái, và làm gì khi dữ liệu lớn.

Luật đặt tên và chọn kiểu nằm ở [quy ước 02](../quy-uoc/02-co-so-du-lieu.md). Lý do chọn MySQL: [ADR-0005](../adr/0005-mysql-thay-postgres.md).

## 1. Vì sao cần hiểu sâu phần này

Lỗi về tiền gần như luôn nằm ở tầng dữ liệu: trừ tiền rồi lỗi mà không hoàn (T02), hai lệnh cùng đọc số dư cũ rồi cùng trừ (T03), hai lệnh chờ khóa của nhau mãi (T04), sao kê chậm vì thiếu index (T07). Spring giấu bớt SQL đi, nhưng không làm hộ phần **suy nghĩ**: cái gì phải nằm chung một transaction, khóa cái gì, theo thứ tự nào.

Phỏng vấn backend ngân hàng gần như chắc chắn hỏi: transaction, isolation, khóa lạc quan/bi quan, deadlock, index, N+1.

## 2. InnoDB làm gì khi ghi dữ liệu

```
UPDATE accounts SET balance = ... WHERE id = 7
   |
   |-- 1. Tìm dòng qua index khóa chính, đặt khóa dòng (row lock)
   |-- 2. Ghi bản cũ vào undo log      (để rollback, và để transaction khác vẫn đọc được bản cũ: MVCC)
   |-- 3. Sửa trang dữ liệu trong buffer pool (RAM)
   |-- 4. Ghi thay đổi vào redo log     (nhật ký ghi trước, để khôi phục khi sập nguồn)
   |
COMMIT
   |-- 5. Đẩy redo log xuống đĩa (fsync)          innodb_flush_log_at_trx_commit = 1
   |-- 6. Ghi binlog (để replica chép theo, để khôi phục theo thời điểm)   sync_binlog = 1
   |-- 7. Nhả khóa dòng
   v
"Đã commit" = sập nguồn ngay sau đó cũng không mất. Trang dữ liệu thật được ghi xuống đĩa sau, từ từ.
```

Hai cấu hình `= 1` ở trên là mặc định và phải giữ nguyên với dữ liệu tiền. Đổi sang 0 hoặc 2 thì nhanh hơn, nhưng sập nguồn có thể mất các giao dịch đã báo "thành công" cho khách.

**Bảng InnoDB được sắp theo khóa chính** (clustered index): dữ liệu của dòng nằm ngay trong lá của cây khóa chính. Vì vậy khóa chính nên ngắn và tăng dần (`BIGINT AUTO_INCREMENT`). Khóa chính là UUID ngẫu nhiên thì mỗi lần chèn rơi vào một chỗ bất kỳ trong cây, gây tách trang và phân mảnh.

## 3. Transaction

### 3.1 ACID trong ngữ cảnh chuyển tiền

| Tính chất | Nghĩa | Trong MiniBank |
|---|---|---|
| Atomicity (nguyên tử) | Tất cả hoặc không gì cả | Trừ A và cộng B cùng thành công, hoặc cùng không xảy ra (T02) |
| Consistency (nhất quán) | Sau transaction, mọi ràng buộc vẫn đúng | Tổng Nợ = tổng Có, số dư không âm (`CHECK`) |
| Isolation (cô lập) | Transaction chạy song song không thấy trạng thái dở dang của nhau | Lệnh B không đọc được số dư A đã trừ mà chưa commit |
| Durability (bền vững) | Đã commit thì không mất | Mục 2: redo log xuống đĩa trước khi báo thành công |

### 3.2 Commit và rollback

- MySQL mặc định `autocommit = 1`: mỗi câu lệnh là một transaction riêng. Chuyển tiền có 5-6 câu lệnh mà để autocommit thì lỗi ở câu thứ 4 sẽ để lại 3 câu đã ghi.
- Spring `@Transactional` tắt autocommit trên kết nối, chạy hàm, rồi:
  - hàm kết thúc bình thường → `COMMIT`;
  - hàm ném `RuntimeException` hoặc `Error` → `ROLLBACK`;
  - hàm ném **checked exception** (`Exception` không phải Runtime) → vẫn **COMMIT**, trừ khi khai báo `rollbackFor`. Đây là bẫy kinh điển. MiniBank quy ước exception nghiệp vụ là `RuntimeException`.

### 3.3 `@Transactional` trong Spring: những điều phải biết

| Điểm | Giải thích |
|---|---|
| Đặt ở tầng service (`application`) | Controller không biết transaction. Repository đơn lẻ đã có transaction riêng |
| Hoạt động qua **proxy** | Gọi hàm `@Transactional` từ hàm khác **cùng class** thì không qua proxy, không có transaction mới |
| Chỉ áp cho hàm `public` | Hàm private, protected bị bỏ qua |
| `readOnly = true` cho hàm chỉ đọc | Hibernate bỏ bước kiểm thay đổi (dirty checking); sau này có thể đưa sang replica |
| `propagation = REQUIRED` (mặc định) | Đang có transaction thì tham gia, chưa có thì tạo |
| `REQUIRES_NEW` | Treo transaction ngoài, mở cái mới. Dùng cho thứ phải lưu dù nghiệp vụ rollback (ví dụ ghi nhận lần nhập OTP sai). Cẩn thận: chiếm thêm một kết nối |
| `MANDATORY` | Bắt buộc đã có transaction. Đặt cho `LedgerService.post` để không ai gọi nó ngoài transaction |
| `timeout` | Giới hạn thời gian, tránh giữ khóa quá lâu |
| Dirty checking | Trong transaction, đổi field của entity đã load là đủ. Hibernate tự sinh `UPDATE` lúc flush, không cần gọi `save` |

### 3.4 Luật giữ transaction ngắn

Transaction càng dài thì khóa giữ càng lâu, kết nối bị chiếm càng lâu.

- **Không** gọi HTTP ra ngoài (Napas, SMS) trong transaction. Đối tác chậm 10 giây thì khóa tài khoản 10 giây.
- **Không** gửi Kafka trong transaction rồi hy vọng cả hai cùng thành công (vấn đề "ghi đôi", xem [thiết kế 05](05-event-driven.md)). Dùng bảng outbox.
- Việc chỉ cần làm sau khi commit thành công (gửi thông báo, xóa cache) thì đặt ở `@TransactionalEventListener(phase = AFTER_COMMIT)`.
- Kiểm dữ liệu vào (validate) trước khi mở transaction.

## 4. Mức cô lập (isolation)

### 4.1 Các hiện tượng

| Hiện tượng | Ví dụ |
|---|---|
| Dirty read | B đọc số dư A vừa trừ nhưng chưa commit, sau đó A rollback |
| Non-repeatable read | Trong một transaction đọc số dư 2 lần ra 2 số khác nhau |
| Phantom read | Đếm giao dịch hôm nay 2 lần ra 2 kết quả, vì có dòng mới chèn vào |
| Lost update | A và B cùng đọc số dư 1.000, A ghi 900, B ghi 800. Mất lần trừ của A |
| Write skew | Hai lệnh cùng kiểm "tổng chuyển hôm nay < hạn mức", cùng thấy đúng, cùng ghi, tổng vượt hạn mức |

### 4.2 Bốn mức và MySQL

| Mức | Dirty | Non-repeatable | Phantom | Ghi chú |
|---|---|---|---|---|
| READ UNCOMMITTED | có | có | có | Không dùng |
| READ COMMITTED | không | có | có | Mặc định của Postgres, Oracle |
| **REPEATABLE READ** | không | không | hầu như không | **Mặc định của MySQL InnoDB** |
| SERIALIZABLE | không | không | không | Chậm, nhiều khóa |

**Điểm quan trọng của MySQL mà nhiều người nhầm:** ở REPEATABLE READ, câu `SELECT` thường đọc **ảnh chụp** (snapshot) lúc transaction bắt đầu đọc lần đầu, nhờ MVCC, không khóa gì cả. Còn `SELECT ... FOR UPDATE` và `UPDATE` đọc **bản mới nhất đã commit** và đặt khóa. Trong cùng một transaction, hai cách đọc có thể ra hai số khác nhau.

Hệ quả: **không mức cô lập mặc định nào tự chặn được lost update và write skew.** Phải dùng khóa (mục 5) hoặc câu `UPDATE` có điều kiện.

## 5. Khóa

### 5.1 Ba cách chống trừ tiền sai khi chạy song song (T03)

**Cách A: khóa bi quan (pessimistic)**: khóa dòng trước rồi mới đọc và sửa.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)                   // sinh: SELECT ... FOR UPDATE
@Query("select a from Account a where a.id = :id")
Optional<Account> findByIdForUpdate(Long id);
```

Transaction khác muốn khóa cùng dòng phải **chờ** tới khi transaction này commit. Hợp với tài khoản "nóng", nhiều lệnh tranh nhau, vì không ai phải làm lại.

**Cách B: khóa lạc quan (optimistic)**: không khóa, ghi kèm số phiên bản.

```sql
UPDATE accounts SET balance = 900, version = 8 WHERE id = 7 AND version = 7
-- 0 dòng bị sửa: ai đó đã sửa trước. Hibernate ném OptimisticLockException, phải thử lại.
```

Có `@Version` là Hibernate tự làm. Hợp với chỗ ít tranh chấp (sửa hồ sơ khách). Tranh chấp nhiều thì thử lại liên tục, tệ hơn cách A.

**Cách C: một câu UPDATE có điều kiện (nguyên tử)**

```sql
UPDATE accounts SET balance = balance - 20000 WHERE id = 7 AND balance >= 20000
-- trả về 1 dòng: trừ được; 0 dòng: không đủ tiền
```

Nhanh nhất, nhưng luật nghiệp vụ chuyển xuống SQL, khó kiểm thêm điều kiện (FROZEN, hạn mức ngày, phí). Hợp cho bộ đếm đơn giản.

**MiniBank chọn cách A cho chuyển tiền** (F4), có `@Version` làm lớp phòng thủ thứ hai, và `CHECK (balance >= 0)` làm lớp cuối cùng.

### 5.2 Khóa trong InnoDB

| Khóa | Khóa cái gì | Khi nào xuất hiện |
|---|---|---|
| Record lock | Một dòng trong index | `SELECT ... FOR UPDATE WHERE id = 7` |
| Gap lock | Khoảng trống giữa hai dòng | Tìm theo khoảng ở REPEATABLE READ, để chặn chèn dòng ma (phantom) |
| Next-key lock | Dòng + khoảng trước nó | Mặc định khi quét theo index ở REPEATABLE READ |
| Shared (`FOR SHARE`) | Cho đọc chung, cấm sửa | Đọc để kiểm, không sửa |
| Exclusive (`FOR UPDATE`) | Cấm cả khóa khác | Đọc để sửa |

Bẫy: `FOR UPDATE` trên cột **không có index** sẽ khóa **mọi dòng đã quét**, gần như khóa cả bảng. Khóa luôn đi theo index.

`NOWAIT` (báo lỗi ngay nếu dòng đang bị khóa) và `SKIP LOCKED` (bỏ qua dòng đang bị khóa) có ích cho hàng đợi: nhiều worker lấy việc từ bảng outbox mà không giẫm chân nhau.

### 5.3 Deadlock (T04)

```
Lệnh 1: chuyển A -> B      khóa A ...... chờ B
Lệnh 2: chuyển B -> A      khóa B ...... chờ A        => chờ nhau mãi
```

InnoDB tự phát hiện, chọn một transaction để rollback (lỗi 1213). Cách phòng:

1. **Khóa theo thứ tự cố định**: luôn khóa tài khoản có `id` nhỏ hơn trước. Hai lệnh trên đều khóa A trước, nên lệnh 2 chỉ chờ chứ không bị kẹt.
2. Giữ transaction ngắn.
3. Vẫn bắt lỗi deadlock và **thử lại** vài lần (kèm idempotency để thử lại an toàn).
4. Đặt `innodb_lock_wait_timeout` thấp (mặc định 50 giây là quá lâu với API).

Xem deadlock gần nhất: `SHOW ENGINE INNODB STATUS\G`, mục `LATEST DETECTED DEADLOCK`.

### 5.4 Write skew với hạn mức ngày

"Tổng đã chuyển hôm nay + lệnh này ≤ hạn mức" đọc **nhiều dòng** của bảng `transfers`. Hai lệnh song song cùng đọc, cùng thấy chưa vượt. Cách chống trong MiniBank: khóa dòng tài khoản gửi (`FOR UPDATE`) **trước** khi tính tổng. Mọi lệnh của cùng tài khoản đi qua cùng một ổ khóa, nên lần lượt từng lệnh.

## 6. Index

### 6.1 Index là gì

Cây B+ đã sắp xếp. Tìm một giá trị đi từ gốc xuống lá trong 3-4 bước, dù bảng có hàng chục triệu dòng.

- **Index khóa chính** chứa cả dòng dữ liệu.
- **Index phụ** chứa giá trị cột + khóa chính. Tìm qua index phụ xong thường phải quay lại cây khóa chính để lấy các cột còn lại.

### 6.2 Index nhiều cột và luật "tiền tố bên trái"

Index `(account_id, created_at_epoch_us, id)` dùng được cho:

| Truy vấn | Dùng index? |
|---|---|
| `WHERE account_id = ?` | Có |
| `WHERE account_id = ? AND created_at_epoch_us >= ?` | Có |
| `WHERE account_id = ? ORDER BY created_at_epoch_us DESC, id DESC` | Có, không cần sắp xếp thêm |
| `WHERE created_at_epoch_us >= ?` (thiếu cột đầu) | Không |

Thứ tự cột: lọc bằng `=` trước, lọc khoảng hoặc sắp xếp sau.

### 6.3 Index phủ (covering index)

Nếu mọi cột câu truy vấn cần đều nằm trong index, MySQL không phải quay lại bảng (`EXPLAIN` ghi `Using index`). Sao kê chỉ cần vài cột thì có thể thêm chúng vào index để nhanh hơn, đổi lại tốn thêm chỗ.

### 6.4 Khi index bị bỏ qua

| Viết | Vì sao hỏng | Sửa |
|---|---|---|
| `WHERE DATE(FROM_UNIXTIME(created_at_epoch_us / 1000000)) = '2026-12-16'` | Hàm bọc cột | Tính mốc đầu ngày và đầu ngày sau (giờ VN) ở Java, đổi ra micro giây: `WHERE created_at_epoch_us >= :from AND created_at_epoch_us < :to` |
| `WHERE number = 100000001` (cột VARCHAR, so với số) | Phải ép kiểu từng dòng | So với chuỗi `'100000001'` |
| `WHERE owner_name LIKE '%An'` | Ký tự đại diện ở đầu | Tìm toàn văn hoặc Elasticsearch ([thiết kế 06](06-elasticsearch-va-tim-kiem.md)) |
| `WHERE a = ? OR b = ?` | Hai cột khác nhau | Tách hai câu `UNION`, hoặc mỗi cột một index |
| Cột ít giá trị khác nhau (`status`) đứng một mình | Lọc không được bao nhiêu, MySQL chọn quét bảng | Ghép vào index nhiều cột |

### 6.5 Đọc `EXPLAIN`

```sql
EXPLAIN SELECT ... FROM postings WHERE account_id = 7 ORDER BY created_at_epoch_us DESC LIMIT 50;
EXPLAIN ANALYZE ...   -- chạy thật và báo thời gian từng bước
```

| Cột | Tốt | Xấu |
|---|---|---|
| `type` | `const`, `eq_ref`, `ref`, `range` | `ALL` (quét cả bảng), `index` (quét cả index) |
| `key` | Tên index mong đợi | `NULL` |
| `rows` | Gần với số dòng trả về | Lớn hơn nhiều lần |
| `Extra` | `Using index` | `Using filesort`, `Using temporary` trên bảng lớn |

### 6.6 Giá của index

Mỗi index làm chậm `INSERT`/`UPDATE` và tốn đĩa, RAM. Bảng `postings` ghi liên tục nên chỉ giữ index thực sự dùng. Muốn thử bỏ một index mà không mất nó: `ALTER TABLE ... ALTER INDEX ix_... INVISIBLE`, theo dõi, rồi mới xóa.

## 7. Mô hình sổ cái (F3)

```
journal_entries (1) ──< postings (n)       mỗi bút toán có ít nhất 2 dòng posting
                         │
                         └──> accounts      posting ghi DEBIT hoặc CREDIT vào một tài khoản
```

Ví dụ chuyển 1.000.000đ, phí 2.200đ, từ A sang B:

| entry | account | direction | amount |
|---|---|---|---|
| 501 | A (khách) | DEBIT | 1.002.200 |
| 501 | B (khách) | CREDIT | 1.000.000 |
| 501 | Thu phí (nội bộ) | CREDIT | 2.200 |
| | | **Tổng Nợ = Tổng Có** | **1.002.200** |

- `accounts.balance` là số dư **được tính sẵn** để đọc nhanh. Sự thật là các dòng posting.
- Mỗi posting lưu `balance_after`: sao kê không phải cộng dồn lại từ đầu.
- Câu đối soát (F3, sau này là batch EOD):

  ```sql
  -- 1. Mỗi bút toán phải cân
  SELECT entry_id FROM postings
  GROUP BY entry_id
  HAVING SUM(CASE direction WHEN 'DEBIT' THEN amount ELSE 0 END)
      <> SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE 0 END);

  -- 2. Số dư tính sẵn phải khớp sổ cái
  SELECT a.id FROM accounts a
  JOIN postings p ON p.account_id = a.id
  GROUP BY a.id, a.balance
  HAVING a.balance <> SUM(CASE p.direction WHEN 'CREDIT' THEN p.amount ELSE -p.amount END);
  ```

  Hai câu đều phải trả về rỗng. Có dòng nào là có lỗi (T06).

## 8. Khi dữ liệu lớn

### 8.1 Ước lượng trước

Giả định để tính, chưa phải số đo: 50.000 khách, mỗi khách 2 giao dịch mỗi ngày, mỗi giao dịch 3 posting, tức khoảng 300.000 dòng posting mỗi ngày, khoảng 110 triệu dòng mỗi năm. Một dòng posting khoảng 100 byte cộng index, tức khoảng 20-30 GB mỗi năm. MySQL chịu được cỡ này trên một máy, **nếu** truy vấn đúng index.

Luật: **đo trước, tối ưu sau**. Làm theo thứ tự dưới đây, bước sau đắt hơn bước trước, chỉ làm khi bước trước không đủ.

### 8.2 Các bước theo thứ tự

| # | Cách | Giải quyết | Cái giá |
|---|---|---|---|
| 1 | Index đúng + `EXPLAIN` | Hầu hết truy vấn chậm | Ghi chậm hơn một chút |
| 2 | Hết N+1 | Một request sinh hàng trăm câu SQL | Phải hiểu JPA fetch |
| 3 | Chỉ lấy cột cần (projection, DTO) | Đọc thừa dữ liệu | Thêm kiểu DTO |
| 4 | Phân trang theo con trỏ | `OFFSET` lớn chậm dần | Không nhảy thẳng tới trang 500 được |
| 5 | Cache (Redis) | Đọc lặp dữ liệu ít đổi | Dữ liệu có thể cũ, phải xóa cache đúng lúc |
| 6 | Bảng tổng hợp | Báo cáo cộng hàng triệu dòng | Cần batch cập nhật, trễ |
| 7 | Read replica | Đọc quá tải máy chính | Độ trễ sao chép: vừa ghi xong đọc replica có thể chưa thấy |
| 8 | Partition theo tháng | Bảng quá lớn, cần xóa hoặc lưu trữ dữ liệu cũ | Khóa chính phải chứa cột partition; truy vấn phải lọc theo cột đó |
| 9 | Lưu trữ dữ liệu cũ | Bảng nóng phình mãi | Truy vấn dữ liệu cũ đi đường khác |
| 10 | Tách database theo nghiệp vụ hoặc shard | Một máy không chịu nổi ghi | Mất transaction chung, phải dùng Saga; vận hành phức tạp. Phương án cuối |

### 8.3 Chi tiết từng kỹ thuật

**N+1.** Lấy 50 tài khoản, rồi với mỗi tài khoản lấy khách hàng: 1 + 50 câu SQL.
- Cách phát hiện: bật log SQL trong test, hoặc đếm số câu bằng thống kê của Hibernate.
- Cách sửa: `JOIN FETCH`, `@EntityGraph`, hoặc truy vấn DTO một lần. `open-in-view: false` (đã đặt) khiến lỗi lazy loading lộ ra ngay ở test thay vì âm thầm chạy chậm.

**Phân trang theo con trỏ (keyset).**

```sql
-- OFFSET: MySQL vẫn phải đọc rồi bỏ 9.000 dòng đầu
SELECT ... WHERE account_id = 7 ORDER BY created_at_epoch_us DESC, id DESC LIMIT 50 OFFSET 9000;

-- Con trỏ: nhảy thẳng tới vị trí nhờ index, trang 1 hay trang 200 đều nhanh như nhau
SELECT ... WHERE account_id = 7
  AND (created_at_epoch_us, id) < (:lastCreatedAtEpochUs, :lastId)
ORDER BY created_at_epoch_us DESC, id DESC LIMIT 50;
```

Con trỏ trả cho client là `(lastCreatedAtEpochUs, lastId)` mã hóa base64, client không cần hiểu nó.

**Ghi hàng loạt.**
- Hibernate **không gộp được** lệnh `INSERT` theo lô (JDBC batch) khi khóa chính là `IDENTITY`, vì phải chờ MySQL trả id của từng dòng.
- Seed 10.000 dòng thì dùng `JdbcTemplate.batchUpdate` với `rewriteBatchedStatements=true` trên URL JDBC.
- Batch xử lý dữ liệu lớn: đọc theo từng khúc (chunk), commit mỗi khúc, không nạp cả triệu dòng vào bộ nhớ.

**Read replica.**
- Replica nhận binlog từ máy chính và chạy lại, thường trễ từ mili giây đến vài giây.
- Không đọc replica cho thứ vừa ghi xong (khách chuyển tiền xong xem số dư ngay). Sao kê tháng trước thì đọc replica được.

**Partition.**

```sql
-- Mốc là 00:00 giờ VN ngày 01/12/2026 và 01/01/2027, đổi ra micro giây epoch
PARTITION BY RANGE (created_at_epoch_us) (
  PARTITION p2026_11 VALUES LESS THAN (1796058000000000),
  PARTITION p2026_12 VALUES LESS THAN (1798736400000000), ...)
```

- Truy vấn có `created_at_epoch_us` trong điều kiện thì MySQL chỉ đọc partition liên quan (partition pruning).
- Xóa dữ liệu cũ bằng `DROP PARTITION`: tức thì, không phải `DELETE` hàng triệu dòng.

**Đổi cấu trúc bảng lớn.**
- `ALTER TABLE` trên bảng 100 triệu dòng có thể chạy hàng giờ.
- MySQL 8 có `ALGORITHM=INSTANT` cho một số thay đổi, ví dụ thêm cột cuối bảng. Thay đổi khác thì dùng công cụ đổi trực tuyến (gh-ost, pt-online-schema-change).
- Luôn theo kiểu mở rộng rồi thu hẹp ([quy ước 02, mục 7](../quy-uoc/02-co-so-du-lieu.md#7-migration-flyway)).

## 9. Bể kết nối (HikariCP)

- Mỗi request cần DB thì mượn một kết nối từ bể, trả lại khi transaction xong.
- Bể đang để 10 kết nối, mượn chờ tối đa 3 giây.
- Bể lớn hơn **không** nhanh hơn. MySQL xử lý song song bị giới hạn bởi số nhân CPU và đĩa. Tài liệu "About Pool Sizing" của HikariCP gợi ý bắt đầu từ khoảng `số nhân × 2`, rồi đo.
- Tổng kết nối của mọi bản app không được vượt `max_connections` của MySQL (mặc định 151).
- Transaction dài (mục 3.4) là nguyên nhân số 1 gây cạn bể kết nối.

## 10. Áp dụng vào từng chức năng

| Chức năng | Phần của tài liệu này |
|---|---|
| F0 | Flyway trên MySQL, `CHECK`, thời điểm micro giây epoch ([ADR-0007](../adr/0007-thoi-gian-epoch-micro-va-gio-viet-nam.md)), Testcontainers |
| F1 | `uk_customers_national_id`, bắt lỗi trùng theo tên ràng buộc (mục 5 quy ước 02) |
| F2 | `@Version`, `LAZY`, khóa ngoại |
| F3 | Mục 3, 7: transaction, bút toán kép, câu đối soát |
| F4 | Mục 4, 5: khóa bi quan, thứ tự khóa, deadlock, write skew của hạn mức |
| F5 | Mục 6, 8: index, `EXPLAIN`, keyset, đo trước và sau |
| F7 | Trạng thái lệnh, kiểm lại số dư lúc duyệt (transaction mới, dữ liệu mới) |
| GĐ4 | Mục 8: replica, partition, batch đêm; transaction xuyên service thành Saga |

## 11. Câu hỏi phỏng vấn

1. **ACID là gì, cho ví dụ bằng chuyển tiền.** Mục 3.1.
2. **`@Transactional` không rollback, vì sao?** Ném checked exception; gọi nội bộ cùng class; hàm không public; bắt exception rồi nuốt.
3. **MySQL mặc định mức cô lập nào, khác Postgres ra sao?** REPEATABLE READ so với READ COMMITTED. Có gap lock và next-key lock. Đọc thường là snapshot, đọc khóa là bản mới nhất.
4. **Khóa lạc quan và bi quan, chọn khi nào?** Tranh chấp nhiều thì bi quan, ít thì lạc quan. Nêu cách C (UPDATE có điều kiện).
5. **Deadlock là gì, phòng thế nào?** Khóa theo thứ tự, transaction ngắn, thử lại, timeout.
6. **Index nhiều cột `(a, b, c)` dùng được cho `WHERE b = ?` không?** Không, luật tiền tố bên trái.
7. **Vì sao `OFFSET` lớn chậm, sửa ra sao?** Phải đọc rồi bỏ. Dùng keyset.
8. **N+1 là gì, sửa mấy cách?** `JOIN FETCH`, `@EntityGraph`, truy vấn DTO, batch fetch.
9. **Bảng 1 tỷ dòng thì làm gì?** Theo thứ tự mục 8.2. Nêu được cái giá của từng bước, nhất là shard.
10. **Vì sao không lưu tiền bằng `DOUBLE`?** Sai số nhị phân. Dùng `DECIMAL` và `BigDecimal`.
11. **Vì sao vẫn cần sổ cái khi đã có cột `balance`?** Truy vết, đối soát, kiểm toán. Số dư chỉ là kết quả tính sẵn từ sổ cái.

## 12. Đọc thêm

- MySQL 8.4 Reference Manual, chương "The InnoDB Storage Engine" (Locking, Transaction Isolation Levels, Deadlocks): https://dev.mysql.com/doc/refman/8.4/en/innodb-storage-engine.html
- Markus Winand, *Use The Index, Luke!* (đọc miễn phí): https://use-the-index-luke.com
- Vlad Mihalcea, *High-Performance Java Persistence* và blog https://vladmihalcea.com
- Silvia Botros, Jeremy Tinley, *High Performance MySQL*, bản 4
- Martin Kleppmann, *Designing Data-Intensive Applications*, chương 7 (Transactions)
- HikariCP wiki, "About Pool Sizing": https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing
