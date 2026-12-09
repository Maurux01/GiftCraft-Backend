package com.giftcraft.giftcraft_api.config;
import java.net.URI;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
@Configuration
public class CorsConfig {
    /**
     * Orígenes publicados del frontend. Siempre se permiten para que la API
     * siga funcionando aunque CORS_ORIGENES esté vacío o mal configurado.
     */
    static final List<String> ORIGENES_CONOCIDOS = List.of(
            "https://maurux01.github.io",
            "https://giftcraft-drab.vercel.app");
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.origenes:}") String origenes) {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(Stream.concat(
                        ORIGENES_CONOCIDOS.stream(),
                        Stream.of(origenes.split(",")))
                .map(String::trim)
                .filter(origen -> !origen.isEmpty())
                .map(CorsConfig::normalizarOrigen)
                .distinct()
                .toList());
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuracion.setExposedHeaders(List.of("Location"));
        configuracion.setAllowCredentials(false);
        configuracion.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }
    private static String normalizarOrigen(String origen) {
        try {
            URI uri = URI.create(origen);
            if (uri.getScheme() == null || uri.getHost() == null) {
                return origen;
            }
            return uri.getPort() == -1
                    ? uri.getScheme() + "://" + uri.getHost()
                    : uri.getScheme() + "://" + uri.getHost() + ":" + uri.getPort();
        } catch (IllegalArgumentException error) {
            return origen;
        }
    }
}
