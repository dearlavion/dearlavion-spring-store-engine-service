package com.dearlavion.storeengine.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/** F-03/R-03: only "mock" and "test" may legitimately run with tenant isolation off. */
class TenantGuardTest {

    @Test
    void mockProfileIsBypassed() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mock");
        assertThat(TenantGuard.isBypassed(environment)).isTrue();
    }

    @Test
    void testProfileIsBypassed() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("test");
        assertThat(TenantGuard.isBypassed(environment)).isTrue();
    }

    @Test
    void anotherProfileAlongsideTestIsStillBypassed() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("docker", "test");
        assertThat(TenantGuard.isBypassed(environment)).isTrue();
    }

    @Test
    void noActiveProfileIsNotBypassed() {
        MockEnvironment environment = new MockEnvironment();
        assertThat(TenantGuard.isBypassed(environment)).isFalse();
    }

    @Test
    void devProfileIsNotBypassed() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        assertThat(TenantGuard.isBypassed(environment)).isFalse();
    }

    @Test
    void mockAsASubstringOfAnotherProfileIsNotBypassed() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mock-ish");
        assertThat(TenantGuard.isBypassed(environment)).isFalse();
    }
}
