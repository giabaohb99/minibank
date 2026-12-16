package vn.io.baohuynh.minibank.shared.time;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Đồng hồ dùng chung, giờ UTC. Service lấy giờ qua Clock thay vì gọi Instant.now() rải rác,
 * để test thay được bằng đồng hồ cố định (ví dụ kiểm hạn mức "trong ngày" lúc 23:59 và 00:01).
 */
@Configuration
public class ClockConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
