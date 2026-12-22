package com.example.bookshop.config;

import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtDecoderConfig decoderConfig;
    private final CustomUserDetailsService customUserDetailsService;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); 
    }

    @Bean
    public BearerTokenResolver bearerTokenResolver() {
        BearerTokenResolver defaultResolver = new DefaultBearerTokenResolver();
        return request -> {
            String requestPath = request.getRequestURI().substring(request.getContextPath().length());
            if (isPublicAuthEndpoint(requestPath)) {
                return null;
            }
            return defaultResolver.resolve(request);
        };
    }

    private boolean isPublicAuthEndpoint(String requestPath) {
        return requestPath.equals("/api/auth")
                || requestPath.startsWith("/api/auth/")
                || requestPath.equals("/api/login")
                || requestPath.equals("/api/register")
                || requestPath.equals("/api/refresh");
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authenticationException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            ApiResponse<Void> body = ApiResponse.error(
                    "Authentication failed: token is missing, invalid, or expired");
            response.getWriter().write(objectMapper.writeValueAsString(body));
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            ApiResponse<Void> body = ApiResponse.error(
                    "Access denied: you do not have permission to access this resource");
            response.getWriter().write(objectMapper.writeValueAsString(body));
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/", "/home", "/api/register", "/api/login", "/api/auth/**", "/css/**", "/js/**", "/error", "/api/refresh", "/api/verify-email","/ws-chat/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/books/**", "/api/categories/**").permitAll()
                .requestMatchers("/api/orders/vnpay-return").permitAll()
                .requestMatchers("/api/admin/reports/**").hasRole("ADMIN")
                .requestMatchers(
                        "/api/admin/orders/**",
                        "/api/admin/books/**",
                        "/api/admin/categories/**",
                        "/api/admin/authors/**",
                        "/api/admin/publishers/**",
                        "/api/admin/chat/**"
                ).hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.POST, "/api/books/**", "/api/categories/**", "/api/authors/**", "/api/publishers/**").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.PUT, "/api/books/**", "/api/categories/**", "/api/authors/**", "/api/publishers/**").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers(HttpMethod.DELETE, "/api/books/**", "/api/categories/**", "/api/authors/**", "/api/publishers/**").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers("/api/chat/rooms", "/api/chat/room/*/close").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                .anyRequest().authenticated()
            )
            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(authenticationEntryPoint())
                    .accessDeniedHandler(accessDeniedHandler()))
            .oauth2ResourceServer(oauth2 -> oauth2
                    .bearerTokenResolver(bearerTokenResolver())
                    .authenticationEntryPoint(authenticationEntryPoint())
                    .accessDeniedHandler(accessDeniedHandler())
                    .jwt(jwtConfigurer -> jwtConfigurer
                            .decoder(decoderConfig)
                            .jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }
   

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(customUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        return jwt -> {
            String username = jwt.getSubject();
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
            return new UsernamePasswordAuthenticationToken(
                    userDetails, jwt, userDetails.getAuthorities());
        };
    }
}

