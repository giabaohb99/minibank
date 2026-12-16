package vn.io.baohuynh.minibank.account.domain;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository: tầng nói chuyện với database. Chỉ cần khai báo interface,
 * Spring Data tự sinh class cài đặt lúc chạy.
 *
 * Kế thừa JpaRepository là có sẵn save, findById, findAll, delete, count...
 * Hàm findByNumber không cần viết SQL: Spring đọc tên hàm và sinh ra
 * SELECT * FROM accounts WHERE number = ?
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByNumber(String number);
}
