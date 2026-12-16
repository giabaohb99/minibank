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
@NotBlank(message = "Thiếu số CCCD")
@Pattern(regexp = NationalId.REGEX, message = "CCCD phải đúng 12 chữ số")
public @interface NationalId {
    String REGEX = "\\d{12}";

    String message() default "CCCD phải đúng 12 chữ số";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
