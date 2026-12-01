package br.com.florfin.installment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class InstallmentSplitTest {

    @Test
    void diferencaDeCentavosVaiParaAUltimaParcela() {
        List<BigDecimal> values = InstallmentService.split(new BigDecimal("100.00"), 3);
        assertThat(values).containsExactly(new BigDecimal("33.33"), new BigDecimal("33.33"), new BigDecimal("33.34"));
    }

    @Test
    void somaDasParcelasEOTotal() {
        BigDecimal total = new BigDecimal("1999.99");
        BigDecimal sum = InstallmentService.split(total, 7).stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(sum).isEqualByComparingTo(total);
    }
}
