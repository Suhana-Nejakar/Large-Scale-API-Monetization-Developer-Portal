package com.acme.apimonetization.billing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.*;
@Component @RequiredArgsConstructor @Slf4j
public class BillingScheduler {
 private final BillingService billing;
 @Scheduled(cron="${app.billing.invoice-cron:0 10 1 1 * *}",zone="UTC")
 public void previousMonth(){var month=LocalDate.now(ZoneOffset.UTC).minusMonths(1);log.info("Generating invoices for month={}",month);billing.generate(month);}
}
