package vn.io.baohuynh.minibank.customer.api.dto;

import java.time.Instant;
import vn.io.baohuynh.minibank.customer.domain.Customer;
import vn.io.baohuynh.minibank.customer.domain.CustomerStatus;
import vn.io.baohuynh.minibank.shared.privacy.Masking;

/**
 * Hồ sơ trả về. CCCD LUÔN bị che, kể cả khi giao dịch viên vừa gõ đúng số đó:
 * màn hình, log của client, ảnh chụp màn hình đều không giữ được số đầy đủ.
 * Không trả id nội bộ, version.
 */
public record CustomerResponse(String cifNo, String fullName, String nationalId, String phone,
                               CustomerStatus status, Instant createdAt) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getCifNo(), customer.getFullName(),
                Masking.nationalId(customer.getNationalId()), customer.getPhone(),
                customer.getStatus(), customer.getCreatedAt());
    }
}
