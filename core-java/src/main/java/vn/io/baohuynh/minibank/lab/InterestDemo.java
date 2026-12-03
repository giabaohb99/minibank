package vn.io.baohuynh.minibank.lab;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InterestDemo {

    public static void main(String[] args) {
        // Lãi suất 0.45%/tháng lưu dạng tỷ lệ 0.0045
        double doubleRate = 0.0045;
        BigDecimal bdRate = new BigDecimal("0.0045");
        // BigDecimal bdRate = new BigDecimal(0.0045);

        long[] principals = { 10_000_000L, 12_345_000L, 100_000_000L, 25_001_000L, 7_777_000L };

        long totalDoubleInterest = 0;
        BigDecimal totalBdInterest = BigDecimal.ZERO;

        System.out.println("Lãi 1 tháng, lãi suất 0.45%/tháng");

        for (long principal : principals) {
            // 1. Tính bằng double
            long doubleInterest = Math.round(principal * doubleRate);

            // 2. Tính bằng BigDecimal, làm tròn HALF_UP đến hàng đơn vị (scale = 0)
            BigDecimal bdPrincipal = BigDecimal.valueOf(principal);
            BigDecimal bdInterest = bdPrincipal
                    .multiply(bdRate)
                    .setScale(0, RoundingMode.HALF_UP);

            // Cộng dồn tổng
            totalDoubleInterest += doubleInterest;
            totalBdInterest = totalBdInterest.add(bdInterest);

            // Tính độ lệch n = BigDecimal - double
            long diff = bdInterest.longValue() - doubleInterest;

            // In kết quả từng sổ
            if (diff != 0) {
                System.out.println("Gốc " + principal + " | double: " + doubleInterest + " | BigDecimal: " + bdInterest
                        + " | LỆCH " + diff + " đồng");
            } else {
                System.out
                        .println("Gốc " + principal + " | double: " + doubleInterest + " | BigDecimal: " + bdInterest);
            }
        }

        // In dòng tổng của Phần 1
        long totalDiff = totalBdInterest.longValue() - totalDoubleInterest;
        if (totalDiff != 0) {
            System.out.println("Tổng | double: " + totalDoubleInterest + " | BigDecimal: " + totalBdInterest
                    + " | LỆCH " + totalDiff + " đồng");
        } else {
            System.out.println("Tổng | double: " + totalDoubleInterest + " | BigDecimal: " + totalBdInterest);
        }

        // Một dòng trống giữa Phần 1 và Phần 2
        System.out.println();

        // PHẦN 2: Lãi nhập gốc 12 tháng (chỉ dùng BigDecimal)
        BigDecimal balance = new BigDecimal("100000000");
        System.out.println("Lãi nhập gốc 12 tháng, gốc " + balance);

        for (int month = 1; month <= 12; month++) {
            // Lãi = số dư * 0.0045, làm tròn HALF_UP đến đồng (scale = 0)
            BigDecimal monthlyInterest = balance
                    .multiply(bdRate)
                    .setScale(0, RoundingMode.HALF_UP);

            // Cộng lãi vào số dư (lãi nhập gốc)
            balance = balance.add(monthlyInterest);
            // balance.add(monthlyInterest);

            System.out.println("Tháng " + month + " | lãi: " + monthlyInterest + " | số dư: " + balance);
        }
    }
}