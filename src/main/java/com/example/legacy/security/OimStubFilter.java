package com.example.legacy.security;

import java.io.IOException;
import java.security.Principal;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

/**
 * OUT OF SCOPE — Authentication.
 *
 * In production, application authentication is handled by an external provider
 * (Oracle Identity Manager / OIM) and is out of scope for this assessment.
 *
 * This stub filter simply injects a fixed, already-authenticated principal so
 * the rest of the application can run locally without OIM. It performs NO real
 * authentication and must never be used outside this mockup.
 */
public class OimStubFilter implements Filter {

    /** Pretend this user was authenticated upstream by OIM. */
    private static final String STUB_USER = "DEMOUSER";

    @Override
    public void init(FilterConfig filterConfig) { /* no-op */ }

    @Override
    public void destroy() { /* no-op */ }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) request;
        HttpServletRequest wrapped = new HttpServletRequestWrapper(http) {
            @Override
            public String getRemoteUser() {
                return STUB_USER;
            }
            @Override
            public Principal getUserPrincipal() {
                return () -> STUB_USER;
            }
        };
        chain.doFilter(wrapped, response);
    }
}
