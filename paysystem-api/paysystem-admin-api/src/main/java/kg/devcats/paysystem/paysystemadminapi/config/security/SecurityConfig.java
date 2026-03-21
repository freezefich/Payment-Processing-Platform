package kg.devcats.paysystem.paysystemadminapi.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.devcats.paysystem.paysystemadminapi.config.security.filter.CustomAuthenticationFilter;
import kg.devcats.paysystem.paysystemadminapi.config.security.filter.CustomAuthorizationFilter;
import kg.devcats.paysystem.paysystemadminapi.config.security.filter.CustomRefreshFilter;
import kg.devcats.paysystem.paysystemadminapi.user.service.UserLoginTracker;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import kg.devcats.paysystem.paysystemcore.service.LoginBruteforceLimiter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-ttl}")
    private long accessTtlMs;

    @Value("${jwt.refresh-ttl}")
    private long refreshTtlMs;


    @Bean
    @Order(2)
    public SecurityFilterChain jwtChain(HttpSecurity http,
                                        @Qualifier("jwtAuthenticationManager") AuthenticationManager authenticationManager,
                                        UserRepository userRepository,
                                        ObjectMapper objectMapper,
                                        LoginBruteforceLimiter loginLimiter,
                                        UserLoginTracker userLoginTracker) {

        CustomAuthenticationFilter authFilter =
                new CustomAuthenticationFilter(authenticationManager, secret, accessTtlMs, refreshTtlMs, loginLimiter, userLoginTracker);
        authFilter.setFilterProcessesUrl("/api/auth/login");

        CustomRefreshFilter refreshFilter =
                new CustomRefreshFilter(userRepository, secret, accessTtlMs, refreshTtlMs, objectMapper);


        CustomAuthorizationFilter authorizationFilter = new CustomAuthorizationFilter(secret);

        http
                .cors(cors -> {})
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        "/api/auth/password/reset/**",
                        "/actuator/prometheus",
                        "/actuator/health",
                        "/api/public/**"
                    ).permitAll()

                    .requestMatchers(HttpMethod.GET,
                        "/api/clients/**",
                        "/api/services/**",
                        "/api/accounts/**",
                            "/api/dashboard/**",
                            "/actuator/**"
                    ).hasAnyRole("ADMIN", "MANAGER")

                    .requestMatchers(HttpMethod.POST,
                        "/api/clients/**",
                        "/api/services/**",
                        "/api/accounts/**"
                    ).hasRole("ADMIN")

                    .requestMatchers(HttpMethod.PUT,
                        "/api/clients/**",
                        "/api/services/**",
                        "/api/accounts/**"
                    ).hasRole("ADMIN")

                    .requestMatchers(HttpMethod.DELETE,
                        "/api/clients/**",
                        "/api/services/**",
                        "/api/accounts/**"
                    ).hasRole("ADMIN")

                    .requestMatchers("/api/admin/payments/**")
                    .hasAnyRole("ADMIN", "MANAGER", "INCIDENT_MANAGER")
                    .requestMatchers("/api/admin/users/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
                );

        http.addFilter(authFilter);
        http.addFilterBefore(refreshFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(authorizationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }



    @Bean("jwtAuthenticationManager")
    @Primary
    public AuthenticationManager jwtAuthenticationManager(
            @Qualifier("customUserDetailsService") UserDetailsService uds,
            PasswordEncoder encoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

}
















