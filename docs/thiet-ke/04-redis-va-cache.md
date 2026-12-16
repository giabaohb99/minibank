# 04. Redis và cache

Trạng thái: đang dùng từ F0 (16/12/2026). Tài liệu sống.

Liên quan: [đặc tả F0-F8](../02-dac-ta-api-spring.md), [tầng middleware](02-tang-middleware.md), [cơ sở dữ liệu](03-co-so-du-lieu.md), [quy ước đặt tên](../quy-uoc/), [ADR-0005](../adr/0005-mysql-thay-postgres.md), [ADR-0006](../adr/0006-rate-limit-redis-fail-open.md).

## 1. Vì sao cần

MySQL giữ sự thật về tiền, nhưng có những việc MySQL làm không hợp:

| Việc | Làm bằng MySQL thì sao | Redis giúp gì |
|---|---|---|
| Đếm lượt gọi API mỗi giây | Mỗi request một câu UPDATE, khóa dòng liên tục | Đếm trong RAM, một lần gọi mạng, nguyên tử |
| Lưu mã OTP 5 phút | Phải tự viết job xóa mã hết hạn | TTL tự xóa |
| Chặn request trùng đang chạy | Phải chờ transaction khác commit mới biết | `SET NX` trả lời ngay |
| Đọc biểu phí cho mỗi lệnh chuyển | Mỗi lệnh một câu SELECT giống hệt nhau | Đọc từ cache, DB chỉ bị hỏi khi cache hết hạn |
| Danh sách token đã đăng xuất | Bảng phình to, phải dọn | Key tự hết hạn cùng token |

Nguyên tắc của MiniBank: **Redis chỉ giữ thứ mất đi cũng không sai tiền.** Số dư và sổ cái luôn ở MySQL. Redis chết thì hệ thống chậm hơn hoặc từ chối bớt, không được trừ sai.

## 2. Khái niệm cốt lõi

### 2.1. Redis là gì
- Kho key-value nằm trong RAM, xử lý lệnh trên **một luồng chính**. Vì một luồng nên mỗi lệnh đơn lẻ là nguyên tử: không có hai lệnh chạy xen vào nhau.
- Nhanh vì dữ liệu ở RAM và không có khóa. Chậm đi khi có một lệnh chạy lâu, vì nó chặn mọi lệnh khác. Ví dụ `KEYS *` trên triệu key: dùng `SCAN` thay thế.

### 2.2. Kiểu dữ liệu

| Kiểu | Giống gì trong Java | Lệnh tiêu biểu | Dùng khi |
|---|---|---|---|
| String | `String`, số | `SET`, `GET`, `INCR`, `SET NX PX` | Cache một giá trị, bộ đếm, khóa |
| Hash | `Map<String,String>` | `HSET`, `HGET`, `HMGET` | Một đối tượng nhiều trường. Thùng rate limit dùng hash `tokens`, `ts` |
| List | `Deque` | `LPUSH`, `RPOP`, `BLPOP` | Hàng đợi đơn giản |
| Set | `Set` | `SADD`, `SISMEMBER` | Tập không trùng |
| Sorted set (zset) | `TreeMap` theo điểm | `ZADD`, `ZRANGEBYSCORE` | Bảng xếp hạng, cửa sổ trượt theo thời gian |
| Stream | Nhật ký chỉ ghi thêm | `XADD`, `XREADGROUP` | Hàng đợi có consumer group. Ở MiniBank việc này giao cho Kafka |

### 2.3. TTL và eviction
- **TTL** (time to live): key tự xóa sau một khoảng thời gian (`EXPIRE`, `PX`). Quy ước MiniBank: **mọi key đều có TTL**. Key không TTL là rò rỉ bộ nhớ chậm.
- **Eviction**: khi RAM đầy (`maxmemory`), Redis xóa bớt key theo `maxmemory-policy`:

| Chính sách | Hành vi | Hợp với |
|---|---|---|
| `noeviction` (mặc định) | Từ chối lệnh ghi khi đầy | Dữ liệu không được mất ngầm |
| `allkeys-lru` | Xóa key ít dùng gần đây nhất | Redis chỉ làm cache |
| `volatile-lru` | Chỉ xóa key có TTL, theo LRU | Vừa cache vừa dữ liệu cần giữ |
| `allkeys-lfu` / `volatile-lfu` | Theo tần suất dùng | Cache có "hàng nóng" rõ |
| `volatile-ttl` | Xóa key sắp hết hạn trước | Ít dùng |

MiniBank dùng chung một Redis cho cả cache lẫn OTP và idempotency, nên khi lên môi trường thật nên chọn `volatile-lru` hoặc tách Redis cache ra riêng. Không để eviction xóa ngầm key idempotency.

### 2.4. Lưu xuống đĩa (persistence)
- **RDB**: chụp toàn bộ dữ liệu theo chu kỳ. Khởi động nhanh, nhưng mất dữ liệu từ lần chụp cuối.
- **AOF**: ghi mọi lệnh ghi ra file. Mất ít hơn, tùy `appendfsync` (`always`, `everysec`, `no`).
- `compose.yaml` của MiniBank bật `--appendonly yes`, để khởi động lại container không mất OTP và key idempotency còn hạn.
- Dù bật AOF, Redis vẫn **không** thay được database: fsync mỗi giây nghĩa là có thể mất khoảng 1 giây ghi khi máy sập.

### 2.5. Các mẫu cache

| Mẫu | Đọc | Ghi | Ưu | Nhược |
|---|---|---|---|---|
| **Cache-aside** (lazy loading) | Tìm cache, trượt thì đọc DB rồi đặt vào cache | Ghi DB rồi **xóa** key cache | Đơn giản, chỉ cache thứ được đọc | Lần đọc đầu chậm, có cửa sổ dữ liệu cũ |
| Read-through | Thư viện cache tự đọc DB khi trượt | | Code gọn | Phụ thuộc thư viện |
| Write-through | | Ghi cache và DB cùng lúc | Cache luôn mới | Ghi chậm hơn, cache cả thứ không ai đọc |
| Write-behind | | Ghi cache trước, DB sau (bất đồng bộ) | Ghi rất nhanh | **Mất dữ liệu khi Redis chết**, cấm dùng với tiền |

`@Cacheable` / `@CacheEvict` của Spring là cache-aside. MiniBank chỉ dùng cache-aside.

### 2.6. Làm mất hiệu lực cache (cache invalidation)
- Khi sửa dữ liệu: **xóa** key cache, không ghi đè giá trị mới. Hai request ghi song song có thể ghi đè theo thứ tự sai, còn xóa thì lần đọc sau tự lấy bản đúng từ DB.
- Xóa cache **sau khi transaction commit**. Xóa trước commit thì một request đọc chen giữa sẽ nạp lại dữ liệu cũ vào cache.
- Luôn có TTL làm lưới an toàn: quên xóa ở đâu đó thì cùng lắm dữ liệu cũ sống hết TTL.

### 2.7. Ba sự cố cache kinh điển

| Sự cố | Chuyện gì xảy ra | Cách chống |
|---|---|---|
| **Stampede** (thundering herd) | Một key nóng hết hạn, 1.000 request cùng trượt và cùng đập vào DB | Khóa khi nạp lại (chỉ một request đọc DB, số còn lại chờ hoặc dùng bản cũ). Spring: `@Cacheable(sync = true)` khóa trong một bản app. Làm mới sớm trước khi hết hạn |
| **Penetration** | Gọi liên tục key không tồn tại (ví dụ số tài khoản bịa), lần nào cũng trượt cache và vào DB | Cache cả kết quả rỗng với TTL ngắn. Bloom filter chặn key chắc chắn không tồn tại. Validate đầu vào. Rate limit |
| **Avalanche** | Rất nhiều key hết hạn cùng một lúc (cùng nạp lúc khởi động), hoặc Redis chết | TTL cộng thêm một khoảng ngẫu nhiên (jitter). Redis có bản dự phòng. App chịu được khi Redis chết (fail-open có kiểm soát) |

### 2.8. Lua và tính nguyên tử
- Đọc rồi ghi bằng hai lệnh từ Java (`GET` rồi `SET`) **không** nguyên tử. Hai request có thể cùng đọc "còn 1 lượt" và cùng được qua.
- Cách sửa:
  - Lệnh có sẵn tính nguyên tử: `INCR`, `SET NX`.
  - `MULTI/EXEC` kèm `WATCH`.
  - **Script Lua**: Redis chạy cả script liền một mạch.
- MiniBank dùng Lua cho rate limit: `src/main/resources/ratelimit/token_bucket.lua`. Script lấy giờ bằng `redis.call('TIME')`, nên nhiều bản app lệch đồng hồ vẫn tính trên một đồng hồ chung.
- Giữ script **ngắn**: script chạy lâu chặn cả Redis.

### 2.9. Pipeline
- Gửi nhiều lệnh một lượt rồi đọc kết quả một lượt, tiết kiệm thời gian đi về mạng (RTT).
- Pipeline **không** nguyên tử. Lệnh của client khác vẫn có thể chen vào giữa. Cần nguyên tử thì dùng Lua hoặc `MULTI`.

### 2.10. Khóa phân tán
- Mẫu cơ bản: `SET lock:{tài-nguyên} {token-ngẫu-nhiên} NX PX 30000`.
  - `NX`: chỉ đặt khi chưa có, ai đặt được là người giữ khóa.
  - `PX`: tự mở khi người giữ chết.
  - **Token**: khi mở khóa phải so token, bằng Lua, để không xóa nhầm khóa của người khác (khóa mình đã hết hạn và người khác đã lấy).
- **Redlock** (khóa trên nhiều Redis độc lập) gây tranh cãi. Martin Kleppmann chỉ ra: tiến trình bị dừng lâu (GC, swap, mạng chậm) có thể tưởng mình còn giữ khóa sau khi khóa đã hết hạn. Đồng hồ lệch cũng phá vỡ giả định. antirez (tác giả Redis) đã phản biện. Kết luận thực dụng:
  - Khóa Redis hợp để **tránh làm trùng việc** (hiệu quả).
  - Khóa Redis **không đủ** để bảo đảm **đúng đắn**.
- **Fencing token**: mỗi lần cấp khóa kèm một số tăng dần. Nơi lưu dữ liệu từ chối lệnh ghi mang số nhỏ hơn số đã thấy. Trong MiniBank, vai trò này do MySQL làm: `SELECT ... FOR UPDATE`, cột `version` (khóa lạc quan), unique index.
- MiniBank **không** dùng khóa Redis để bảo vệ số dư. Khóa số dư là khóa dòng của MySQL trong transaction (F4).

### 2.11. Sentinel và Cluster (mức khái niệm)

| | Sentinel | Cluster |
|---|---|---|
| Giải quyết | Tính sẵn sàng: master chết thì tự bầu replica lên thay | Mở rộng: chia dữ liệu ra nhiều master (16384 slot) |
| Dữ liệu | Mỗi node có đủ dữ liệu | Mỗi master giữ một phần |
| Lưu ý | Replica đồng bộ bất đồng bộ, chuyển đổi có thể mất vài lệnh ghi cuối | Lệnh và script nhiều key phải cùng slot: dùng hash tag `{...}` trong tên key |

Bản dịch vụ có quản lý (ElastiCache, Memorystore...) làm sẵn phần này. MiniBank chạy một Redis đơn cho tới GĐ3.

## 3. Áp dụng vào MiniBank

### 3.1. Năm việc của Redis

| Việc | Key | TTL | Chức năng | Mất key thì sao |
|---|---|---|---|---|
| Rate limit dùng chung cho nhiều bản app | `rl:{read\|write}:{client}` (hash `tokens`, `ts`) | Thời gian hồi đầy + 1 giây | F0 (đã có), F8 đổi `client` từ IP sang userId | Client được thêm một đợt lượt. Không sai tiền |
| Chống trừ tiền 2 lần (T05) | `idem:{userId}:{key}` | 24 giờ | F4 | Unique index `(maker_id, idempotency_key)` ở MySQL chặn tiếp. Không sai tiền |
| Mã OTP (T09) | `otp:{transferId}` (hash `code`, `attempts`) | 5 phút | F7 | Khách phải xin OTP mới. Lệnh chưa trừ tiền |
| Cache biểu phí | `fees::{loại}` (Spring Cache tự thêm `::`) | 10 phút + jitter | F8 | Đọc lại từ bảng `fee_rules` |
| Token đã đăng xuất | `jwt:revoked:{jti}` | Bằng thời gian còn lại của token | F6 | Token đã đăng xuất dùng lại được tới khi hết hạn (tối đa 15 phút). Chấp nhận được, ghi rõ trong báo cáo bảo mật |
| Đếm đăng nhập sai | `login:fail:{username}` | 15 phút | F6 | Kẻ tấn công được đoán thêm vài lần |

Quy ước key: chữ thường, ngăn bằng dấu hai chấm, dạng `<mục-đích>:<phạm-vi>:<id>`. Xem [quy ước đặt tên](../quy-uoc/).

### 3.2. Vì sao KHÔNG cache số dư
1. Số dư thay đổi liên tục. Cache-aside luôn có cửa sổ giữa lúc ghi DB và lúc xóa cache, nên cache có thể trả số dư cũ. Khách thấy sai số dư là sự cố nghiêm trọng.
2. Quyết định cho chuyển tiền phải dựa trên số dư **đã khóa trong transaction** (`SELECT ... FOR UPDATE`), không dựa trên bản sao ở nơi khác.
3. Đọc số dư theo khóa chính đã rất nhanh với index. Cache không đáng đổi lấy rủi ro.
4. Nếu sau này đo thấy màn hình tổng quan bị chậm, cân nhắc read replica hoặc CQRS ([05-event-driven](05-event-driven.md)), và hiển thị kèm "cập nhật lúc ...". Không cache trong luồng chuyển tiền.

### 3.3. Khi Redis chết
- **Rate limit**: cho qua và ghi cảnh báo (fail-open), xem [ADR-0006](../adr/0006-rate-limit-redis-fail-open.md). Đã kiểm thật ngày 16/12/2026: request trả 201 trong khoảng 0,24 giây nhờ `timeout: 200ms`.
- **Idempotency (F4)**: không dừng hệ thống. Unique index ở MySQL vẫn chặn trùng, chỉ là chặn muộn hơn.
- **OTP (F7)**: không tạo được OTP thì **từ chối** lệnh cần OTP (fail-closed). Cho qua không OTP là lỗ hổng.
- **Cache biểu phí (F8)**: đọc thẳng DB.
- **Thu hồi token (F6)**: cần chọn một trong hai. Từ chối mọi token thì an toàn hơn nhưng làm khách bị đăng xuất hàng loạt. Cho qua thì token đã thu hồi dùng lại được tạm thời. Quyết định này ghi ADR khi làm F6.
- **Health**: Redis chết thì `/actuator/health` trả 503, nhưng `/actuator/health/readiness` vẫn 200 (đo ngày 16/12/2026). Load balancer và K8s phải kiểm readiness/liveness, xem [08-quan-sat-va-van-hanh](08-quan-sat-va-van-hanh.md).

## 4. Cách làm từng bước

### F0. Rate limit bằng Redis (đã làm)
1. Thêm `spring-boot-starter-data-redis`, cấu hình `spring.data.redis.host/port`, đặt `timeout: 200ms` và `connect-timeout: 500ms`.
2. Tách interface `RateLimiter` thành hai bản: `InMemoryRateLimiter` và `RedisRateLimiter`. Chọn bằng `minibank.rate-limit.store`.
3. Viết `token_bucket.lua`: đọc `HMGET`, cộng bù lượt, trừ 1, ghi `HSET`, đặt `PEXPIRE`. Gọi qua `RedisScript.of(...)` và `StringRedisTemplate.execute`.
4. Bọc lời gọi trong `try/catch (DataAccessException)` để fail-open.
5. Test với Testcontainers (`RedisRateLimiterTest`): hai đối tượng limiter dùng chung bộ đếm, 100 luồng đồng thời chỉ qua đúng `capacity` lượt, Redis chết thì cho qua và không treo.

### F4. Idempotency key
1. Filter hoặc service đọc header `Idempotency-Key`. Thiếu thì trả 400.
2. `SET idem:{userId}:{key} "PROCESSING" NX EX 86400`. Không đặt được thì đọc giá trị:
   - Đang là `PROCESSING` → 409 "Lệnh đang xử lý".
   - Đã có kết quả → trả lại đúng kết quả cũ.
3. Lưu kèm băm SHA-256 của body. Cùng key mà body khác thì trả 422.
4. Transaction thành công thì ghi kết quả (id lệnh chuyển, mã trạng thái) vào key. Thất bại do lỗi nghiệp vụ thì cũng ghi lại kết quả lỗi. Thất bại do lỗi hệ thống thì xóa key để khách thử lại.
5. Unique index ở MySQL là chốt cuối. Bắt `DataIntegrityViolationException` và trả về lệnh đã có.

### F7. OTP
1. Sinh 6 số bằng `SecureRandom`, không dùng `Random`.
2. `HSET otp:{transferId} code <băm của mã> attempts 0` và `EXPIRE 300`. Lưu **bản băm**, không lưu mã gốc.
3. Kiểm mã: `HINCRBY attempts 1` trong cùng script Lua với bước so mã. Quá 5 lần thì xóa key và hủy lệnh.
4. Đúng mã thì `DEL` key ngay để mã không dùng lại được.

### F8. Cache biểu phí
1. `@EnableCaching`, cấu hình `RedisCacheConfiguration` với TTL 10 phút, serializer JSON và tiền tố key.
2. `@Cacheable(cacheNames = "fees", key = "#type", sync = true)` trên hàm đọc.
3. `@CacheEvict(cacheNames = "fees", allEntries = true)` trên hàm sửa. Để chắc chắn xóa sau commit, đặt việc xóa trong `@TransactionalEventListener(phase = AFTER_COMMIT)`.
4. Đo số câu SELECT `fee_rules` trước và sau, ghi vào báo cáo hiệu năng.

## 5. Lỗi hay gặp và đánh đổi
- Quên TTL, Redis phình dần tới lúc bị eviction hoặc từ chối ghi.
- Dùng serializer mặc định của Java (`JdkSerializationRedisSerializer`): khó đọc, đổi class là lỗi giải mã. Dùng String hoặc JSON.
- Lệnh chặn Redis: `KEYS`, `FLUSHALL` trên môi trường thật, script Lua dài, giá trị rất lớn (hàng MB).
- Không đặt timeout. Mặc định chờ lâu, nên Redis chậm làm cả app treo theo.
- Coi Redis là nguồn sự thật cho dữ liệu tiền.
- Xóa cache trước khi transaction commit.
- Khóa phân tán không có token, mở nhầm khóa của người khác.
- Cluster: script hoặc lệnh nhiều key mà key nằm khác slot.
- Đánh đổi chung: thêm Redis là thêm một thứ phải vận hành, giám sát, sao lưu. Đổi lại là tốc độ và các tính năng TTL, đếm nguyên tử.

## 6. Câu hỏi phỏng vấn
1. **Redis đơn luồng sao lại nhanh?** Dữ liệu ở RAM, không có khóa, I/O ghép kênh (epoll). Nút thắt thường là mạng chứ không phải CPU. Bản 6 trở đi có thêm luồng cho I/O mạng.
2. **Cache-aside: khi sửa dữ liệu thì cập nhật cache hay xóa cache?** Xóa, và xóa sau commit. Ghi đè có thể ghi sai thứ tự khi hai request chạy song song.
3. **Stampede, penetration, avalanche khác nhau thế nào, chống ra sao?** Xem bảng mục 2.7.
4. **Vì sao không cache số dư?** Xem mục 3.2: dữ liệu đổi liên tục, quyết định phải dựa trên dòng đã khóa trong transaction.
5. **Rate limit làm bằng `GET` rồi `SET` sai ở đâu?** Không nguyên tử, hai request cùng qua. Sửa bằng Lua hoặc `INCR`.
6. **Khóa phân tán bằng Redis có an toàn không?** Đủ để tránh làm trùng việc, không đủ để bảo đảm đúng. Cần fencing token hoặc ràng buộc ở database.
7. **RDB và AOF khác gì? Bật AOF rồi có thay được database không?** Không. Vẫn có thể mất dữ liệu ghi gần nhất, và không có transaction hay ràng buộc như MySQL.
8. **Redis chết thì MiniBank xử lý thế nào?** Mỗi việc một chính sách: rate limit cho qua, OTP từ chối, cache đọc DB, idempotency có MySQL chặn tiếp.
9. **Chọn `maxmemory-policy` nào?** Redis chỉ làm cache thì `allkeys-lru`. Lẫn dữ liệu cần giữ thì `volatile-lru` hoặc tách instance.

## 7. Đọc thêm
- Tài liệu Redis: https://redis.io/docs/ (các mục data types, keyspace và TTL, eviction, persistence, Lua scripting, distributed locks).
- Spring Data Redis: https://docs.spring.io/spring-data/redis/reference/
- Spring cache abstraction: https://docs.spring.io/spring-framework/reference/integration/cache.html
- Martin Kleppmann, *How to do distributed locking*: https://martin.kleppmann.com/2016/02/08/how-to-do-distributed-locking.html. Phản biện của antirez, *Is Redlock safe?*: http://antirez.com/news/101
- Martin Kleppmann, *Designing Data-Intensive Applications* (O'Reilly), chương về replication và về sự cố trong hệ phân tán.
