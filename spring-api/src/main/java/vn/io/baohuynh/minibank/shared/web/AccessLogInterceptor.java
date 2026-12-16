package vn.io.baohuynh.minibank.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

/**
 * Interceptor: chạy SAU khi Spring đã chọn được controller, nên biết đường dẫn mẫu
 * (/api/v1/accounts/{number}) thay vì đường dẫn thật. Gom log theo mẫu thì mới thống kê được
 * "API nào chậm", còn theo đường dẫn thật thì mỗi số tài khoản thành một dòng riêng.
 *
 * Ghi một dòng cho mỗi request: method, mẫu đường dẫn, status, thời gian xử lý.
 */
public class AccessLogInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AccessLogInterceptor.class);
    private static final String START = AccessLogInterceptor.class.getName() + ".start";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START, System.nanoTime());
        return true;                      // trả false là chặn request ngay tại đây
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        Object start = request.getAttribute(START);
        long tookMs = start instanceof Long s ? (System.nanoTime() - s) / 1_000_000 : -1;
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        log.info("{} {} -> {} ({} ms)", request.getMethod(), pattern != null ? pattern : request.getRequestURI(),
                response.getStatus(), tookMs);
    }
}
