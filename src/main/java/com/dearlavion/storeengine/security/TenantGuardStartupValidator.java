package com.dearlavion.storeengine.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Fails startup when tenant isolation would silently be off (F-03/R-03): {@code
 * app.expected-customer} (env var {@code EXPECTED_CUSTOMER}, see application.yml) blank outside
 * the "mock"/"test" profiles ({@link TenantGuard#isBypassed(Environment)}). Before this existed, a
 * blank value here let {@link AuthenticationFilter} accept any token the shared auth-service
 * issued for ANY tenant — including a foreign-tenant ADMIN reaching this store's /admin/** routes.
 */
@Slf4j
@Component
public class TenantGuardStartupValidator implements InitializingBean {

    private final String expectedCustomer;
    private final Environment environment;

    public TenantGuardStartupValidator(
            @Value("${app.expected-customer:}") String expectedCustomer,
            Environment environment) {
        this.expectedCustomer = expectedCustomer;
        this.environment = environment;
    }

    @Override
    public void afterPropertiesSet() {
        if (TenantGuard.isBypassed(environment)) {
            // The one genuinely dangerous residue of this escape hatch: application.yml documents
            // that "mock" disables tenant isolation "with no other visible sign" — make it visible
            // here instead, in ops logs, without naming any tenant id.
            log.warn("Tenant isolation is DISABLED by active profile {} — AuthenticationFilter will "
                    + "accept a bearer token for any tenant while this profile is active (F-03/R-03).",
                    String.join(",", environment.getActiveProfiles()));
            return;
        }
        if (expectedCustomer.isBlank()) {
            throw new IllegalStateException(
                    "app.expected-customer is blank. Set the EXPECTED_CUSTOMER environment variable to "
                            + "this store's tenant id before starting outside the 'mock'/'test' profiles: "
                            + "left unset, tenant isolation is disabled and any tenant's bearer token "
                            + "(including a foreign-tenant ADMIN) is accepted by this service (F-03/R-03).");
        }
    }
}
