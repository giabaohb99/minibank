package vn.io.baohuynh.minibank.account;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test tích hợp: dựng cả ứng dụng (controller, service, JPA, Flyway, H2, filter) và gọi API qua MockMvc,
 * không cần mở cổng mạng thật. Rate limit nới rộng để các test không chặn nhau.
 */
@SpringBootTest(properties = {"minibank.rate-limit.read.capacity=1000", "minibank.rate-limit.write.capacity=1000"})
@AutoConfigureMockMvc
@DirtiesContext
class AccountApiTest {

    @Autowired
    MockMvc mvc;

    private String open(String ownerName) throws Exception {
        String body = mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\": \"" + ownerName + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.number");
    }

    @Test
    void openAccountReturns201WithLocationAndZeroBalance() throws Exception {
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\": \"  Nguyễn Văn An  \"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/v1/accounts/1\\d{8}")))
                .andExpect(jsonPath("$.number").value(matchesPattern("1\\d{8}")))
                .andExpect(jsonPath("$.ownerName").value("Nguyễn Văn An"))
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.id").doesNotExist());           // không lộ id nội bộ
    }

    @Test
    void getAccountByNumber() throws Exception {
        String number = open("Trần Thị Bình");

        mvc.perform(get("/api/v1/accounts/" + number))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Trần Thị Bình"));
    }

    @Test
    void unknownAccountIs404ProblemDetail() throws Exception {
        mvc.perform(get("/api/v1/accounts/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", "application/problem+json"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Không tìm thấy tài khoản 999999999"));
    }

    @Test
    void blankOwnerNameIs400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("{\"ownerName\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerName").value("Tên chủ tài khoản không được để trống"));
    }

    @Test
    void brokenJsonIs400() throws Exception {
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("{ownerName"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("JSON không đọc được"));
    }

    @Test
    void depositAddsToBalance() throws Exception {
        String number = open("Lê Văn Cường");
        String url = "/api/v1/accounts/" + number + "/deposits";

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{\"amount\": 500000}"))
                .andExpect(status().isOk());
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{\"amount\": 0.10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500000.10));

        mvc.perform(get("/api/v1/accounts/" + number))                  // đọc lại từ database
                .andExpect(jsonPath("$.balance").value(500000.10));
    }

    @Test
    void invalidDepositAmountsAreRejected() throws Exception {
        String url = "/api/v1/accounts/" + open("Phạm Thị Dung") + "/deposits";

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{\"amount\": -1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Số tiền nạp phải lớn hơn 0"));
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{\"amount\": 1.005}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Số tiền tối đa 2 chữ số thập phân"));
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Thiếu số tiền"));
    }

    @Test
    void depositToUnknownAccountIs404() throws Exception {
        mvc.perform(post("/api/v1/accounts/999999999/deposits").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listReturnsOpenedAccounts() throws Exception {
        open("Võ Văn Em");
        mvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].ownerName", hasItem("Võ Văn Em")));
    }

    @Test
    void everyResponseCarriesARequestId() throws Exception {
        mvc.perform(get("/api/v1/accounts"))
                .andExpect(header().string("X-Request-Id", matchesPattern("[0-9a-f-]{36}")));
        mvc.perform(get("/api/v1/accounts").header("X-Request-Id", "client-abc-123"))
                .andExpect(header().string("X-Request-Id", "client-abc-123"));
        mvc.perform(get("/api/v1/accounts").header("X-Request-Id", "bad id <script>"))
                .andExpect(header().string("X-Request-Id", matchesPattern("[0-9a-f-]{36}")));
    }

    @Test
    void healthIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
