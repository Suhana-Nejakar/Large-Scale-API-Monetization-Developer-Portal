package com.acme.apimonetization;

import com.acme.apimonetization.subscription.PlanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("local")
class ApplicationContextTest {
 @Autowired PlanRepository plans;
 @Test void contextLoadsCompleteSeedData(){assertThat(plans.findByActiveTrueOrderByMonthlyPriceAsc()).extracting("code").containsExactly("FREE","BASIC","PREMIUM","ENTERPRISE");}
}
