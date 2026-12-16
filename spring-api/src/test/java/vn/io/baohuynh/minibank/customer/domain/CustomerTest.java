package vn.io.baohuynh.minibank.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Field;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Luật của entity, test bằng Java thuần: không Spring, không database, chạy trong mili giây. */
class CustomerTest {

    private static final Instant NOW = Instant.parse("2026-12-16T03:00:00Z");

    @Test
    void newCustomerIsActiveWithTidyNameAndGivenTime() {
        Customer customer = new Customer("  Trần   Thị  Bích ", "079301234567", "0901234567", NOW);

        assertThat(customer.getFullName()).isEqualTo("Trần Thị Bích");
        assertThat(customer.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        assertThat(customer.getCreatedAt()).isEqualTo(NOW);
        assertThat(customer.getUpdatedAt()).isEqualTo(NOW);
        assertThat(customer.getCifNo()).isNull();               // chưa lưu thì chưa có mã CIF
    }

    @Test
    void blankNameIsRejectedEvenWithoutValidation() {
        assertThatThrownBy(() -> new Customer("   ", "079301234567", "0901234567", NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void cifNoIsEightDigitsFromIdAndAssignedOnlyOnce() throws Exception {
        Customer customer = new Customer("An", "079301234567", "0901234567", NOW);
        setId(customer, 1L);

        customer.assignCifNo();

        assertThat(customer.getCifNo()).isEqualTo("10000001");
        assertThatThrownBy(customer::assignCifNo).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cifNoNeedsAnId() {
        Customer customer = new Customer("An", "079301234567", "0901234567", NOW);
        assertThatThrownBy(customer::assignCifNo).isInstanceOf(IllegalStateException.class);
    }

    /** id do database cấp. Test Java thuần không có database nên gán bằng reflection. */
    private static void setId(Customer customer, long id) throws Exception {
        Field field = Customer.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(customer, id);
    }
}
