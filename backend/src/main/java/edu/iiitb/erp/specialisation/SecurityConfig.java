package edu.iiitb.erp.specialisation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.web.SecurityFilterChain;
import java.util.*;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http, OAuth2UserService<OidcUserRequest, OidcUser> googleUserService) throws Exception {
        http.cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/h2-console/**", "/api/session").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers("/api/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(user -> user.oidcUserService(googleUserService))
                .defaultSuccessUrl("http://localhost:5173", true))
            .logout(logout -> logout.logoutRequestMatcher(new org.springframework.security.web.util.matcher.AntPathRequestMatcher("/logout", "GET")).logoutSuccessUrl("http://localhost:5173/?logged_out"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
    org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        var config = new org.springframework.web.cors.CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        config.setAllowCredentials(true);
        var source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> googleUserService() {
        var delegate = new OidcUserService();
        var admins = Arrays.stream(System.getenv().getOrDefault("ADMIN_EMAILS", "").split(","))
            .map(String::trim).filter(s -> !s.isEmpty()).map(String::toLowerCase).collect(java.util.stream.Collectors.toSet());
        return request -> {
            OidcUser user = delegate.loadUser(request);
            String email = Optional.ofNullable(user.getEmail()).orElse("").toLowerCase();
            String role = admins.contains(email) ? "ROLE_ADMIN" : "ROLE_USER";
            var authorities = new ArrayList<org.springframework.security.core.GrantedAuthority>(user.getAuthorities());
            authorities.add(new SimpleGrantedAuthority(role));
            return new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(authorities, user.getIdToken(), user.getUserInfo());
        };
    }
}
