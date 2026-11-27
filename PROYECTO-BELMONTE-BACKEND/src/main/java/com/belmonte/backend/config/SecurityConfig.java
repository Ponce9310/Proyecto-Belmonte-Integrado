package com.belmonte.backend.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // El filtro JWT se ejecuta solamente dentro de Spring Security.
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        AccessDeniedHandler forbidden = (request, response, exception) ->
                response.sendError(HttpStatus.FORBIDDEN.value());

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST,
                                "/api/usuarios/registro", "/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/perfil").authenticated()

                        // Administración de cuentas y perfiles.
                        .requestMatchers("/api/usuarios/**", "/api/pasajeros/**",
                                "/api/conductores/**", "/api/administradores/**")
                        .hasRole("ADMINISTRADOR")

                        // Los servicios comprueban qué registros puede ver o modificar cada usuario.
                        .requestMatchers(HttpMethod.POST, "/api/notificaciones/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers("/api/traslados/**", "/api/notificaciones/**",
                                "/api/historial/**").hasAnyRole(
                                "PASAJERO", "CONDUCTOR", "ADMINISTRADOR")

                        .requestMatchers(HttpMethod.GET, "/api/ubicaciones/**")
                        .hasAnyRole("PASAJERO", "CONDUCTOR", "ADMINISTRADOR")
                        .requestMatchers("/api/ubicaciones/**").hasRole("ADMINISTRADOR")

                        .requestMatchers("/api/reportes/**").hasRole("ADMINISTRADOR")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
