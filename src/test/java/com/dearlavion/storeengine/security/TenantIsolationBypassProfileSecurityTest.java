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
import org.springframework.test.context.ActiveProfiles;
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
 * F-03/R-03, the narrow escape hatch: under the "mock" profile (a local sandbox) the tenant
 * comparison is deliberately skipped, same as "test", via {@link TenantGuard}. This is the one
 * place a mismatched tenant is still expected to pass — everywhere else it must 401
 * ({@code TenantIsolationSecurityTest}).
 */
@SpringJUnitWebConfig(TenantIsolationBypassProfileSecurityTest.Config.class)
@TestPropertySource(properties = {"app.frontend-origin=http://localhost:4200"})
@ActiveProfiles("mock")
class TenantIsolationBypassProfileSecurityTest {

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

    private int statusFor(String path, String role, List<String> permissions, String tokenCustomer) throws Exception {
        VerifyResponse response = new VerifyResponse();
        response.setValid(true);
        response.setUserId("id-1");
        response.setUsername("ann");
        response.setActiveProfile(role);
        response.setPermissions(permissions);
        response.setCustomer(tokenCustomer);
        when(authClient.verify(anyString())).thenReturn(response);
        when(authClient.expectedCustomer()).thenReturn("");

        return mvc.perform(get(path).header("Authorization", "Bearer t").accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void mismatchedTenantStillPassesUnderMockProfile() throws Exception {
        assertThat(statusFor("/admin/things", "ADMIN", List.of("BASIC_READ"), "store-b")).isEqualTo(200);
        assertThat(statusFor("/cart", "USER", List.of(), "store-b")).isEqualTo(200);
    }
}
