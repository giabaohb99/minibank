package vn.io.baohuynh.minibank.customer.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangeCustomerStatusRequest(
                @NotBlank(message = "Thiếu mã CIF") @Pattern(regexp = "[0-9]{8}", message = "Mã CIF phải gồm 8 chữ số") String cifNo,
                @NotBlank(message = "Thiếu trạng thái") @Pattern(regexp = "ACTIVE|LOCKED", message = "Trạng thái phải là ACTIVE hoặc LOCKED") String status) {
}
