package vn.io.baohuynh.minibank.shared.web;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Tên trường JSON và cách hiển thị thời gian trên API. */
public final class ApiTime {
    public static final String CREATED_AT = "time_created";
    public static final String UPDATED_AT = "time_updated";

    private static final DateTimeFormatter VIETNAM_TIME = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm:ss", Locale.ROOT)
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private ApiTime() {
    }

    public static String format(Instant time) {
        return VIETNAM_TIME.format(time);
    }
}
