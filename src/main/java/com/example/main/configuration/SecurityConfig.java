package com.example.main.configuration;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {
    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    private static final String[] SWAGGER_WHITELIST = {
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-ui/index.html",
            "/swagger-resources/**",
            "/webjars/**"
    };
   @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
    security
        .csrf(c -> c.disable())
        .cors(c -> {})
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(SWAGGER_WHITELIST).permitAll()
                .requestMatchers(
                        "/api/v1/admin/create",
                        "/api/v1/admin/login",
                        "/api/v1/admin/logout" ,
                        "/api/v1/verification/**",
                        "/api/ai/cloudflare/**"
                        // ✅ logout allow
                ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/schema/government-services",
                                "/api/v1/schema/government-services/category/**",
                                "/api/v1/schema/government-services/*"
                        ).permitAll()
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/community/posts/*/images/*"
                ).permitAll()
                .requestMatchers("/api/v1/admin/create").hasAnyRole("USER","ADMIN")
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v2/village/create").hasRole("ADMIN")
                .requestMatchers("/api/v2/village/find").hasAnyRole("USER" , "ADMIN")
                .requestMatchers("/api/v2/village/byid/{id}").hasAnyRole("USER" , "ADMIN")
                .requestMatchers("/api/v2/village/**").hasRole("ADMIN")
                .requestMatchers("/api/villages/info/create").hasRole("ADMIN")
                .requestMatchers("/api/v2/problems/create").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/v2/problems").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/v2/problems/{id}").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/v2/problems/update/{id}").hasAnyRole( "ADMIN","USER")
                .requestMatchers("/api/v2/problems/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/email/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/notifications/**").hasAnyRole("ADMIN" , "USER")
                .requestMatchers("/api/v2/village/knowledge/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/users/**").hasAnyRole("USER" , "ADMIN")
                        .requestMatchers("/api/v1/dashboard/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/news/news").hasAnyRole("ADMIN" , "USER")
                        .requestMatchers("/api/v1/news/admin/news/{id}").hasAnyRole("ADMIN" , "USER")
                        .requestMatchers("/api/v1/news/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/schema/**").hasRole("ADMIN")
                        .requestMatchers("/api/v2/village/ai-usage/**").hasRole("ADMIN")
                .requestMatchers("/api/ai/**").hasAnyRole("USER" , "ADMIN")
                .requestMatchers("/api/v1/search/**").hasAnyRole("USER" , "ADMIN")
                .requestMatchers("/api/v1/community/posts/**").hasAnyRole("USER" , "ADMIN")
                .requestMatchers(
                        "/api/v1/community/posts/*/like",
                        "/api/v1/community/posts/*/likes").hasAnyRole("USER", "ADMIN")
                .requestMatchers(
                        "/api/v1/community/posts/*/comments",
                        "/api/v1/community/comments/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated());
    return security.build();
}
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173",
                        "http://localhost:5174"
                )

        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH","DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
