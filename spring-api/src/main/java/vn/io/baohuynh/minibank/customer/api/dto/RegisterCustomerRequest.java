package vn.io.baohuynh.minibank.customer.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vn.io.baohuynh.minibank.shared.validation.NationalId;
import vn.io.baohuynh.minibank.shared.validation.PhoneNumber;

/** Giao dịch viên tạo hồ sơ khách hàng. Ví dụ: {"fullName": "Trần Thị Bích", "nationalId": "079301234567", "phone": "0901234567"} */
public record RegisterCustomerRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NationalId String nationalId,
        @PhoneNumber String phone) {
}
