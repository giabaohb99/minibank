package vn.io.baohuynh.minibank.customer.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Tra khách theo CCCD. Đi trong body của POST, không đặt trên URL. */
public record LookupCustomerRequest(
        @NotBlank(message = "Thiếu số CCCD")
        @Pattern(regexp = "\\d{12}", message = "CCCD phải đúng 12 chữ số")
        String nationalId) {
}
