package com.acme.apimonetization.config;

import com.acme.apimonetization.auth.*;
import com.acme.apimonetization.catalog.*;
import com.acme.apimonetization.developer.*;
import com.acme.apimonetization.subscription.*;
import com.acme.apimonetization.application.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Configuration
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class SeedDataConfig {
    @Bean
    ApplicationRunner seed(SeedWriter writer) {
        return args -> writer.write();
    }

    @org.springframework.stereotype.Component
    @ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
    static class SeedWriter {
        private final UserAccountRepository users;
        private final DeveloperProfileRepository profiles;
        private final PublishedApiRepository apis;
        private final ApiVersionRepository versions;
        private final PasswordEncoder encoder;
        private final PlanRepository plans;
        private final ConsumerApplicationRepository applications;
        private final SubscriptionRepository subscriptions;

        SeedWriter(UserAccountRepository u, DeveloperProfileRepository p, PublishedApiRepository a,
                ApiVersionRepository v, PasswordEncoder e, PlanRepository planRepository,
                ConsumerApplicationRepository applicationRepository, SubscriptionRepository subscriptionRepository) {
            users = u;
            profiles = p;
            apis = a;
            versions = v;
            encoder = e;
            plans = planRepository;
            applications = applicationRepository;
            subscriptions = subscriptionRepository;
        }

        @Transactional
        public void write() {
            if (users.existsByEmailIgnoreCase("admin@example.com"))
                return;
            var admin = user("admin@example.com", "Platform Admin", Role.ADMIN);
            profile(admin, "Acme Platform");
            var provider = user("provider@example.com", "API Publisher", Role.API_PROVIDER);
            profile(provider, "Acme APIs");
            var dev = user("developer@example.com", "Demo Developer", Role.DEVELOPER);
            profile(dev, "Demo Labs");
            var api = new PublishedApi();
            api.setSlug("payments-api");
            api.setName("Payments API");
            api.setDescription("Process and inspect payments securely.");
            api.setBaseUrl("https://api.example.com/payments");
            api.setDocumentationUrl("https://docs.example.com/payments");
            api.setTags(Set.of("payments", "finance"));
            api.setStatus(ApiStatus.PUBLISHED);
            api.setOwner(provider);
            api = apis.save(api);
            var v = new ApiVersion();
            v.setApi(api);
            v.setVersionName("v1");
            v.setEndpointUrl("https://api.example.com/payments/v1");
            v.setChangelog("Initial release");
            versions.save(v);
            var free=plan("FREE","Free",java.math.BigDecimal.ZERO,10_000,java.math.BigDecimal.ZERO,60);
            plan("BASIC","Basic",new java.math.BigDecimal("29.00"),100_000,new java.math.BigDecimal("0.000500"),300);
            plan("PREMIUM","Premium",new java.math.BigDecimal("199.00"),1_000_000,new java.math.BigDecimal("0.000200"),2000);
            plan("ENTERPRISE","Enterprise",new java.math.BigDecimal("999.00"),10_000_000,new java.math.BigDecimal("0.000100"),10000);
            var app=new ConsumerApplication();app.setDeveloper(dev);app.setName("Demo Web App");app.setDescription("Seed consumer application");app=applications.save(app);
            var sub=new Subscription();sub.setDeveloper(dev);sub.setApplication(app);sub.setApi(api);sub.setPlan(free);
            var today=java.time.LocalDate.now(java.time.ZoneOffset.UTC);sub.setCurrentPeriodStart(today.withDayOfMonth(1));sub.setCurrentPeriodEnd(today.withDayOfMonth(1).plusMonths(1).minusDays(1));subscriptions.save(sub);
        }

        private Plan plan(String code,String name,java.math.BigDecimal price,long included,java.math.BigDecimal overage,int rpm) {
            var p=new Plan();p.setCode(code);p.setName(name);p.setMonthlyPrice(price);p.setIncludedRequests(included);p.setOveragePricePerRequest(overage);p.setRateLimitPerMinute(rpm);return plans.save(p);
        }

        private UserAccount user(String email, String name, Role role) {
            var u = new UserAccount();
            u.setEmail(email);
            u.setDisplayName(name);
            u.setRole(role);
            u.setPasswordHash(encoder.encode("ChangeMe123!"));
            return users.save(u);
        }

        private void profile(UserAccount u, String org) {
            var p = new DeveloperProfile();
            p.setUser(u);
            p.setOrganization(org);
            p.setOnboardingComplete(true);
            profiles.save(p);
        }
    }
}
