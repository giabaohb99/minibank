package vn.io.baohuynh.minibank.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import vn.io.baohuynh.minibank.support.IntegrationTest;

/** F1 qua API, trên MySQL thật. Mỗi test tự tạo khách với CCCD ngẫu nhiên, không giả định bảng rỗng. */
@TestPropertySource(properties = {"minibank.rate-limit.read.capacity=1000", "minibank.rate-limit.write.capacity=1000"})
@ExtendWith(OutputCaptureExtension.class)
class CustomerApiTest extends IntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    // ---------- Tạo hồ sơ ----------

    @Test
    void registerReturns201WithLocationAndMaskedNationalId() throws Exception {
        String nationalId = randomNationalId();

        register("  Nguyễn   Văn An ", nationalId, "0901234567")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/v1/customers/\\d{8}")))
                .andExpect(jsonPath("$.cif_no").value(matchesPattern("\\d{8}")))
                .andExpect(jsonPath("$.full_name").value("Nguyễn Văn An"))
                .andExpect(jsonPath("$.fullName").doesNotExist())
                .andExpect(jsonPath("$.national_id").value(nationalId.substring(0, 4) + "******" + nationalId.substring(10)))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.id").doesNotExist())          // không lộ id nội bộ
                .andExpect(jsonPath("$.version").doesNotExist());
    }

    @Test
    void invalidFieldsAre400WithEveryFieldError() throws Exception {
        register("", "07912345678", "901234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.full_name").exists())
                .andExpect(jsonPath("$.errors.national_id").value("CCCD phải đúng 12 chữ số"))
                .andExpect(jsonPath("$.errors.phone").exists());
    }

    @Test
    void camelCaseBodyIsNotAccepted() throws Exception {
        // API chỉ nhận snake_case. Gửi kiểu cũ thì các field bị bỏ qua, nên bị báo thiếu.
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName": "Kiểu Cũ", "nationalId": "%s", "phone": "0900000001"}""".formatted(randomNationalId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.full_name").exists())
                .andExpect(jsonPath("$.errors.national_id").exists());
    }

    @Test
    void duplicateNationalIdIs409AndNeverLogsTheFullNumber(CapturedOutput output) throws Exception {
        String nationalId = randomNationalId();
        register("Lê Văn Cường", nationalId, "0911111111").andExpect(status().isCreated());

        register("Người Khác", nationalId, "0922222222")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("******")));

        // T13: dù MySQL báo "Duplicate entry '<CCCD đầy đủ>'", không dòng log nào được chứa số đó.
        assertThat(output.getAll()).doesNotContain(nationalId);
        assertThat(output.getAll()).contains(nationalId.substring(0, 4) + "******");   // log có, nhưng đã che
    }

    /**
     * 10 request cùng một CCCD bắn cùng lúc. Nếu kiểm trùng bằng "SELECT xem có chưa rồi INSERT"
     * thì nhiều request cùng thấy "chưa có" và cùng lưu. Unique index bảo đảm đúng 1 thành công.
     */
    @Test
    void concurrentRegistrationsWithSameNationalIdCreateOnlyOne() throws Exception {
        String nationalId = randomNationalId();
        int threads = 10;
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                String phone = "09" + String.format("%08d", i);
                Callable<Integer> call = () -> {
                    start.await();                                     // mọi luồng xuất phát cùng lúc
                    return register("Song Song", nationalId, phone).andReturn().getResponse().getStatus();
                };
                results.add(pool.submit(call));
            }
            start.countDown();
        }

        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> result : results) {
            statuses.add(result.get());
        }
        assertThat(statuses).containsOnly(201, 409);
        assertThat(statuses).filteredOn(s -> s == 201).hasSize(1);
    }

    // ---------- Xem, tra cứu ----------

    @Test
    void mapsBothCustomerTimesAcrossVietnamMidnight() throws Exception {
        String cifNo = cifOf(register("Kiểm tra thời gian", randomNationalId(), "0933333333")
                .andExpect(jsonPath("$.time_created").isString())
                .andExpect(jsonPath("$.time_updated").isString()));
        jdbc.update("UPDATE customers SET created_at_epoch_us = ?, updated_at_epoch_us = ? WHERE cif_no = ?",
                1_797_437_233_048_612L, 1_797_444_433_048_612L, cifNo);

        mvc.perform(get("/api/v1/customers/{cifNo}", cifNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.time_created").value("16/12/2026 23:07:13"))
                .andExpect(jsonPath("$.time_updated").value("17/12/2026 01:07:13"))
                .andExpect(jsonPath("$.createdAt").doesNotExist())
                .andExpect(jsonPath("$.updatedAt").doesNotExist());
    }

    @Test
    void getByCifNoAndUnknownCifIs404() throws Exception {
        String cifNo = cifOf(register("Phạm Thị Dung", randomNationalId(), "0933333333"));

        mvc.perform(get("/api/v1/customers/{cifNo}", cifNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.full_name").value("Phạm Thị Dung"));
        mvc.perform(get("/api/v1/customers/99999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Không tìm thấy"));
    }

    @Test
    void lookupByNationalIdUsesBodyNotUrl() throws Exception {
        String nationalId = randomNationalId();
        String cifNo = cifOf(register("Võ Văn Em", nationalId, "0944444444"));

        lookup(nationalId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cif_no").value(cifNo));
        lookup(randomNationalId())
                .andExpect(status().isNotFound());
        lookup("123")
                .andExpect(status().isBadRequest());
    }

    // ---------- Tìm kiếm ----------

    @Test
    void searchByNamePrefixIgnoresVietnameseDiacriticsAndCase() throws Exception {
        String cifNo = cifOf(register("Trần Thị Bích Ngọc", randomNationalId(), "0955555555"));

        mvc.perform(get("/api/v1/customers").param("q", "tran thi bich"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].cif_no", hasItem(cifNo)));
    }

    @Test
    void searchByPhoneAndByCifNo() throws Exception {
        String phone = "08" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        String cifNo = cifOf(register("Đỗ Văn Giang", randomNationalId(), phone));

        mvc.perform(get("/api/v1/customers").param("q", phone))
                .andExpect(jsonPath("$.content[*].cif_no", hasItem(cifNo)));
        mvc.perform(get("/api/v1/customers").param("q", cifNo))
                .andExpect(jsonPath("$.total_elements").value(1))
                .andExpect(jsonPath("$.content[0].cif_no").value(cifNo));
    }

    @Test
    void percentSignIsSearchedLiterallyNotAsWildcard() throws Exception {
        register("Hoàng Văn Hải", randomNationalId(), "0966666666");

        mvc.perform(get("/api/v1/customers").param("q", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(0));   // không ai tên bắt đầu bằng "%"
    }

    @Test
    void pageSizeIsCappedAt100() throws Exception {
        mvc.perform(get("/api/v1/customers").param("size", "5000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.page").value(0));
    }

    // ---------- Hàm phụ ----------

    private ResultActions register(String fullName, String nationalId, String phone) throws Exception {
        return mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                {"full_name": "%s", "national_id": "%s", "phone": "%s"}""".formatted(fullName, nationalId, phone)));
    }

    private ResultActions lookup(String nationalId) throws Exception {
        return mvc.perform(post("/api/v1/customers/lookup").contentType(MediaType.APPLICATION_JSON)
                .content("{\"national_id\": \"" + nationalId + "\"}"));
    }

    private static String cifOf(ResultActions created) throws Exception {
        return JsonPath.read(created.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.cif_no");
    }

    /** 079 (mã TP.HCM) + 9 số ngẫu nhiên. Trùng giữa các test gần như không thể. */
    static String randomNationalId() {
        return "079" + String.format("%09d", ThreadLocalRandom.current().nextLong(1_000_000_000L));
    }
}
