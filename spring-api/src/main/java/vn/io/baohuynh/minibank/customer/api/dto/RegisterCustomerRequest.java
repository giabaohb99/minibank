package vn.io.baohuynh.minibank.customer.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Giao dịch viên tạo hồ sơ khách hàng. Ví dụ: {"fullName": "Trần Thị Bích", "nationalId": "079301234567", "phone": "0901234567"} */
public record RegisterCustomerRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Thiếu số CCCD")
        @Pattern(regexp = "\\d{12}", message = "CCCD phải đúng 12 chữ số")
        String nationalId,

        @NotBlank(message = "Thiếu số điện thoại")
        @Pattern(regexp = "0\\d{9}", message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
        String phone) {
}
