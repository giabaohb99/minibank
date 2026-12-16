package vn.io.baohuynh.minibank.customer.domain;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data tự sinh SQL từ tên hàm. Mỗi hàm tìm kiếm đều đi qua một index (xem V2__create_customers.sql):
 * cif_no và national_id có unique index, phone và full_name có index thường.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCifNo(String cifNo);

    Optional<Customer> findByNationalId(String nationalId);

    Page<Customer> findByPhone(String phone, Pageable pageable);

    /**
     * WHERE full_name LIKE 'prefix%'. Ký tự % và _ trong prefix được Spring Data tự thoát,
     * nên khách gõ "%" không biến thành "lấy tất cả".
     * Tìm theo phần ĐẦU tên mới dùng được index; '%an' (ở giữa, ở cuối) thì phải quét cả bảng.
     */
    Page<Customer> findByFullNameStartingWith(String prefix, Pageable pageable);
}
