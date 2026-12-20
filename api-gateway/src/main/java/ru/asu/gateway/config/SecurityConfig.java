package ru.asu.gateway.config;
import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.security.config.Customizer;import org.springframework.security.config.web.server.ServerHttpSecurity;import org.springframework.security.web.server.SecurityWebFilterChain;
@Configuration public class SecurityConfig {
 @Bean SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http){return http.csrf(ServerHttpSecurity.CsrfSpec::disable).authorizeExchange(ex->ex.pathMatchers("/actuator/health","/actuator/info").permitAll().anyExchange().authenticated()).oauth2ResourceServer(oauth->oauth.jwt(Customizer.withDefaults())).build();}
}
