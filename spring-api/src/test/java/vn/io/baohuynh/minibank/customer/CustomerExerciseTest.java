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

    // ===== Bài F1.1: khóa và mở khóa hồ sơ =====

    @Disabled("Bài F1.1: xóa dòng này khi bắt đầu làm")
    @Test
    void lockThenUnlockCustomer() throws Exception {
        String cifNo = newCustomer();

        mvc.perform(post("/api/v1/customers/{cifNo}/lock", cifNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));
        mvc.perform(get("/api/v1/customers/{cifNo}", cifNo))
                .andExpect(jsonPath("$.status").value("LOCKED"));          // đã lưu xuống DB thật

        mvc.perform(post("/api/v1/customers/{cifNo}/unlock", cifNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Disabled("Bài F1.1: xóa dòng này khi bắt đầu làm")
    @Test
    void lockingTwiceIs409AndUnlockingActiveIs409() throws Exception {
        String cifNo = newCustomer();
        mvc.perform(post("/api/v1/customers/{cifNo}/lock", cifNo)).andExpect(status().isOk());

        mvc.perform(post("/api/v1/customers/{cifNo}/lock", cifNo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Khách hàng " + cifNo + " đang ở trạng thái LOCKED, không thể khóa"));

        mvc.perform(post("/api/v1/customers/{cifNo}/unlock", cifNo)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/customers/{cifNo}/unlock", cifNo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Khách hàng " + cifNo + " đang ở trạng thái ACTIVE, không thể mở khóa"));
    }

    @Disabled("Bài F1.1: xóa dòng này khi bắt đầu làm")
    @Test
    void lockingUnknownCustomerIs404() throws Exception {
        mvc.perform(post("/api/v1/customers/99999999/lock"))
                .andExpect(status().isNotFound());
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
        mvc.perform(post("/api/v1/customers/{cifNo}/lock", cifNo)).andExpect(status().isOk());

        mvc.perform(patch("/api/v1/customers/{cifNo}", cifNo).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\": \"0987654321\"}"))
                .andExpect(status().isConflict());
    }

    private String newCustomer() throws Exception {
        String body = mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName": "Bài Tập", "nationalId": "%s", "phone": "0900000000"}"""
                        .formatted(CustomerApiTest.randomNationalId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.cifNo");
    }
}
