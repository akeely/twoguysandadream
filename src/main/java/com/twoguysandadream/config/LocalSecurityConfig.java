package com.twoguysandadream.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Local development security. Authentication uses the WireMock OAuth provider from docker-compose.yml, so no Google
 * credentials are needed. CSRF is disabled because the Vite dev server serves a static HTML page with a placeholder
 * token; production keeps CSRF protection.
 */
@Configuration
@EnableWebSecurity
@Profile("local")
public class LocalSecurityConfig {

    @Bean
    public SecurityFilterChain localSecurityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/css/**", "/img/**", "/js/**", "/local/login").permitAll()
                .anyRequest().authenticated())
            .oauth2Login(oauth -> oauth.loginPage("/local/login"))
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/local/login")
                .invalidateHttpSession(true));

        return http.build();
    }
}
