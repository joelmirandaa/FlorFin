package br.com.florfin.installment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InstallmentPlanRepository extends JpaRepository<InstallmentPlan, UUID> {

    List<InstallmentPlan> findByUserIdOrderByFirstDateDesc(UUID userId);

    Optional<InstallmentPlan> findByIdAndUserId(UUID id, UUID userId);
}
