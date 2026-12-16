package vn.io.baohuynh.minibank.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object): hình dạng JSON client gửi lên khi mở tài khoản.
 * Ví dụ: {"ownerName": "Nguyễn Văn An"}
 *
 * Tách DTO khỏi entity để client chỉ gửi được đúng những gì cho phép:
 * không tự đặt số dư hay số tài khoản.
 */
public record OpenAccountRequest(
        @NotBlank(message = "Tên chủ tài khoản không được để trống")
        @Size(max = 100, message = "Tên chủ tài khoản tối đa 100 ký tự")
        String ownerName) {
}
