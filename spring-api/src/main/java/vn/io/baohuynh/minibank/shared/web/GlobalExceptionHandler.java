package vn.io.baohuynh.minibank.shared.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.io.baohuynh.minibank.shared.error.BusinessRuleException;
import vn.io.baohuynh.minibank.shared.error.ConflictException;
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

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Không tìm thấy");
        return problem;
    }

    /** Trùng dữ liệu duy nhất, hoặc thao tác không hợp với trạng thái hiện tại. */
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail conflict(ConflictException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problem.setTitle("Xung đột dữ liệu");
        return problem;
    }

    /** Dữ liệu đúng định dạng nhưng vi phạm luật nghiệp vụ. */
    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail businessRule(BusinessRuleException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setTitle("Không thực hiện được");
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

    /**
     * Lưới an toàn cuối cùng. Lỗi chuẩn của Spring MVC (sai đường dẫn 404, sai method 405, sai Content-Type 415)
     * đã tự mang sẵn ProblemDetail đúng mã, trả nguyên. Còn lại là lỗi không lường trước: log đủ stack trace
     * (dòng log có mã request), nhưng chỉ trả thông báo chung, không lộ tên class, câu SQL ra ngoài.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> unexpected(Exception e) {
        if (e instanceof ErrorResponse known) {
            return ResponseEntity.status(known.getStatusCode()).headers(known.getHeaders()).body(known.getBody());
        }
        log.error("Lỗi không lường trước", e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Hệ thống gặp lỗi. Gửi mã X-Request-Id cho bộ phận hỗ trợ để tra cứu.");
        problem.setTitle("Lỗi hệ thống");
        return ResponseEntity.internalServerError().body(problem);
    }
}
