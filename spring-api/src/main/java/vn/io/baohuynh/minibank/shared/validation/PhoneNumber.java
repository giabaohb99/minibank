package vn.io.baohuynh.minibank.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@NotBlank(message = "Thiếu số điện thoại")
@Pattern(regexp = PhoneNumber.REGEX, message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
public @interface PhoneNumber {
    String REGEX = "0\\d{9}";

    String message() default "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
