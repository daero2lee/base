package com.dweax.common.web;

import com.dweax.common.security.AuthPrincipal;
import com.dweax.common.security.HeaderNames;
import com.dweax.common.security.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Thin authentication filter for the downstream servlet services: it reconstructs an
 * {@link AuthPrincipal} from the identity headers the gateway injected after validating the JWT
 * and stores it as a request attribute for {@link CurrentUserArgumentResolver} to resolve. There
 * is intentionally no token validation here — the gateway is the trust boundary.
 */
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    static final String PRINCIPAL_ATTRIBUTE = HeaderAuthenticationFilter.class.getName() + ".PRINCIPAL";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader(HeaderNames.USER_ID);
        if (StringUtils.hasText(userId)) {
            AuthPrincipal principal = new AuthPrincipal(
                    Long.valueOf(userId),
                    request.getHeader(HeaderNames.USER_EMAIL),
                    resolveRole(request.getHeader(HeaderNames.USER_ROLE)));
            request.setAttribute(PRINCIPAL_ATTRIBUTE, principal);
        }
        filterChain.doFilter(request, response);
    }

    private Role resolveRole(String role) {
        return StringUtils.hasText(role) ? Role.valueOf(role) : Role.USER;
    }
}
