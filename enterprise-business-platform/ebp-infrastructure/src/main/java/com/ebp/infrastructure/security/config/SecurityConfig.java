package com.ebp.infrastructure.security.config;

import com.ebp.infrastructure.security.web.BearerTokenAuthenticationFilter;
import com.ebp.infrastructure.security.web.SecurityFailureHandler;
import com.ebp.kernel.security.AuthenticationQueryService;
import com.ebp.kernel.security.TokenBlacklist;
import com.ebp.kernel.security.TokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 无状态令牌鉴权。
 * <p>公开接口：探活、登录、刷新令牌、OpenAPI 文档。
 * 其余接口默认要求携带有效访问令牌，方法上通过 {@code @PreAuthorize} 做权限校验。</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/platform/ping",
            "/api/identity/auth/login",
            "/api/identity/auth/refresh",
            "/actuator/health",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            TokenProvider tokenProvider, TokenBlacklist tokenBlacklist,
            AuthenticationQueryService authenticationQueryService,
            SecurityFailureHandler failureHandler) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(failureHandler)
                        .accessDeniedHandler(failureHandler))
                .addFilterBefore(
                        new BearerTokenAuthenticationFilter(tokenProvider, tokenBlacklist,
                                authenticationQueryService, platformAdminAuthoritiesMapper()),
                        UsernamePasswordAuthenticationFilter.class)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public PlatformAdminAuthoritiesMapper platformAdminAuthoritiesMapper() {
        return new PlatformAdminAuthoritiesMapper();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("*");
        configuration.addAllowedHeader("*");
        configuration.addAllowedMethod("*");
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
