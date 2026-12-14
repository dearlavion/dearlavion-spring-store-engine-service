package com.dearlavion.storeengine.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Unit-level coverage of the decision table behind {@link TenantGuardStartupValidator}
 * (F-03/R-03): blank {@code app.expected-customer} must fail startup everywhere except the
 * "mock"/"test" profiles. {@code TenantGuardStartupContextTest} proves the same thing through a
 * real Spring context refresh.
 */
class TenantGuardStartupValidatorTest {

    @Test
    void blankExpectedCustomerFailsOutsideBypassProfiles() {
        MockEnvironment environment = new MockEnvironment();
        var validator = new TenantGuardStartupValidator("", environment);

        assertThatIllegalStateException()
                .isThrownBy(validator::afterPropertiesSet)
                .withMessageContaining("EXPECTED_CUSTOMER");
    }

    @Test
    void blankExpectedCustomerFailsUnderAnUnrelatedProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        var validator = new TenantGuardStartupValidator("   ", environment);

        assertThatIllegalStateException().isThrownBy(validator::afterPropertiesSet);
    }

    @Test
    void blankExpectedCustomerPassesUnderMockProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mock");
        var validator = new TenantGuardStartupValidator("", environment);

        assertThatCode(validator::afterPropertiesSet).doesNotThrowAnyException();
    }

    @Test
    void blankExpectedCustomerPassesUnderTestProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("test");
        var validator = new TenantGuardStartupValidator("", environment);

        assertThatCode(validator::afterPropertiesSet).doesNotThrowAnyException();
    }

    @Test
    void configuredExpectedCustomerPassesWithNoActiveProfile() {
        MockEnvironment environment = new MockEnvironment();
        var validator = new TenantGuardStartupValidator("store-a", environment);

        assertThatCode(validator::afterPropertiesSet).doesNotThrowAnyException();
    }
}
