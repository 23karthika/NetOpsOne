package com.netopsone.core_service.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SpringSecurity {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.disable())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                // ── SWAGGER ────────────────────────────────────────────────
                .requestMatchers(
                    "/swagger-ui.html", "/swagger-ui/**",
                    "/api-docs", "/api-docs/**",
                    "/v3/api-docs", "/v3/api-docs/**"
                ).permitAll()

                // ── SITES ──────────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/sites", "/sites/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.POST, "/sites")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.PUT, "/sites/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")

                // ── NODES ──────────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/nodes/**", "/sites/*/nodes")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.POST, "/nodes")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER","MANAGER")
                .requestMatchers(HttpMethod.PUT, "/nodes/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER","MANAGER")

                // ── INTERFACES ─────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/nodes/*/interfaces", "/interfaces/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.POST, "/nodes/*/interfaces")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER","MANAGER")
                .requestMatchers(HttpMethod.PUT, "/interfaces/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER","MANAGER")

                // ── VENDORS ────────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/vendors/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER")

                // ── FAULT REPORTS ──────────────────────────────────────────
                // Field Engineer's primary job — file fault reports on-site
                .requestMatchers(HttpMethod.POST, "/api/v1/fault-reports")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/api/v1/fault-reports")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/fault-reports/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER")

                // ── INCIDENT TICKETS ───────────────────────────────────────
                // Network Engineer creates and manages tickets
                .requestMatchers(HttpMethod.POST, "/api/v1/tickets")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/api/v1/tickets", "/api/v1/tickets/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                // Field Engineer updates progress and records repairs
                .requestMatchers(HttpMethod.PATCH, "/api/v1/tickets/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER")
                // Field Engineer uploads photos and logs as evidence
                .requestMatchers(HttpMethod.POST, "/api/v1/tickets/*/attachments")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER","FIELD_ENGINEER")

                // ── HEALTH CHECKS ──────────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/v1/health-checks", "/api/v1/health-checks/run")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/api/v1/health-checks", "/api/v1/health-checks/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/health-checks/**")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")

                // ── CAPACITY RECORDS ───────────────────────────────────────
                // Network Engineer records manual capacity measurements
                .requestMatchers(HttpMethod.POST, "/capacity-records")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/capacity-records")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","AUDITOR")

                // ── CAPACITY PLANS ─────────────────────────────────────────
                // Network Engineer submits upgrade proposals
                .requestMatchers(HttpMethod.POST, "/capacity-plans")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/capacity-plans")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","AUDITOR")
                // Manager approves — decision permanently tied to their name
                .requestMatchers(HttpMethod.POST, "/capacity-plans/*/approve")
                    .hasAnyRole("ADMIN","MANAGER")

                // ── CHANGE EVIDENCE ────────────────────────────────────────
                // Network Engineer uploads traffic graphs and supporting evidence
                .requestMatchers(HttpMethod.POST, "/capacity-plans/*/evidence")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/capacity-plans/*/evidence", "/capacity-plans/*/evidence/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","AUDITOR")

                // ── REPORTS ────────────────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/v1/reports")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER")
                .requestMatchers(HttpMethod.GET, "/api/v1/reports", "/api/v1/reports/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","AUDITOR")

                // ── KPIs ───────────────────────────────────────────────────
                .requestMatchers(HttpMethod.POST, "/api/v1/kpis")
                    .hasAnyRole("ADMIN","MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/v1/kpis", "/api/v1/kpis/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","AUDITOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/kpis/**")
                    .hasAnyRole("ADMIN","MANAGER")

                // ── NOTIFICATIONS ──────────────────────────────────────────
                // System creates notifications via Network Engineer actions
                .requestMatchers(HttpMethod.POST, "/api/v1/notifications")
                    .hasAnyRole("ADMIN","NETWORK_ENGINEER")
                // All users read and mark their own notifications
                .requestMatchers(HttpMethod.GET, "/api/v1/notifications/**")
                    .authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/v1/notifications/**")
                    .authenticated()

                // ── TASKS ──────────────────────────────────────────────────
                // Manager assigns tasks to engineers
                .requestMatchers(HttpMethod.POST, "/api/v1/tasks")
                    .hasAnyRole("ADMIN","MANAGER")
                // Engineers view and update their own tasks
                .requestMatchers(HttpMethod.GET, "/api/v1/tasks/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/tasks/**")
                    .hasAnyRole("ADMIN","MANAGER","NETWORK_ENGINEER","FIELD_ENGINEER")

                // ── AUDIT LOGS ─────────────────────────────────────────────
                // Handled by @PreAuthorize in AuditLogController
                // Change that annotation to hasAnyRole('ADMIN','AUDITOR')
                .requestMatchers("/audit-logs/**")
                    .hasAnyRole("ADMIN","AUDITOR")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .httpBasic(h -> h.disable())
            .formLogin(f -> f.disable());

        return http.build();
    }
}