package br.com.florfin.card;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoicePaymentRepository extends JpaRepository<InvoicePayment, UUID> {

    List<InvoicePayment> findByUserId(UUID userId);

    Optional<InvoicePayment> findByUserIdAndCardIdAndInvoiceMonth(UUID userId, UUID cardId, LocalDate invoiceMonth);

    boolean existsByUserIdAndAccountId(UUID userId, UUID accountId);
}
