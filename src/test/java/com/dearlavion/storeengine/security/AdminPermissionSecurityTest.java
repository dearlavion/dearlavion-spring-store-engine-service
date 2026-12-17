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
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** The real security chain (SecurityConfig + AuthenticationFilter) in front of a stub admin route,
 * with auth-service mocked. Needs no database, so no Docker.
 *
 * <p>No active profile, so the real tenant check in {@link AuthenticationFilter} runs on every
 * request here (not the {@link TenantGuard} bypass) — every fixture below carries a matching
 * "store-a" tenant on both sides so the permission matrix, which is what this class tests, isn't
 * confused with tenant isolation itself, covered separately by {@code TenantIsolationSecurityTest}
 * (F-03/R-03). */
@SpringJUnitWebConfig(AdminPermissionSecurityTest.Config.class)
@TestPropertySource(properties = {"app.frontend-origin=http://localhost:4200"})
class AdminPermissionSecurityTest {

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
        @RequestMapping("/admin/things")
        String things() {
            return "ok";
        }
    }

    private static final List<HttpMethod> METHODS = List.of(
            HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE);

    @Autowired
    private WebApplicationContext context;

    @MockBean
    private AuthClientService authClient;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** Status per method, in METHODS order, for a token that verifies as this identity. */
    private List<Integer> statuses(String username, String role, List<String> permissions) throws Exception {
        VerifyResponse response = new VerifyResponse();
        response.setValid(true);
        response.setUserId("id-1");
        response.setUsername(username);
        response.setActiveProfile(role);
        response.setPermissions(permissions);
        response.setCustomer("store-a");
        when(authClient.verify(anyString())).thenReturn(response);
        when(authClient.expectedCustomer()).thenReturn("store-a");

        List<Integer> result = new ArrayList<>();
        for (HttpMethod method : METHODS) {
            result.add(mvc.perform(request(method, "/admin/things").header("Authorization", "Bearer t"))
                    .andReturn().getResponse().getStatus());
        }
        return result;
    }

    @Test
    void fullAdminMayDoEverything() throws Exception {
        assertThat(statuses("ann", "ADMIN", List.of("BASIC_READ", "BASIC_UPDATE", "BASIC_DELETE")))
                .containsExactly(200, 200, 200, 200, 200);
    }

    @Test
    void readOnlyAdminMayOnlyRead() throws Exception {
        assertThat(statuses("ann", "STAFF", List.of("BASIC_READ"))).containsExactly(200, 403, 403, 403, 403);
    }

    @Test
    void eachWritePermissionOpensOnlyItsMethods() throws Exception {
        assertThat(statuses("ann", "ADMIN", List.of("BASIC_UPDATE"))).containsExactly(403, 200, 200, 200, 403);
        assertThat(statuses("ann", "ADMIN", List.of("BASIC_DELETE"))).containsExactly(403, 403, 403, 403, 200);
    }

    @Test
    void theOldPermissionNamesGrantNothing() throws Exception {
        assertThat(statuses("ann", "ADMIN", List.of("read", "create", "update", "delete"))).containsOnly(403);
    }

    @Test
    void adminWithNoPermissionsIsRefused() throws Exception {
        assertThat(statuses("ann", "ADMIN", List.of())).containsOnly(403);
    }

    @Test
    void regularUserIsRefusedEvenWithPermissionKeys() throws Exception {
        assertThat(statuses("bob", "USER", List.of("BASIC_READ", "BASIC_UPDATE", "BASIC_DELETE"))).containsOnly(403);
    }

    @Test
    void olderAuthServiceWithoutPermissionsKeepsFullAdminAccess() throws Exception {
        assertThat(statuses("ann", "ADMIN", null)).containsOnly(200);
        assertThat(statuses("bob", "USER", null)).containsOnly(403);
    }

    @Test
    void usernameNeverGrantsAdmin() throws Exception {
        assertThat(statuses("admin", "USER", List.of("BASIC_READ", "BASIC_UPDATE", "BASIC_DELETE"))).containsOnly(403);
    }
}
