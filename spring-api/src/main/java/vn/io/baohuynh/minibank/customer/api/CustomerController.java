package vn.io.baohuynh.minibank.customer.api;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.io.baohuynh.minibank.customer.api.dto.ChangeCustomerStatusRequest;
import vn.io.baohuynh.minibank.customer.api.dto.CustomerResponse;
import vn.io.baohuynh.minibank.customer.api.dto.LookupCustomerRequest;
import vn.io.baohuynh.minibank.customer.api.dto.RegisterCustomerRequest;
import vn.io.baohuynh.minibank.customer.application.CustomerService;
import vn.io.baohuynh.minibank.customer.domain.CustomerStatus;
import vn.io.baohuynh.minibank.shared.web.PageResponse;

/**
 * API hồ sơ khách hàng (F1). Người gọi là giao dịch viên; phân quyền thêm ở F6.
 * Định danh công khai của hồ sơ là mã CIF.
 */
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    /**
     * POST /api/v1/customers → 201, Location: /api/v1/customers/{cifNo}. CCCD trùng
     * → 409.
     */
    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegisterCustomerRequest request) {
        CustomerResponse created = CustomerResponse.from(
                service.register(request.fullName(), request.nationalId(), request.phone()));
        return ResponseEntity.created(URI.create("/api/v1/customers/" + created.cifNo())).body(created);
    }

    @GetMapping("/{cifNo}")
    public CustomerResponse get(@PathVariable String cifNo) {
        return CustomerResponse.from(service.get(cifNo));
    }

    /** GET /api/v1/customers?q=tran thi&page=0&size=20. size tối đa 100. */
    @GetMapping
    public PageResponse<CustomerResponse> search(@RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.from(service.search(q, page, size), CustomerResponse::from);
    }

    /** POST /api/v1/customers/lookup, body {"nationalId": "..."} → 200 hoặc 404. */
    @PostMapping("/lookup")
    public CustomerResponse lookup(@Valid @RequestBody LookupCustomerRequest request) {
        return CustomerResponse.from(service.getByNationalId(request.nationalId()));
    }

    @PostMapping("/status")
    public CustomerResponse changeStatus(@Valid @RequestBody ChangeCustomerStatusRequest request) {
        return CustomerResponse.from(service.changeStatus(request.cifNo(), CustomerStatus.valueOf(request.status())));
    }
}
