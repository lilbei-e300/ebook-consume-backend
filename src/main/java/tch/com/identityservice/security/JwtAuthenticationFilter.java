package tch.com.identityservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.utils.JwtUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String path = request.getRequestURI();

        // Không áp dụng filter cho các public endpoints
        if (shouldBypassFilter(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String queryString = request.getQueryString();

        log.debug("Processing request {} for URI: {} with query: {}", method, requestURI, queryString);

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No valid Authorization header found for URI: {}, proceeding without authentication", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        if (!jwtUtils.validateToken(jwt)) {
            log.debug("Invalid JWT token for URI: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtUtils.getUsernameFromToken(jwt);
        log.debug("JWT token validated for user: {} on URI: {}", username, requestURI);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            userRepository.findByUsername(username).ifPresent(user -> {
                List<SimpleGrantedAuthority> authorities = getAuthorities(user);
                log.debug("Setting authentication for user: {} with roles: {} on URI: {}",
                        username, authorities, requestURI);

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        authorities);

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            });
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        String servletPath = request.getServletPath();

        log.debug("Evaluating path '{}' with context path '{}', servlet path '{}' for JWT filter",
                path, contextPath, servletPath);

        // Kiểm tra đường dẫn trực tiếp (với context-path)
        boolean shouldNotFilter = path.startsWith(contextPath + "/auth/") ||
                path.startsWith(contextPath + "/files/") ||
                path.startsWith(contextPath + "/products/") ||
                path.startsWith(contextPath + "/api-docs") ||
                path.startsWith(contextPath + "/swagger-ui") ||
                path.startsWith(contextPath + "/swagger-ui.html") ||
                path.startsWith(contextPath + "/trace/");

        // Nếu URL không có context-path hoặc kiểm tra trên đã không khớp, thử tương đối
        if (!shouldNotFilter) {
            String relativePath = path;
            if (!contextPath.isEmpty() && path.startsWith(contextPath)) {
                relativePath = path.substring(contextPath.length());
            }

            log.debug("Checking relative path: '{}'", relativePath);

            shouldNotFilter = relativePath.startsWith("/auth/") ||
                    relativePath.startsWith("/files/") ||
                    relativePath.startsWith("/products/") ||
                    relativePath.startsWith("/api-docs") ||
                    relativePath.startsWith("/swagger-ui") ||
                    relativePath.startsWith("/swagger-ui.html") ||
                    relativePath.startsWith("/trace/");
        }

        if (shouldNotFilter) {
            log.debug("Skipping JWT filter for permitAll path: '{}'", path);
        } else {
            log.debug("JWT filter will process path: '{}'", path);
        }

        return shouldNotFilter;
    }

    private List<SimpleGrantedAuthority> getAuthorities(User user) {
        String role = "ROLE_" + user.getRole().toString().toUpperCase();
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    private boolean shouldBypassFilter(String path) {
        return path.startsWith("/auth/") ||
                path.startsWith("/api/v1/auth/") ||
                path.startsWith("/products/") ||
                path.startsWith("/api/v1/products/") ||
                path.startsWith("/files/") ||
                path.startsWith("/api/v1/files/") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/api/v1/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/api/v1/swagger-ui") ||
                path.startsWith("/api-docs") ||
                path.startsWith("/api/v1/api-docs") ||
                path.startsWith("/system/") ||
                path.startsWith("/api/v1/system/") ||
                path.startsWith("/trace/") ||
                path.startsWith("/api/v1/trace/") ||
                path.startsWith("/chat/") ||
                path.startsWith("/api/v1/chat/");
    }
}