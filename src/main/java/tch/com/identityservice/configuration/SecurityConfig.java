package tch.com.identityservice.configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tch.com.identityservice.security.JwtAuthenticationFilter;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security filter chain");
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> {
                    // Debug log cho cấu hình bảo mật
                    log.info("Configuring authentication rules");

                    // Các endpoint công khai
                    auth.requestMatchers("/auth/**").permitAll();
                    auth.requestMatchers("/files/**").permitAll();
                    auth.requestMatchers("/consumer/payments/vnpay/return").permitAll();
                    auth.requestMatchers("/chat/**").permitAll();

                    // Endpoints truy xuất nguồn gốc cho phép truy cập công khai
                    auth.requestMatchers("/trace/**").permitAll();
                    auth.requestMatchers("/api/v1/trace/**").permitAll();
                    auth.requestMatchers("/trace/qr/**").permitAll();
                    auth.requestMatchers("/trace/product/**").permitAll();
                    auth.requestMatchers("/api/v1/trace/qr/**").permitAll();
                    auth.requestMatchers("/api/v1/trace/product/**").permitAll();

                    // Cho phép tất cả các API sản phẩm công khai
                    // Test với cả đường dẫn tương đối và tuyệt đối (với context-path)
                    auth.requestMatchers("/products/**").permitAll();
                    auth.requestMatchers("/api/v1/products/**").permitAll();
                    auth.requestMatchers("/consumer/products/**").permitAll();
                    auth.requestMatchers("/api/v1/consumer/products/**").permitAll();

                    // Chỉ định cụ thể
                    auth.requestMatchers("/products/search").permitAll();
                    auth.requestMatchers("/products/categories").permitAll();
                    auth.requestMatchers("/products/suggested").permitAll();
                    auth.requestMatchers("/api/v1/products/search").permitAll();
                    auth.requestMatchers("/api/v1/products/categories").permitAll();
                    auth.requestMatchers("/api/v1/products/suggested").permitAll();

                    // Phân quyền các endpoint khác
                    auth.requestMatchers("/admin/monitoring/**").hasRole("ADMIN");
                    auth.requestMatchers("/admin/**").hasRole("ADMIN");
                    auth.requestMatchers("/farmer/**").hasRole("FARMER");

                    // Endpoint theo dõi đơn hàng cho cả người tiêu dùng và nông dân
                    auth.requestMatchers("/track/**").hasAnyRole("CONSUMER", "FARMER");
                    auth.requestMatchers("/api/v1/track/**").hasAnyRole("CONSUMER", "FARMER");

                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        log.info("Security filter chain configured successfully");
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        log.info("Configuring CORS");
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration
                .setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Auth-Token", "Origin", "Accept"));
        configuration.setExposedHeaders(Arrays.asList("X-Auth-Token", "Authorization"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        log.info("CORS configuration completed");
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
