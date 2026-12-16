package vn.io.baohuynh.minibank.shared.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MaskingTest {

    @Test
    void nationalIdKeepsFirstFourAndLastTwo() {
        assertThat(Masking.nationalId("079123456734")).isEqualTo("0791******34");
    }

    @Test
    void phoneKeepsFirstThreeAndLastThree() {
        assertThat(Masking.phone("0901234567")).isEqualTo("090****567");
    }

    @Test
    void tooShortOrMissingIsFullyHidden() {
        assertThat(Masking.nationalId("12345")).isEqualTo("***");
        assertThat(Masking.nationalId(null)).isEqualTo("***");
    }
}
