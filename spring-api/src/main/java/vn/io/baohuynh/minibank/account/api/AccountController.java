package vn.io.baohuynh.minibank.account.api;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.io.baohuynh.minibank.account.api.dto.AccountResponse;
import vn.io.baohuynh.minibank.account.api.dto.DepositRequest;
import vn.io.baohuynh.minibank.account.api.dto.OpenAccountRequest;
import vn.io.baohuynh.minibank.account.application.AccountService;

/**
 * Tầng api (web): nhận HTTP, kiểm tra dữ liệu bằng @Valid, gọi service, đổi entity sang DTO.
 * Không chứa luật nghiệp vụ, không gọi thẳng repository.
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    /** POST /api/v1/accounts → 201 Created, header Location trỏ tới tài khoản mới. */
    @PostMapping
    public ResponseEntity<AccountResponse> open(@Valid @RequestBody OpenAccountRequest request) {
        AccountResponse created = AccountResponse.from(service.open(request.ownerName()));
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + created.number())).body(created);
    }

    @GetMapping("/{number}")
    public AccountResponse get(@PathVariable String number) {
        return AccountResponse.from(service.get(number));
    }

    /** Danh sách. Khi dữ liệu lớn sẽ đổi sang phân trang (Pageable). */
    @GetMapping
    public List<AccountResponse> list() {
        return service.list().stream().map(AccountResponse::from).toList();
    }

    @PostMapping("/{number}/deposits")
    public AccountResponse deposit(@PathVariable String number, @Valid @RequestBody DepositRequest request) {
        return AccountResponse.from(service.deposit(number, request.amount()));
    }
}
