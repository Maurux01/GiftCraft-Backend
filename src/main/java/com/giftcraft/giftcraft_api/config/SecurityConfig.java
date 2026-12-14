package com.giftcraft.giftcraft_api.config;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import org.springframework.security.oauth2.server.resource.web
        .BearerTokenAuthenticationEntryPoint;

import org.springframework.security.oauth2.server.resource.web.access
        .BearerTokenAccessDeniedHandler;

@Configuration
public class SecurityConfig {
    private final SecretKey llave;

    public SecurityConfig(@Value("${jwt.secreto}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("jwt.secreto requiere al menos 32 bytes.");
        }
        this.llave = new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http,
                                       JwtAuthenticationConverter conversor) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/js/catalogo.js").permitAll()
                        .requestMatchers(HttpMethod.POST, "/registro", "/api/usuarios",
                                "/login", "/api/usuarios/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos",
                                "/api/productos/{id}", "/api/productos/{id}/imagen").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pedidos", "/api/pedidos/{id}")
                        .authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/pedidos").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/pedidos/{id}/envio").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/pedidos/{id}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios", "/api/usuarios/{id}")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/{id}")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/{id}")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/swagger-custom/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .anyRequest().denyAll())
                        .exceptionHandling(errores -> errores
                                .authenticationEntryPoint(errorAutenticacion())
                                .accessDeniedHandler(errorAutorizacion())
                        )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(errorAutenticacion())
                        .accessDeniedHandler(errorAutorizacion())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversor))
                );
        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter conversorJwt() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(llave).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return NimbusJwtEncoder.withSecretKey(llave).build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /* Errores de autenticacion */
    @Bean
    public AuthenticationEntryPoint errorAutenticacion() {

        return (request, response, error) -> {

            new BearerTokenAuthenticationEntryPoint()
                    .commence(request, response, error);

            response.sendError(response.getStatus());
        };
    }

    /* Errores de autorizacion */
    @Bean
    public AccessDeniedHandler errorAutorizacion() {

        return (request, response, error) -> {

            new BearerTokenAccessDeniedHandler()
                    .handle(request, response, error);

            response.sendError(response.getStatus());
        };
    }
}