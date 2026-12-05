package br.com.florfin.transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    List<Transaction> findByUserId(UUID userId);

    boolean existsByUserIdAndAccountIdAndStatus(UUID userId, UUID accountId, TransactionStatus status);

    List<Transaction> findByUserIdAndSeriesId(UUID userId, UUID seriesId);

    List<Transaction> findByUserIdAndDueDateBetweenOrderByDueDateAscDescriptionAsc(
            UUID userId, LocalDate from, LocalDate to);

    List<Transaction> findByUserIdAndSeriesIdAndDueDateGreaterThanEqual(UUID userId, UUID seriesId, LocalDate from);

    List<Transaction> findByUserIdAndInstallmentPlanIdOrderByInstallmentNumberAsc(UUID userId, UUID planId);

    List<Transaction> findByUserIdAndCardIdAndInvoiceMonthOrderByDueDateAsc(
            UUID userId, UUID cardId, LocalDate invoiceMonth);
}
