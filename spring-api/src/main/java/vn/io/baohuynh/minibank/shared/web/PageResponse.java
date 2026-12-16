package vn.io.baohuynh.minibank.shared.web;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * Hình dạng JSON chung cho mọi danh sách có phân trang.
 * Không trả thẳng Page của Spring Data: JSON của nó có nhiều trường nội bộ và có thể đổi giữa các phiên bản.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
