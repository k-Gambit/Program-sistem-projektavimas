package lt.fitplan.saas;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    UserDetailsService users(
            @Value("${fitplan.password.a-admin}") String adminA,
            @Value("${fitplan.password.a-user}") String userA,
            @Value("${fitplan.password.b-admin}") String adminB,
            @Value("${fitplan.password.b-user}") String userB) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return new InMemoryUserDetailsManager(
                User.withUsername("adminA").password(encoder.encode(requirePassword(adminA))).roles("ADMIN", "A").build(),
                User.withUsername("userA").password(encoder.encode(requirePassword(userA))).roles("USER", "A").build(),
                User.withUsername("adminB").password(encoder.encode(requirePassword(adminB))).roles("ADMIN", "B").build(),
                User.withUsername("userB").password(encoder.encode(requirePassword(userB))).roles("USER", "B").build());
    }

    private String requirePassword(String password) {
        if (password.length() < 8 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Demonstracinės paskyros slaptažodis turi būti bent 8 simbolių ir neviršyti 72 UTF-8 baitų");
        }
        return password;
    }

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(AbstractHttpConfigurer::disable)
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ping").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/settings").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasAnyRole("ADMIN", "USER")
                        .anyRequest().denyAll())
                .build();
    }

    // Organizacija nustatoma iš autentifikuotos paskyros, ne iš URL ar JSON.
    static String clientId(Authentication authentication) {
        boolean a = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_A"));
        boolean b = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_B"));
        if (a == b) throw new org.springframework.security.access.AccessDeniedException("Nežinoma organizacija");
        return a ? "A" : "B";
    }
}
