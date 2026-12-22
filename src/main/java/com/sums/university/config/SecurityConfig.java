package com.sums.university.config;

import com.sums.university.security.CustomAccessDeniedHandler;
import com.sums.university.security.CustomAuthenticationFailureHandler;
import com.sums.university.security.CustomAuthenticationSuccessHandler;
import com.sums.university.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationSuccessHandler authenticationSuccessHandler;
    private final CustomAuthenticationFailureHandler authenticationFailureHandler;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          CustomAuthenticationSuccessHandler authenticationSuccessHandler,
                          CustomAuthenticationFailureHandler authenticationFailureHandler,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.userDetailsService = userDetailsService;
        this.authenticationSuccessHandler = authenticationSuccessHandler;
        this.authenticationFailureHandler = authenticationFailureHandler;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        http
            .authenticationProvider(authenticationProvider())
            .csrf(csrf -> csrf
                .csrfTokenRepository(new HttpSessionCsrfTokenRepository())
                .csrfTokenRequestHandler(requestHandler)
            )
            .authorizeHttpRequests(auth -> auth
                // Public probes expose only UP/DOWN; all application security rules remain in force.
                .requestMatchers("/health/live", "/health/ready").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/api/docs/csrf").permitAll()

                // 1. Public static resources
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()

                // 2. Public AGU welcome page and public info endpoints
                .requestMatchers("/", "/about", "/programs", "/admissions", "/campus-life", "/contact", "/appointments").permitAll()

                // 3. Public auth endpoints
                .requestMatchers("/login", "/register", "/registration-success",
                                 "/activate", "/activation", "/activation/**", "/activation-success", "/activation-error",
                                 "/resend-verification",
                                 "/forgot-password", "/reset-password", "/access-denied", "/session-expired").permitAll()

                // 4. Strict Administrator-only routes
                .requestMatchers("/admin/**", "/accounts/**").hasRole("ADMIN")

                // 5. Strict Faculty Lecturer-only routes
                .requestMatchers("/lecturer/**").hasRole("LECTURER")

                // 6. Student Dashboard route alias (accessible to Student, and Admin/Faculty for student review)
                .requestMatchers("/student/dashboard", "/student/dashboard/**").hasAnyRole("ADMIN", "LECTURER", "STUDENT")

                // 6.1 Strict Student-specific routes
                .requestMatchers("/student/**").hasRole("STUDENT")

                // 7. Student CRUD: Admin manages, Lecturers view roster, Students view own verified profile
                .requestMatchers("/students/new", "/students/*/edit", "/students/*/delete").hasRole("ADMIN")
                .requestMatchers("/students").hasAnyRole("ADMIN", "LECTURER")
                .requestMatchers("/students/*").hasAnyRole("ADMIN", "LECTURER", "STUDENT")

                // 8. Academic Dashboard routes
                .requestMatchers("/dashboard", "/dashboard/**").hasAnyRole("ADMIN", "LECTURER", "STUDENT")

                // 9. Academic Modules
                .requestMatchers("/departments/**", "/lecturers/**", "/courses/**", "/timetable/**",
                                 "/homework/**", "/exams/**", "/study-materials/**", "/attendance/**",
                                 "/grades/**", "/assignments/**", "/announcements/**", "/fees/**",
                                 "/library/**", "/messages/**").authenticated()

                // 10. Profile, Account Preferences and Notifications
                .requestMatchers("/profile/**", "/account/**", "/settings/**", "/change-password/**", "/notifications/**").authenticated()

                // 10. All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(authenticationSuccessHandler)
                .failureHandler(authenticationFailureHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("SUMS_SESSION_ID", "JSESSIONID", "remember-me")
                .permitAll()
            )
            .rememberMe(remember -> remember
                .key(java.util.UUID.randomUUID().toString())
                .tokenValiditySeconds(86400 * 7) // 7 days
                .userDetailsService(userDetailsService)
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(sessionFixation -> sessionFixation.migrateSession())
                .invalidSessionUrl("/login?expired=true")
            )
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedHandler(accessDeniedHandler)
                .authenticationEntryPoint((request, response, authException) -> {
                    String acceptHeader = request.getHeader("Accept");
                    String uri = request.getRequestURI();
                    boolean isApiRequest = (uri != null && (uri.startsWith("/api") || uri.contains("/api/")))
                            || (acceptHeader != null && acceptHeader.contains(MediaType.APPLICATION_JSON_VALUE));

                    if (isApiRequest) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Full authentication is required to access this resource.\"}");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/login");
                    }
                })
            );

        return http.build();
    }
}
