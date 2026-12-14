package com.dearlavion.storeengine.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves {@link TenantGuardStartupValidator} actually stops a Spring context from finishing
 * refresh — not just that the method throws in isolation (that's
 * {@code TenantGuardStartupValidatorTest}) — when {@code app.expected-customer} is blank outside
 * the "mock"/"test" profiles (F-03/R-03). Uses {@link ApplicationContextRunner} (TST-17) rather
 * than a hand-rolled context: this is a config-validation concern, not a Mongo/Kafka one, so no
 * Testcontainers is needed here, and the runner owns the context's lifecycle (no manual close).
 */
class TenantGuardStartupContextTest {

    @Test
    void startupFailsWhenExpectedCustomerIsEmptyWithNoProfile() {
        runnerWith("", new MockEnvironment()).run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .isInstanceOf(BeanCreationException.class)
                    .rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("EXPECTED_CUSTOMER");
        });
    }

    @Test
    void startupFailsWhenExpectedCustomerIsEmptyUnderADeployProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");

        runnerWith("", environment).run(context -> assertThat(context).hasFailed());
    }

    @Test
    void startupSucceedsWhenExpectedCustomerIsEmptyUnderMockProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("mock");

        runnerWith("", environment).run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void startupSucceedsWhenExpectedCustomerIsEmptyUnderTestProfile() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("test");

        runnerWith("", environment).run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void startupSucceedsWhenExpectedCustomerIsConfigured() {
        runnerWith("store-a", new MockEnvironment()).run(context -> assertThat(context).hasNotFailed());
    }

    private static ApplicationContextRunner runnerWith(String expectedCustomer, MockEnvironment environment) {
        return new ApplicationContextRunner()
                .withBean(TenantGuardStartupValidator.class, expectedCustomer, environment);
    }
}
