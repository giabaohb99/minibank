package vn.io.baohuynh.minibank.customer.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import vn.io.baohuynh.minibank.customer.domain.Customer;
import vn.io.baohuynh.minibank.customer.domain.CustomerStatus;
import vn.io.baohuynh.minibank.shared.privacy.Masking;
import vn.io.baohuynh.minibank.shared.web.ApiTime;

/**
 * Hồ sơ trả về. CCCD LUÔN bị che, kể cả khi giao dịch viên vừa gõ đúng số đó:
 * màn hình, log của client, ảnh chụp màn hình đều không giữ được số đầy đủ.
 * Không trả id nội bộ, version.
 * Tên trường JSON tự đổi sang snake_case (cifNo thành cif_no) nhờ spring.jackson.property-naming-strategy.
 */
public record CustomerResponse(String cifNo,
                               String fullName,
                               String nationalId,
                               String phone,
                               CustomerStatus status,
                               @JsonProperty(ApiTime.CREATED_AT) String createdAt,
                               @JsonProperty(ApiTime.UPDATED_AT) String updatedAt) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getCifNo(), customer.getFullName(),
                Masking.nationalId(customer.getNationalId()), customer.getPhone(),
                customer.getStatus(), ApiTime.format(customer.getCreatedAt()), ApiTime.format(customer.getUpdatedAt()));
    }
}
