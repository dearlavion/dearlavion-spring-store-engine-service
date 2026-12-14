package com.dearlavion.storeengine.security;

import com.dearlavion.storeengine.common.exception.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Populates the SecurityContext from a Bearer token, delegating verification to auth-service.
 * Ported from NestJS's resolveUser()/AuthGuard/OptionalAuthGuard/AdminGuard (src/auth/auth.ts):
 *
 * <ul>
 *   <li>No token at all → let the request through unauthenticated. Whether that's then rejected
 *       depends on the route's matcher in {@link com.dearlavion.storeengine.config.SecurityConfig}
 *       (.authenticated() → Spring's default entry point 403s it; .permitAll() → allowed, the
 *       OptionalAuthGuard case, e.g. the public survey).</li>
 *   <li>Token present but invalid/unverifiable, or valid but wrong tenant → 401 immediately, even
 *       on an otherwise-public route. This matches resolveUser() throwing UnauthorizedException
 *       unconditionally on a bad token, regardless of which guard called it. The tenant comparison
 *       always runs outside the "mock"/"test" profiles ({@link TenantGuard}) — F-03/R-03: it used
 *       to short-circuit whenever {@code app.expected-customer} was blank, which silently accepted
 *       any tenant's token, including a foreign-tenant ADMIN.</li>
 *   <li>Valid token → SecurityContext gets an {@link AuthenticatedUser} principal, always with
 *       ROLE_USER, plus ROLE_ADMIN when role ∈ {ADMIN,STAFF}; the username never grants admin.
 *       Admins also get a PERM_* authority per permission, which
 *       {@link com.dearlavion.storeengine.config.SecurityConfig} requires per request method.</li>
 * </ul>
 */
@Slf4j
@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private static final Set<String> ADMIN_ROLES = Set.of("ADMIN", "STAFF");

    private final AuthClientService authClient;
    private final ObjectMapper objectMapper;

    /** Resolved once at startup (PRF-13): active profiles never change at runtime, so there is no
     * reason to re-stream {@link TenantGuard#isBypassed(Environment)} on every request. A plain
     * constructor is used instead of {@code @RequiredArgsConstructor} because this field is
     * derived, not injected as-is. */
    private final boolean tenantCheckBypassed;

    public AuthenticationFilter(AuthClientService authClient, ObjectMapper objectMapper, Environment environment) {
        this.authClient = authClient;
        this.objectMapper = objectMapper;
        this.tenantCheckBypassed = TenantGuard.isBypassed(environment);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        VerifyResponse verification = authClient.verify(token);
        if (verification == null || !verification.isValid() || verification.getUserId() == null) {
            writeUnauthorized(response, "Invalid token");
            return;
        }

        // Always compared outside the mock/test profiles — no blank short-circuit, and blank is
        // rejected explicitly rather than via equals(): startup should have refused to reach this
        // point blank (TenantGuardStartupValidator), but if it ever did, a blank expectedCustomer
        // must not accidentally equal a blank/empty token customer and fail open.
        String expectedCustomer = authClient.expectedCustomer();
        boolean expectedCustomerBlank = expectedCustomer == null || expectedCustomer.isBlank();
        boolean tenantMismatch = !expectedCustomerBlank && !expectedCustomer.equals(verification.getCustomer());
        if (!tenantCheckBypassed && (expectedCustomerBlank || tenantMismatch)) {
            // Client response is identical either way — never leak config state to the caller —
            // but the two causes are worth telling apart in ops logs: one is a foreign-tenant
            // probe, the other is "we misconfigured this store and just locked out every user."
            if (expectedCustomerBlank) {
                log.warn("Rejected request: app.expected-customer is blank outside the mock/test "
                        + "profiles — TenantGuardStartupValidator should have refused to start this "
                        + "way; rejecting instead of failing open (userId={})", verification.getUserId());
            } else {
                log.warn("Rejected request: bearer token's tenant does not match this store's configured "
                        + "tenant (userId={})", verification.getUserId());
            }
            writeUnauthorized(response, "Token does not belong to this tenant");
            return;
        }

        AuthenticatedUser user = new AuthenticatedUser(
                verification.getUserId(),
                verification.getUsername() == null ? "" : verification.getUsername(),
                verification.getEmail(),
                verification.getActiveProfile(),
                verification.getCustomer()
        );

        boolean isAdmin = user.role() != null && ADMIN_ROLES.contains(user.role());

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        if (isAdmin) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            adminAuthorities(verification.getPermissions())
                    .forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        }

        var auth = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    /** What an admin may do. An auth-service too old to send permissions means everything;
     * otherwise exactly what auth-service lists. */
    private static List<String> adminAuthorities(List<String> granted) {
        if (granted == null) return AdminPermissions.ALL;
        return AdminPermissions.ALL.stream()
                .filter(authority -> granted.contains(authority.substring("PERM_".length())))
                .toList();
    }

    /**
     * Writes the 401 response directly rather than calling response.sendError(). sendError()
     * triggers Spring Boot's internal forward to /error, which gets re-evaluated by this same
     * security filter chain (as a FORWARD dispatch) — since no Authentication was ever set, that
     * second pass hits the default entry point and silently clobbers the 401 with a 403. Writing
     * the response body ourselves sidesteps that redispatch entirely, and also lets the error body
     * match GlobalExceptionHandler's ApiError shape instead of Spring Boot's default /error shape.
     */
    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        ApiError body = new ApiError(HttpStatus.UNAUTHORIZED.value(), message, HttpStatus.UNAUTHORIZED.getReasonPhrase());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
