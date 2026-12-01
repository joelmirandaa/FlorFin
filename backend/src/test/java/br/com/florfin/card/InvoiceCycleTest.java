package br.com.florfin.card;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

class InvoiceCycleTest {

    private final InvoiceCycle cycle = new InvoiceCycle(5, 12);

    @Test
    void compraAntesDoFechamentoEntraNaFaturaDoMes() {
        assertThat(cycle.invoiceFor(LocalDate.of(2026, 3, 4))).isEqualTo(YearMonth.of(2026, 3));
    }

    @Test
    void compraNoDiaDoFechamentoEntraNaFaturaSeguinte() {
        assertThat(cycle.invoiceFor(LocalDate.of(2026, 3, 5))).isEqualTo(YearMonth.of(2026, 4));
    }

    @Test
    void compraEmDezembroDepoisDoFechamentoViraOAno() {
        assertThat(cycle.invoiceFor(LocalDate.of(2026, 12, 20))).isEqualTo(YearMonth.of(2027, 1));
    }

    @Test
    void vencimentoDepoisDoFechamentoFicaNoMesmoMes() {
        assertThat(cycle.dueDate(YearMonth.of(2026, 3))).isEqualTo(LocalDate.of(2026, 3, 12));
    }

    @Test
    void vencimentoAntesDoFechamentoFicaNoMesSeguinte() {
        InvoiceCycle other = new InvoiceCycle(28, 5);
        assertThat(other.closingDate(YearMonth.of(2026, 3))).isEqualTo(LocalDate.of(2026, 3, 28));
        assertThat(other.dueDate(YearMonth.of(2026, 3))).isEqualTo(LocalDate.of(2026, 4, 5));
    }

    @Test
    void diaInexistenteViraUltimoDiaDoMes() {
        InvoiceCycle endOfMonth = new InvoiceCycle(31, 10);
        assertThat(endOfMonth.closingDate(YearMonth.of(2026, 2))).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(endOfMonth.invoiceFor(LocalDate.of(2026, 2, 27))).isEqualTo(YearMonth.of(2026, 2));
        assertThat(endOfMonth.invoiceFor(LocalDate.of(2026, 2, 28))).isEqualTo(YearMonth.of(2026, 3));
    }
}
