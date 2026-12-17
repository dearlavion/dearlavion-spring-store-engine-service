package com.dearlavion.storeengine.masterdata;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/**
 * The master-data routes behind the real security chain, with stub controllers standing in for the
 * real ones. No database, so no Docker. What it pins: every list is readable without a token (the
 * survey page loads before anyone logs in), and writing needs the admin permission for the method.
 *
 * <p>No active profile, so the real tenant check runs on every request; {@code tokenFor} gives a
 * matching "store-a" tenant on both sides since tenant isolation itself is covered separately
 * ({@code TenantIsolationSecurityTest}, F-03/R-03).
 */
@SpringJUnitWebConfig(MasterDataSecurityTest.Config.class)
@TestPropertySource(properties = {"app.frontend-origin=http://localhost:4200"})
class MasterDataSecurityTest {

    private static final List<String> PUBLIC_READS = List.of(
            "/destinations", "/seasons", "/parties", "/transportation-modes", "/activities",
            "/kit-categories", "/durations", "/genders", "/product-categories",
            "/collections", "/collections/fabricType/items");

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
        @RequestMapping({"/destinations", "/seasons", "/parties", "/transportation-modes", "/activities",
                "/kit-categories", "/durations", "/genders", "/product-categories", "/collections",
                "/collections/{key}/items", "/admin/destinations", "/admin/collections"})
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

    private void tokenFor(String role, List<String> permissions) {
        VerifyResponse response = new VerifyResponse();
        response.setValid(true);
        response.setUserId("id-1");
        response.setUsername("ann");
        response.setActiveProfile(role);
        response.setPermissions(permissions);
        response.setCustomer("store-a");
        when(authClient.verify(anyString())).thenReturn(response);
        when(authClient.expectedCustomer()).thenReturn("store-a");
    }

    @Test
    void everyListCanBeReadWithoutLoggingIn() throws Exception {
        for (String path : PUBLIC_READS) {
            assertThat(mvc.perform(get(path)).andReturn().getResponse().getStatus())
                    .as(path).isEqualTo(200);
        }
    }

    @Test
    void writingWithoutLoggingInIsRefused() throws Exception {
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/destinations")).andReturn().getResponse().getStatus())
                .isEqualTo(403);
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/collections")).andReturn().getResponse().getStatus())
                .isEqualTo(403);
    }

    @Test
    void writingFollowsTheAdminPermissionForTheMethod() throws Exception {
        tokenFor("ADMIN", List.of("BASIC_READ"));
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/destinations").header("Authorization", "Bearer t"))
                .andReturn().getResponse().getStatus()).isEqualTo(403);

        tokenFor("ADMIN", List.of("BASIC_UPDATE"));
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/destinations").header("Authorization", "Bearer t"))
                .andReturn().getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void aRegularUserCannotWrite() throws Exception {
        tokenFor("USER", List.of("BASIC_READ", "BASIC_UPDATE", "BASIC_DELETE"));
        assertThat(mvc.perform(request(HttpMethod.POST, "/admin/destinations").header("Authorization", "Bearer t"))
                .andReturn().getResponse().getStatus()).isEqualTo(403);
    }
}
