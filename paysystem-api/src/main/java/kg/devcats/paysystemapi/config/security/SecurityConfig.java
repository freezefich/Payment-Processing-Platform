package kg.devcats.paysystemapi.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.devcats.paysystemapi.config.security.filter.CustomAuthenticationFilter;
import kg.devcats.paysystemapi.config.security.filter.CustomAuthorizationFilter;
import kg.devcats.paysystemapi.config.security.filter.CustomRefreshFilter;
import kg.devcats.paysystemapi.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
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
                                        ObjectMapper objectMapper) throws Exception {

        CustomAuthenticationFilter authFilter =
                new CustomAuthenticationFilter(authenticationManager, secret, accessTtlMs, refreshTtlMs);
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
                                "/api/public/**"
                        ).permitAll()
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


    @Bean("clientAuthenticationManager")
    public AuthenticationManager clientAuthenticationManager(
            @Qualifier("clientUserDetailsService") UserDetailsService clientUserDetailsService,
            PasswordEncoder encoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(clientUserDetailsService);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
