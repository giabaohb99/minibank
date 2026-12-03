package vn.io.baohuynh.minibank;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;
import vn.io.baohuynh.minibank.money.Money;

/**
 * Đọc dữ liệu từ bàn phím. Gõ sai thì báo lỗi và hỏi lại.
 * Chỉ lo việc nhập liệu, không chứa quy tắc nghiệp vụ.
 */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            // Hết dữ liệu nhập, ví dụ người dùng bấm Ctrl+Z hoặc input được đưa vào từ file.
            throw new NoSuchElementException("Hết dữ liệu nhập");
        }
        return scanner.nextLine().strip();
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Lỗi: không được để trống!");
        }
    }

    public BigDecimal readVnd(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Money.parseVnd(text);
            } catch (IllegalArgumentException e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }
}
