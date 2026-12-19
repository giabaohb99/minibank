package vn.io.baohuynh.minibank.customer.application;

import java.time.Clock;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.io.baohuynh.minibank.customer.domain.Customer;
import vn.io.baohuynh.minibank.customer.domain.CustomerNotFoundException;
import vn.io.baohuynh.minibank.customer.domain.CustomerRepository;
import vn.io.baohuynh.minibank.customer.domain.CustomerStatus;
import vn.io.baohuynh.minibank.customer.domain.DuplicateNationalIdException;
import vn.io.baohuynh.minibank.shared.error.ConstraintViolations;
import vn.io.baohuynh.minibank.shared.privacy.Masking;
import vn.io.baohuynh.minibank.shared.validation.PhoneNumber;

/** Ca sử dụng của hồ sơ khách hàng: tạo, xem, tìm. */
@Service
public class CustomerService {

    static final int MAX_PAGE_SIZE = 100;
    private static final String UNIQUE_NATIONAL_ID = "uk_customers_national_id";
    private static final Pattern PHONE = Pattern.compile(PhoneNumber.REGEX);
    private static final Pattern CIF_NO = Pattern.compile("\\d{8}");
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customers;
    private final Clock clock;

    public CustomerService(CustomerRepository customers, Clock clock) {
        this.customers = customers;
        this.clock = clock;
    }

    /**
     * Tạo hồ sơ mới. CCCD trùng thì ném DuplicateNationalIdException (409).
     *
     * Không kiểm trùng bằng existsByNationalId() trước khi lưu: 2 request cùng lúc
     * sẽ cùng thấy
     * "chưa có" rồi cùng lưu. Người chặn đúng duy nhất là unique index trong MySQL;
     * ở đây chỉ việc
     * bắt lỗi vi phạm ràng buộc đó và đổi thành lỗi nghiệp vụ. Có test chứng minh:
     * CustomerApiTest.concurrentRegistrationsWithSameNationalIdCreateOnlyOne.
     */
    @Transactional
    public Customer register(String fullName, String nationalId, String phone) {
        Customer customer = new Customer(fullName, nationalId, phone, clock.instant());
        try {
            customers.saveAndFlush(customer); // INSERT chạy ngay, lỗi trùng nổ ra ở đây
        } catch (DataIntegrityViolationException e) {
            if (ConstraintViolations.violates(e, UNIQUE_NATIONAL_ID)) {
                throw new DuplicateNationalIdException(nationalId);
            }
            throw e; // lỗi ràng buộc khác: không đoán, để lưới an toàn trả 500
        }
        customer.assignCifNo(); // commit sẽ tự UPDATE cif_no (dirty checking)
        log.info("Tạo hồ sơ khách hàng {} (CCCD {})", customer.getCifNo(), Masking.nationalId(nationalId));
        return customer;
    }

    @Transactional(readOnly = true)
    public Customer get(String cifNo) {
        return customers.findByCifNo(cifNo).orElseThrow(() -> new CustomerNotFoundException(cifNo));
    }

    @Transactional
    public Customer changeStatus(String cifNo, CustomerStatus status) {
        Customer customer = get(cifNo);
        customer.changeStatus(status, clock.instant());
        return customer;
    }

    /**
     * Tra theo CCCD. Gọi qua POST có body, để số CCCD không nằm trên URL (URL hay
     * bị ghi log ở proxy).
     */
    @Transactional(readOnly = true)
    public Customer getByNationalId(String nationalId) {
        return customers.findByNationalId(nationalId).orElseThrow(CustomerNotFoundException::byNationalId);
    }

    /**
     * Tìm cho giao dịch viên. q là:
     * - 10 số bắt đầu bằng 0: số điện thoại;
     * - 8 số: mã CIF;
     * - còn lại: phần đầu họ tên. Bảng dùng collation utf8mb4_0900_ai_ci nên "tran
     * thi" khớp "Trần Thị".
     * Không có q: tất cả, mới nhất trước.
     */
    @Transactional(readOnly = true)
    public Page<Customer> search(String q, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "id"));
        if (q == null || q.isBlank()) {
            return customers.findAll(pageable);
        }
        String term = q.strip();
        if (PHONE.matcher(term).matches()) {
            return customers.findByPhone(term, pageable);
        }
        if (CIF_NO.matcher(term).matches()) {
            return customers.findByCifNo(term)
                    .<Page<Customer>>map(c -> new PageImpl<>(List.of(c), pageable, 1))
                    .orElseGet(() -> Page.empty(pageable));
        }
        return customers.findByFullNameStartingWith(term.replaceAll("\\s+", " "), pageable);
    }
}
