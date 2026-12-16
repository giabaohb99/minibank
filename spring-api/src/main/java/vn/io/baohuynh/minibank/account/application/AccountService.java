package vn.io.baohuynh.minibank.account.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.io.baohuynh.minibank.account.domain.Account;
import vn.io.baohuynh.minibank.account.domain.AccountNotFoundException;
import vn.io.baohuynh.minibank.account.domain.AccountRepository;

/**
 * Tầng application: các "ca sử dụng" (mở tài khoản, nạp tiền...). Điều phối domain và repository,
 * quyết định ranh giới giao dịch (@Transactional). Không biết gì về HTTP hay JSON.
 *
 * Trong một giao dịch, entity đọc lên được Hibernate theo dõi: đổi field xong
 * không cần gọi save, lúc commit Hibernate tự UPDATE (dirty checking).
 */
@Service
public class AccountService {

    private final AccountRepository accounts;
    private final Clock clock;

    public AccountService(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    @Transactional
    public Account open(String ownerName) {
        Account account = accounts.save(new Account(ownerName.strip(), clock.instant()));
        account.assignNumber();          // đã có id thì mới sinh được số; commit sẽ tự UPDATE
        return account;
    }

    @Transactional(readOnly = true)
    public Account get(String number) {
        return find(number);
    }

    @Transactional(readOnly = true)
    public List<Account> list() {
        return accounts.findAll(Sort.by("id"));
    }

    @Transactional
    public Account deposit(String number, BigDecimal amount) {
        Account account = find(number);
        account.deposit(amount);
        return account;
    }

    private Account find(String number) {
        return accounts.findByNumber(number).orElseThrow(() -> new AccountNotFoundException(number));
    }
}
