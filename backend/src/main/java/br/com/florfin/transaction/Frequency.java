package br.com.florfin.transaction;

import java.time.LocalDate;

public enum Frequency {
    UNICA,
    SEMANAL,
    /** A cada 14 dias. */
    QUINZENAL,
    MENSAL,
    ANUAL;

    /** Data da ocorrência de número {@code index} (0 = a primeira), sempre a partir da data original. */
    public LocalDate occurrence(LocalDate first, int index) {
        return switch (this) {
            case UNICA -> first;
            case SEMANAL -> first.plusWeeks(index);
            case QUINZENAL -> first.plusWeeks(2L * index);
            case MENSAL -> first.plusMonths(index);
            case ANUAL -> first.plusYears(index);
        };
    }
}
