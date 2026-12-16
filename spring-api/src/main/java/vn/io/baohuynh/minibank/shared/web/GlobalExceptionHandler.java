package vn.io.baohuynh.minibank.shared.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.io.baohuynh.minibank.shared.error.NotFoundException;
import vn.io.baohuynh.minibank.shared.ratelimit.RateLimitExceededException;

/**
 * Xử lý lỗi tập trung cho mọi controller. Controller cứ ném exception,
 * ở đây đổi thành HTTP status + JSON theo chuẩn RFC 9457 (ProblemDetail):
 * {"type": "...", "title": "...", "status": 404, "detail": "..."}
 *
 * Nằm ở shared vì dùng chung cho mọi module. Không import gì từ account: module mới chỉ cần
 * ném exception kế thừa NotFoundException là có 404 đúng định dạng.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Không tìm thấy");
        return problem;
    }

    /** @Valid thất bại: trả 400 kèm danh sách field sai, ví dụ {"errors": {"ownerName": "..."}}. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalid(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError field : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(field.getField(), field.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Dữ liệu gửi lên không hợp lệ");
        problem.setTitle("Dữ liệu không hợp lệ");
        problem.setProperty("errors", errors);
        return problem;
    }

    /** JSON hỏng, hoặc gửi chữ vào chỗ cần số. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail unreadable(HttpMessageNotReadableException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "JSON không đọc được");
        problem.setTitle("Dữ liệu không hợp lệ");
        return problem;
    }

    /** Từ RateLimitFilter. Header Retry-After báo client chờ bao nhiêu giây rồi hãy gọi lại. */
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ProblemDetail> tooManyRequests(RateLimitExceededException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
        problem.setTitle("Gọi quá nhiều");
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.retryAfterSeconds()))
                .body(problem);
    }

    /** Luật nghiệp vụ bị vi phạm trong entity (ví dụ số tiền âm lọt qua). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail rejected(IllegalArgumentException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setTitle("Không thực hiện được");
        return problem;
    }
}
