package br.com.florfin.common;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public final class YearMonths {

    private YearMonths() {
    }

    /** Interpreta "2026-12"; sem valor, usa o mês atual. */
    public static YearMonth parseOrCurrent(String value) {
        if (value == null || value.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Mês inválido. Use o formato AAAA-MM.");
        }
    }
}
