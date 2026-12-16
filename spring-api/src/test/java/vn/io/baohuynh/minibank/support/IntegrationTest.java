package vn.io.baohuynh.minibank.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Lớp cha cho test tích hợp: dựng cả ứng dụng, nối vào MySQL và Redis THẬT chạy trong Docker.
 *
 * Mẫu "singleton container": 2 container bật một lần cho cả lượt chạy test (khối static),
 * mọi lớp test con dùng chung. Không tắt bằng tay: Testcontainers tự dọn khi JVM kết thúc.
 * Bật mỗi lớp test một MySQL thì mỗi lần mất 5-10 giây, 20 lớp test là vài phút chỉ để chờ.
 *
 * Vì dùng chung database, test KHÔNG được giả định bảng đang rỗng. Tạo dữ liệu riêng rồi kiểm dữ liệu
 * của mình (ví dụ hasItem thay vì đếm tổng số dòng).
 *
 * Cần Docker đang chạy. Không có Docker thì test báo lỗi ngay từ đầu.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @SuppressWarnings("resource")
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7.4").withExposedPorts(6379);

    static {
        MYSQL.start();
        REDIS.start();
    }

    /** Ghi đè cấu hình kết nối bằng địa chỉ của container (cổng ngẫu nhiên do Docker cấp). */
    @DynamicPropertySource
    static void connectionProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Autowired
    protected StringRedisTemplate redis;

    /** Xóa sạch Redis trước mỗi test: lượt rate limit còn sót từ test trước không được ảnh hưởng test sau. */
    @BeforeEach
    void clearRedis() {
        redis.execute((RedisCallback<Void>) connection -> {
            connection.serverCommands().flushAll();
            return null;
        });
    }
}
