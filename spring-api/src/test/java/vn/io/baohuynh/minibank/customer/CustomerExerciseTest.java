package vn.io.baohuynh.minibank.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import vn.io.baohuynh.minibank.support.IntegrationTest;

/**
 * BÀI TẬP F1 (anh tự làm). Đề và gợi ý: docs/giao-an/gd2/f1-khach-hang.md, phần C2.
 *
 * Cách làm: xóa dòng @Disabled của MỘT bài, chạy test thấy đỏ, viết code cho tới khi xanh,
 * rồi mới sang bài tiếp theo. Không sửa nội dung test (trừ khi bài giảng cho phép).
 */
@TestPropertySource(properties = {"minibank.rate-limit.read.capacity=1000", "minibank.rate-limit.write.capacity=1000"})
class CustomerExerciseTest extends IntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    // ===== Bài F1.1: khóa và mở khóa hồ sơ =====

    @Test
    void lockThenUnlockCustomer() throws Exception {
        String cifNo = newCustomer();
        long initialTime = 1_797_437_233_048_612L;
        jdbc.update("UPDATE customers SET created_at_epoch_us = ?, updated_at_epoch_us = ? WHERE cif_no = ?",
                initialTime, initialTime, cifNo);

        changeStatus(cifNo, "LOCKED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"))
                .andExpect(jsonPath("$.time_created").value("16/12/2026 23:07:13"));
        mvc.perform(get("/api/v1/customers/{cifNo}", cifNo))
                .andExpect(jsonPath("$.status").value("LOCKED"));          // đã lưu xuống DB thật

        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject(
                "SELECT updated_at_epoch_us FROM customers WHERE cif_no = ?", Long.class, cifNo))
                .isNotEqualTo(initialTime);

        changeStatus(cifNo, "ACTIVE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void lockingTwiceIs409AndUnlockingActiveIs409() throws Exception {
        String cifNo = newCustomer();
        changeStatus(cifNo, "LOCKED").andExpect(status().isOk());

        changeStatus(cifNo, "LOCKED")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Khách hàng " + cifNo + " đang ở trạng thái LOCKED, không thể khóa"));

        changeStatus(cifNo, "ACTIVE").andExpect(status().isOk());
        changeStatus(cifNo, "ACTIVE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Khách hàng " + cifNo + " đang ở trạng thái ACTIVE, không thể mở khóa"));
    }

    @Test
    void lockingUnknownCustomerIs404() throws Exception {
        changeStatus("99999999", "LOCKED")
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidStatusBody() throws Exception {
        changeStatus("123", "SUSPENDED")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cif_no").exists())
                .andExpect(jsonPath("$.errors.status").exists());
    }

    // ===== Bài F1.2: đổi số điện thoại =====

    @Disabled("Bài F1.2: xóa dòng này khi bắt đầu làm")
    @Test
    void changePhone() throws Exception {
        String cifNo = newCustomer();

        mvc.perform(patch("/api/v1/customers/{cifNo}", cifNo).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\": \"0987654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("0987654321"));
        mvc.perform(get("/api/v1/customers/{cifNo}", cifNo))
                .andExpect(jsonPath("$.phone").value("0987654321"));
    }

    @Disabled("Bài F1.2: xóa dòng này khi bắt đầu làm")
    @Test
    void invalidPhoneIs400AndUnknownCustomerIs404() throws Exception {
        String cifNo = newCustomer();

        mvc.perform(patch("/api/v1/customers/{cifNo}", cifNo).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\": \"12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists());
        mvc.perform(patch("/api/v1/customers/99999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\": \"0987654321\"}"))
                .andExpect(status().isNotFound());
    }

    @Disabled("Bài F1.2: xóa dòng này khi bắt đầu làm")
    @Test
    void lockedCustomerCannotChangePhone() throws Exception {
        // Làm sau F1.1. Hồ sơ đang khóa thì không cho sửa: 409.
        String cifNo = newCustomer();
        changeStatus(cifNo, "LOCKED").andExpect(status().isOk());

        mvc.perform(patch("/api/v1/customers/{cifNo}", cifNo).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\": \"0987654321\"}"))
                .andExpect(status().isConflict());
    }

    private org.springframework.test.web.servlet.ResultActions changeStatus(String cifNo, String status)
            throws Exception {
        return mvc.perform(post("/api/v1/customers/status").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"cif_no": "%s", "status": "%s"}""".formatted(cifNo, status)));
    }

    private String newCustomer() throws Exception {
        String body = mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"full_name": "Bài Tập", "national_id": "%s", "phone": "0900000000"}"""
                        .formatted(CustomerApiTest.randomNationalId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.cif_no");
    }
}
