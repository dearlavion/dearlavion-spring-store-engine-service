package com.dearlavion.storeengine.survey;

import com.dearlavion.storeengine.config.SecurityConfig;
import com.dearlavion.storeengine.security.AuthClientService;
import com.dearlavion.storeengine.security.AuthenticationFilter;
import com.dearlavion.storeengine.security.VerifyResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** "Try a trip" is a POST that only reads, so it needs the {@code BASIC_READ} permission, not {@code BASIC_UPDATE}.
 * Real security chain, stub route, no database.
 *
 * <p>No active profile, so the real tenant check runs on every request; {@code post} gives a
 * matching "store-a" tenant on both sides since tenant isolation itself is covered separately
 * ({@code TenantIsolationSecurityTest}, F-03/R-03). */
@SpringJUnitWebConfig(ExplainSecurityTest.Config.class)
@TestPropertySource(properties = {"app.frontend-origin=http://localhost:4200"})
class ExplainSecurityTest {

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, AuthenticationFilter.class})
    static class Config {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }

        @Bean
        Stub stub() {
            return new Stub();
        }
    }

    @RestController
    static class Stub {
        @RequestMapping({"/admin/survey/explain", "/admin/other"})
        String ok() {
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

    private int post(String path, String role, List<String> permissions) throws Exception {
        VerifyResponse response = new VerifyResponse();
        response.setValid(true);
        response.setUserId("id-1");
        response.setUsername("ann");
        response.setActiveProfile(role);
        response.setPermissions(permissions);
        response.setCustomer("store-a");
        when(authClient.verify(anyString())).thenReturn(response);
        when(authClient.expectedCustomer()).thenReturn("store-a");
        return mvc.perform(request(HttpMethod.POST, path).header("Authorization", "Bearer t"))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void aReadOnlyAdminMayTryATripButNotCreateAnythingElse() throws Exception {
        assertThat(post("/admin/survey/explain", "STAFF", List.of("BASIC_READ"))).isEqualTo(200);
        assertThat(post("/admin/other", "STAFF", List.of("BASIC_READ"))).isEqualTo(403);
    }

    @Test
    void anAdminWithoutReadIsRefused() throws Exception {
        assertThat(post("/admin/survey/explain", "ADMIN", List.of("BASIC_UPDATE", "BASIC_DELETE"))).isEqualTo(403);
    }

    @Test
    void aRegularUserIsRefused() throws Exception {
        assertThat(post("/admin/survey/explain", "USER", List.of("BASIC_READ"))).isEqualTo(403);
    }

    @Test
    void noTokenIsRefused() throws Exception {
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/survey/explain")).andReturn().getResponse().getStatus())
                .isEqualTo(403);
    }
}
