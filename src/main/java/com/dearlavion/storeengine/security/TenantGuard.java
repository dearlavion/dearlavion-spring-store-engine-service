package com.dearlavion.storeengine.security;

import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.Set;

/**
 * Single source of truth for which profiles may legitimately run with tenant isolation off
 * (F-03/R-03): a local "mock" sandbox, and the "test" profile used by the test suite. Every other
 * profile must have {@code app.expected-customer} set — {@link TenantGuardStartupValidator} fails
 * startup otherwise, and {@link AuthenticationFilter} enforces the per-request comparison.
 */
public final class TenantGuard {

    private static final Set<String> BYPASS_PROFILES = Set.of("mock", "test");

    private TenantGuard() {
    }

    public static boolean isBypassed(Environment environment) {
        return Arrays.stream(environment.getActiveProfiles()).anyMatch(BYPASS_PROFILES::contains);
    }
}
