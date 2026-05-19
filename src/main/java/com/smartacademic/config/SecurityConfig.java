package com.smartacademic.config;

import com.smartacademic.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())

            // Bật CSRF – MVC truyền thống dùng form, cần bảo vệ CSRF
            // Thymeleaf tự inject th:action nên csrf token được gửi tự động
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

            // Phân quyền URI
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/auth/**", "/uploads/**",
                    "/css/**", "/js/**", "/images/**", "/error"
                ).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/lecturer/**").hasRole("LECTURER")
                .requestMatchers("/student/**").hasRole("STUDENT")
                .requestMatchers("/profile/**").authenticated()
                .anyRequest().authenticated()
            )

            // Form login – Spring Security tự xử lý POST /auth/login
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler((req, res, auth) -> {
                    // Redirect theo role sau khi login thành công
                    String role = auth.getAuthorities().iterator().next().getAuthority();
                    String target = switch (role) {
                        case "ROLE_ADMIN"    -> "/admin/dashboard";
                        case "ROLE_LECTURER" -> "/lecturer/dashboard";
                        default              -> "/student/dashboard";
                    };
                    res.sendRedirect(target);
                })
                .failureUrl("/auth/login?error=true")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // Session management – MVC dùng HttpSession
            .sessionManagement(session -> session
                .maximumSessions(1)         // Mỗi tài khoản 1 session
                .expiredUrl("/auth/login?expired=true")
            );

        return http.build();
    }
}