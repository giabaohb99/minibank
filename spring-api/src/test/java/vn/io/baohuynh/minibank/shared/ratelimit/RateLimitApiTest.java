package vn.io.baohuynh.minibank.shared.ratelimit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Đặt giới hạn rất nhỏ rồi gọi vượt để thấy 429. Đổ thẻ cực chậm để test không phụ thuộc tốc độ máy. */
@SpringBootTest(properties = {
        "minibank.rate-limit.read.capacity=3", "minibank.rate-limit.read.refill-per-second=0.001",
        "minibank.rate-limit.write.capacity=1", "minibank.rate-limit.write.refill-per-second=0.001"})
@AutoConfigureMockMvc
@DirtiesContext
class RateLimitApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void readsAreBlockedAfterCapacityWithRetryAfter() throws Exception {
        String ip = "10.0.0.1";
        for (int remaining = 2; remaining >= 0; remaining--) {
            mvc.perform(get("/api/v1/accounts").with(r -> { r.setRemoteAddr(ip); return r; }))
                    .andExpect(status().isOk())
                    .andExpect(header().string(RateLimitFilter.LIMIT_HEADER, "3"))
                    .andExpect(header().string(RateLimitFilter.REMAINING_HEADER, String.valueOf(remaining)));
        }

        mvc.perform(get("/api/v1/accounts").with(r -> { r.setRemoteAddr(ip); return r; }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(header().exists("X-Request-Id"))              // request bị chặn vẫn có mã để tra log
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.title").value("Gọi quá nhiều"));

        mvc.perform(get("/api/v1/accounts").with(r -> { r.setRemoteAddr("10.0.0.2"); return r; }))
                .andExpect(status().isOk());                             // IP khác không bị ảnh hưởng
    }

    @Test
    void writesHaveTheirOwnStricterLimit() throws Exception {
        String ip = "10.0.0.3";
        String body = "{\"ownerName\": \"Hacker\"}";
        mvc.perform(post("/api/v1/accounts").with(r -> { r.setRemoteAddr(ip); return r; })
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/accounts").with(r -> { r.setRemoteAddr(ip); return r; })
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests());

        mvc.perform(get("/api/v1/accounts").with(r -> { r.setRemoteAddr(ip); return r; }))
                .andExpect(status().isOk());                             // hết lượt ghi nhưng vẫn đọc được
    }

    @Test
    void healthCheckIsNeverLimited() throws Exception {
        for (int i = 0; i < 10; i++) {
            mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        }
    }
}
