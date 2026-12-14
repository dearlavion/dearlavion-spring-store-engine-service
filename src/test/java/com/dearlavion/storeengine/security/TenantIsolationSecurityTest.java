package com.dearlavion.storeengine.security;

import com.dearlavion.storeengine.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * F-03/R-03: the real security chain (SecurityConfig + AuthenticationFilter), with auth-service
 * mocked, running under no active profile — i.e. a normal deploy profile, where
 * {@link TenantGuard} must NOT bypass tenant enforcement. Needs no database, so no Docker.
 *
 * <p>Before the fix, {@code AuthenticationFilter} skipped the tenant comparison entirely whenever
 * {@code app.expected-customer} was blank, so any tenant's token — including a foreign-tenant
 * ADMIN — was accepted on both {@code /admin/**} and ordinary authenticated routes like cart.
 */
@SpringJUnitWebConfig(TenantIsolationSecurityTest.Config.class)
@TestPropertySource(properties = {"app.frontend-origin=http://localhost:4200"})
class TenantIsolationSecurityTest {

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, AuthenticationFilter.class})
    static class Config {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }

        @Bean
        StubController stubController() {
            return new StubController();
        }
    }

    @RestController
    static class StubController {
        @GetMapping("/admin/things")
        String adminThings() {
            return "ok";
        }

        @GetMapping("/cart")
        String cart() {
            return "ok";
        }
    }

    @Autowired
    private WebApplicationContext context;

    @MockBean
    private AuthClientService authClient;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private int statusFor(String path, String role, List<String> permissions, String expectedCustomer, String tokenCustomer)
            throws Exception {
        VerifyResponse response = new VerifyResponse();
        response.setValid(true);
        response.setUserId("id-1");
        response.setUsername("ann");
        response.setActiveProfile(role);
        response.setPermissions(permissions);
        response.setCustomer(tokenCustomer);
        when(authClient.verify(anyString())).thenReturn(response);
        when(authClient.expectedCustomer()).thenReturn(expectedCustomer);

        return mvc.perform(get(path).header("Authorization", "Bearer t").accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void tokenFromAnotherTenantIsRejectedOnAdminRoute() throws Exception {
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "store-a", "store-b"))
                .isEqualTo(401);
    }

    @Test
    void tokenFromAnotherTenantIsRejectedOnCartRoute() throws Exception {
        assertThat(statusFor("/cart", "USER", List.of(), "store-a", "store-b")).isEqualTo(401);
    }

    @Test
    void tokenFromMatchingTenantIsAcceptedOnAdminRoute() throws Exception {
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "store-a", "store-a"))
                .isEqualTo(200);
    }

    @Test
    void tokenFromMatchingTenantIsAcceptedOnCartRoute() throws Exception {
        assertThat(statusFor("/cart", "USER", List.of(), "store-a", "store-a")).isEqualTo(200);
    }

    @Test
    void blankExpectedCustomerFailsClosedForF03InsteadOfDisablingTheCheck() throws Exception {
        // Defense in depth: TenantGuardStartupValidator should have refused to let the app start
        // this way, but if it is ever bypassed, a blank expected-customer must reject every
        // tenant rather than silently accept all of them (the original F-03/R-03 bug) — including
        // the two rows equals() alone would get wrong: a blank token customer, and no customer
        // claim at all. Objects.equals("", "") or Objects.equals(null, null) would both be true,
        // so the filter must reject blank explicitly rather than rely on equality.
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "", "store-b"))
                .isEqualTo(401);
        assertThat(statusFor("/cart", "USER", List.of(), "", "store-b")).isEqualTo(401);
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "", "")).isEqualTo(401);
        assertThat(statusFor("/cart", "USER", List.of(), "", "")).isEqualTo(401);
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "", null)).isEqualTo(401);
        assertThat(statusFor("/cart", "USER", List.of(), "", null)).isEqualTo(401);
    }
}
