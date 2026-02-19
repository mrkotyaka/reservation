package ru.mrkotyaka.reservation.config;

import jakarta.persistence.Column;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, DataSource dataSource) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable) // Отключаем для тестов, но в проде будьте осторожны
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers(HttpMethod.GET, "/api/v1/reservation").permitAll()
                        .requestMatchers(HttpMethod.GET, "/crypting/*").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/change-password").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/reservation").hasAnyRole("MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reservation/freerooms").hasAnyRole("VIEWER", "MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reservation/customer-id/*").hasAnyRole("VIEWER", "MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reservation/customer-nickname/*").hasAnyRole("VIEWER", "MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/reservation/*/approve").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/reservation/*/cancel").hasRole("MODERATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/reservation/*").hasAnyRole("MODERATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/reservation/*").hasRole("OWNER")
                        .anyRequest().authenticated())
//                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        // Spring сам будет делать SELECT из таблиц users и authorities
        return new JdbcUserDetailsManager(dataSource);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
