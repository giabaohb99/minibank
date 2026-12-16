package vn.io.baohuynh.minibank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi động. @SpringBootApplication bật 3 việc:
 * quét các class có @Component/@Service/@Repository/@RestController trong package này và package con,
 * tự cấu hình theo thư viện có trong pom (có webmvc thì dựng Tomcat, có JPA thì dựng kết nối database),
 * và cho phép khai báo cấu hình.
 * Vì quét từ package này trở xuống, class này phải nằm ở package gốc.
 */
@SpringBootApplication
public class MinibankApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinibankApiApplication.class, args);
    }
}
