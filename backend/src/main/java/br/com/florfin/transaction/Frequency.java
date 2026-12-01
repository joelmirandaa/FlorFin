package br.com.florfin.transaction;

import java.time.LocalDate;

public enum Frequency {
    UNICA,
    SEMANAL,
    MENSAL,
    ANUAL;

    /** Data da ocorrência de número {@code index} (0 = a primeira), sempre a partir da data original. */
    public LocalDate occurrence(LocalDate first, int index) {
        return switch (this) {
            case UNICA -> first;
            case SEMANAL -> first.plusWeeks(index);
            case MENSAL -> first.plusMonths(index);
            case ANUAL -> first.plusYears(index);
        };
    }
}
