package com.acme.apimonetization.billing;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface InvoiceRepository extends JpaRepository<Invoice,UUID> {
 Page<Invoice> findByDeveloperId(UUID developerId,Pageable pageable);
 Optional<Invoice> findByDeveloperIdAndPeriodStartAndPeriodEnd(UUID developerId,LocalDate start,LocalDate end);
}
