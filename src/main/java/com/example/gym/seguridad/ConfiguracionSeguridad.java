package com.example.gym.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class ConfiguracionSeguridad {

    @Bean
    public PasswordEncoder codificadorClaves() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager gestorAutenticacion(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain cadenaApi(HttpSecurity http, JwtFiltro jwtFiltro) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/api/auth/login").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"error\":\"Token JWT faltante o invalido\"}");
                }))
            .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain cadenaWeb(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/", "/catalogo", "/nosotros", "/login", "/registro",
                        "/css/**", "/img/**", "/error").permitAll()
                .requestMatchers("/planes/**",
                        "/pagos/eliminar/**",
                        "/clientes/guardar",
                        "/clientes/editar/**",
                        "/clientes/eliminar/**",
                        "/clientes/buscar",
                        "/matriculas/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/graficas/**", "/consultas/**")
                        .hasAnyRole("ADMINISTRADOR", "ENTRENADOR")
                .requestMatchers("/matriculas/guardar", "/pagos/guardar")
                        .hasRole("CLIENTE")
                .requestMatchers("/matriculas")
                        .hasAnyRole("ADMINISTRADOR", "ENTRENADOR", "CLIENTE")
                .requestMatchers("/pagos")
                        .hasAnyRole("ADMINISTRADOR", "CLIENTE")
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .permitAll())
            .logout(salir -> salir
                .logoutSuccessUrl("/")
                .permitAll())
            .exceptionHandling(error -> error
                .accessDeniedPage("/acceso-denegado"));

        return http.build();
    }
}