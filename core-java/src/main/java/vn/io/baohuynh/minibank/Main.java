package vn.io.baohuynh.minibank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;
import vn.io.baohuynh.minibank.account.Account;
import vn.io.baohuynh.minibank.customer.Customer;
import vn.io.baohuynh.minibank.money.Money;
import vn.io.baohuynh.minibank.saving.InterestCalculator;
import vn.io.baohuynh.minibank.saving.SavingQuote;
import vn.io.baohuynh.minibank.saving.SavingTerm;

/**
 * Lớp giao diện dòng lệnh, giống Controller trong PHP Slim:
 * đọc input, gọi nghiệp vụ, in kết quả. Không tự tính tiền.
 */
public class Main {

    private final ConsoleInput input;
    private final InterestCalculator interestCalculator;
    private Account account;

    public Main(ConsoleInput input, InterestCalculator interestCalculator) {
        this.input = input;
        this.interestCalculator = interestCalculator;
    }

    public static void main(String[] args) {
        System.out.println("MiniBank khởi động");
        // try-with-resources: tự đóng Scanner khi ra khỏi khối, kể cả khi có lỗi. Học
        // kỹ ở Bài 4.
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(new ConsoleInput(scanner), new InterestCalculator()).run();
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Hết dữ liệu nhập, thoát chương trình.");
        }
    }

    void run() {
        openAccount();
        while (true) {
            printMenu();
            String choice = input.readLine("Nhập lựa chọn: ").toLowerCase();
            switch (choice) {
                case "n" -> deposit();
                case "r" -> withdraw();
                case "k" -> toggleLock();
                case "l" -> quoteSaving();
                case "t" -> {
                    System.out.println("Đã thoát chương trình MiniBank!");
                    return;
                }
                default -> System.out.println("Lựa chọn không hợp lệ, vui lòng nhập lại!");
            }
        }
    }

    private void openAccount() {
        System.out.println("=== MỞ TÀI KHOẢN ===");
        Customer customer = new Customer(input.readNonBlank("Họ tên khách hàng: "));
        // Tạm thời cố định số tài khoản. Bài 5 sẽ có kho tài khoản tự cấp số.
        account = new Account("100000001", customer);
        System.out.println("Mở tài khoản thành công!");
        printAccount();
    }

    private void deposit() {
        BigDecimal amount = input.readVnd("Số tiền nạp: ");
        try {
            account.deposit(amount);
            System.out.println("Nạp thành công: +" + Money.format(amount));
            printAccount();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void withdraw() {
        BigDecimal amount = input.readVnd("Số tiền rút: ");
        try {
            account.withdraw(amount, LocalDate.now());
            System.out.println("Rút thành công: -" + Money.format(amount));
            printAccount();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void quoteSaving() {
        System.out.println();
        System.out.println("--- KỲ HẠN TIẾT KIỆM (trả lãi cuối kỳ) ---");
        SavingTerm[] terms = SavingTerm.values();
        for (int i = 0; i < terms.length; i++) {
            System.out.println(
                    (i + 1) + ". " + terms[i].getMonths() + " tháng - " + terms[i].annualRatePercent() + "/năm");
        }
        SavingTerm term = readTerm(terms);
        BigDecimal principal = input.readVnd("Số tiền gửi: ");

        try {
            // Chỉ lớp giao diện mới đọc đồng hồ. Phần tính toán nhận ngày gửi từ ngoài vào.
            SavingQuote quote = interestCalculator.quote(principal, term, LocalDate.now());
            printQuote(quote);
        } catch (IllegalArgumentException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private SavingTerm readTerm(SavingTerm[] terms) {
        while (true) {
            String text = input.readLine("Chọn kỳ hạn (1-" + terms.length + "): ");
            try {
                int index = Integer.parseInt(text);
                if (index >= 1 && index <= terms.length) {
                    return terms[index - 1];
                }
            } catch (NumberFormatException e) {
                // rơi xuống dòng báo lỗi bên dưới
            }
            System.out.println("Lỗi: chỉ được chọn từ 1 đến " + terms.length + "!");
        }
    }

    private void toggleLock() {
        if (account.isLocked()) {
            account.unlock();
            System.out.println("Đã mở khóa tài khoản.");
        } else {
            account.lock();
            System.out.println("Đã khóa tài khoản.");
        }
        printAccount();
    }

    private void printMenu() {
        System.out.println();
        System.out.println("--- MENU ---");
        System.out.println("n : Nạp tiền");
        System.out.println("r : Rút tiền");
        System.out.println("k : Khóa / mở khóa tài khoản");
        System.out.println("l : Dự tính lãi tiết kiệm");
        System.out.println("t : Thoát");
    }

    private void printAccount() {
        System.out.println("Tài khoản " + account.getAccountNumber()
                + " | Chủ: " + account.getOwner().getFullName()
                + " | Số dư: " + Money.format(account.getBalance()));
        if (account.isLocked()) {
            System.out.println("Tài khoản đang bị khóa, không nạp, không rút được.");
        }
    }

    private void printQuote(SavingQuote quote) {
        System.out.println();
        System.out.println("=== DỰ TÍNH TIẾT KIỆM ===");
        System.out.println("Kỳ hạn      : " + quote.term().getMonths() + " tháng, "
                + quote.term().annualRatePercent() + "/năm, trả lãi cuối kỳ");
        System.out.println("Ngày gửi    : " + quote.startDate());
        System.out.println("Ngày đáo hạn: " + quote.maturityDate() + " (" + quote.days() + " ngày)");
        System.out.println("Tiền gốc    : " + Money.format(quote.principal()));
        System.out.println("Tiền lãi    : " + Money.format(quote.interest()));
        System.out.println("Nhận cuối kỳ: " + Money.format(quote.maturityAmount()));
        System.out.println("(Chỉ là dự tính, chưa trừ tiền trong tài khoản)");
    }
}
