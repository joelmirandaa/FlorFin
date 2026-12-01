package br.com.florfin.card;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Regras do ciclo da fatura de um cartão.
 *
 * <ul>
 *   <li>A fatura é identificada pelo mês em que fecha.</li>
 *   <li>Compras feitas antes do dia de fechamento entram na fatura do mesmo mês; compras no dia de
 *       fechamento ou depois entram na fatura do mês seguinte.</li>
 *   <li>Se o dia de vencimento é maior que o de fechamento, a fatura vence no mesmo mês em que fecha;
 *       senão, vence no mês seguinte.</li>
 *   <li>Dias que não existem no mês (ex.: 31 em fevereiro) viram o último dia do mês.</li>
 * </ul>
 */
public record InvoiceCycle(int closingDay, int dueDay) {

    public InvoiceCycle {
        if (closingDay < 1 || closingDay > 31 || dueDay < 1 || dueDay > 31) {
            throw new IllegalArgumentException("Dias de fechamento e vencimento devem estar entre 1 e 31");
        }
    }

    public YearMonth invoiceFor(LocalDate purchaseDate) {
        YearMonth month = YearMonth.from(purchaseDate);
        return purchaseDate.isBefore(closingDate(month)) ? month : month.plusMonths(1);
    }

    public LocalDate closingDate(YearMonth invoice) {
        return clamp(invoice, closingDay);
    }

    public LocalDate dueDate(YearMonth invoice) {
        YearMonth dueMonth = dueDay > closingDay ? invoice : invoice.plusMonths(1);
        return clamp(dueMonth, dueDay);
    }

    private static LocalDate clamp(YearMonth month, int day) {
        return month.atDay(Math.min(day, month.lengthOfMonth()));
    }
}
