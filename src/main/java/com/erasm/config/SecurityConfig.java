package com.erasm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.erasm.security.CustomUserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.erasm.security.JwtAuthenticationFilter;

@Configuration
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
@org.springframework.transaction.annotation.EnableTransactionManagement(order = 0)
public class SecurityConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SecurityConfig.class);

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final CustomUserDetailsService customUserDetailsService;
	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,CustomUserDetailsService customUserDetailsService) {
	    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
	    this.customUserDetailsService = customUserDetailsService;
	}
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http

                .csrf(csrf -> csrf.disable())
                .logout(logout -> logout.disable())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((req, res, ex) -> { log.warn("Authentication required"); res.setStatus(401); })
                        .accessDeniedHandler((req, res, ex) -> { log.warn("Action denied"); res.setStatus(403); }))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                    .requestMatchers(HttpMethod.GET, "/", "/index.html", "/app.js", "/style.css", "/workspace.svg", "/auth/setup").permitAll()
                    .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                    .requestMatchers("/me/**", "/auth/logout").authenticated()
                    .requestMatchers(HttpMethod.GET, "/dashboard/**").hasAnyRole(
                            "ADMIN", "RESOURCE_MANAGER", "DELIVERY_MANAGER", "AUDITOR")
                    .requestMatchers(HttpMethod.GET, "/audit-logs/**").hasAnyRole("ADMIN", "AUDITOR")
                    .requestMatchers(HttpMethod.GET, "/skills/**").hasAnyRole(
                            "ADMIN", "DELIVERY_MANAGER", "RESOURCE_MANAGER", "EMPLOYEE")
                    .requestMatchers(HttpMethod.GET, "/employees/**", "/projects/**", "/allocations/**",
                            "/resource-requests/**", "/employee-skills/**", "/certifications/**")
                            .hasAnyRole("ADMIN", "DELIVERY_MANAGER", "RESOURCE_MANAGER")
                    .requestMatchers(HttpMethod.POST, "/projects/**", "/resource-requests/**")
                            .hasAnyRole("ADMIN", "DELIVERY_MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/projects/**").hasAnyRole("ADMIN", "DELIVERY_MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/resource-requests/*/submit")
                            .hasAnyRole("ADMIN", "DELIVERY_MANAGER", "RESOURCE_MANAGER")
                    .requestMatchers(HttpMethod.POST, "/allocations/**").hasAnyRole("ADMIN", "RESOURCE_MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/resource-requests/**", "/allocations/**")
                            .hasAnyRole("ADMIN", "RESOURCE_MANAGER")
                    .requestMatchers("/users/**", "/roles/**", "/employees/**", "/skills/**",
                            "/employee-skills/**", "/certifications/**", "/resource-requests/**",
                            "/allocations/**", "/projects/**").hasRole("ADMIN")
                    .anyRequest().denyAll());
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

}