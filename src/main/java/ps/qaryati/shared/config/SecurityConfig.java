package ps.qaryati.shared.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectProvider<JwtDecoder> decoders)
            throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/villages/*/population/*/verification")
                            .hasRole("REVIEWER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/villages/**", "/api/v1/sources/*").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/villages/**").hasRole("REVIEWER")
                        .requestMatchers("/api/v1/villages/**", "/api/v1/sources")
                            .hasAnyRole("EDITOR", "REVIEWER")
                        .requestMatchers("/api/v1/audit/**", "/actuator/**").hasRole("REVIEWER")
                        .anyRequest().denyAll());

        JwtDecoder decoder = decoders.getIfAvailable();
        if (decoder == null) {
            http.exceptionHandling(errors -> errors.authenticationEntryPoint(
                    (request, response, exception) -> response.setStatus(401)));
        } else {
            var roles = new JwtGrantedAuthoritiesConverter();
            roles.setAuthoritiesClaimName("roles");
            roles.setAuthorityPrefix("ROLE_");
            var converter = new JwtAuthenticationConverter();
            converter.setJwtGrantedAuthoritiesConverter(roles);
            http.oauth2ResourceServer(server -> server.jwt(jwt -> jwt
                    .decoder(decoder).jwtAuthenticationConverter(converter)));
        }
        return http.build();
    }
}
