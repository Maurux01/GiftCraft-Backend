package com.giftcraft.giftcraft_api.config;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
class CorsConfigTest {
    @Test
    void mantieneLosOrigenesConocidosAunqueLaVariableEsteMalConfigurada() {
        UrlBasedCorsConfigurationSource fuente = (UrlBasedCorsConfigurationSource)
                new CorsConfig().corsConfigurationSource("https://giftcraft-backend.onrender.com");
        CorsConfiguration configuracion = fuente.getCorsConfiguration(
                new MockHttpServletRequest("OPTIONS", "/api/productos"));
        assertNotNull(configuracion);
        assertEquals(List.of("https://maurux01.github.io", "https://giftcraft-drab.vercel.app",
                        "https://giftcraft-backend.onrender.com"),
                configuracion.getAllowedOrigins());
    }
    @Test
    void normalizaOrigenesConRutaYPuerto() {
        UrlBasedCorsConfigurationSource fuente = (UrlBasedCorsConfigurationSource)
                new CorsConfig().corsConfigurationSource(
                        "https://maurux01.github.io/GiftCraft-frontend/, http://localhost:5173");
        CorsConfiguration configuracion = fuente.getCorsConfiguration(
                new MockHttpServletRequest("OPTIONS", "/api/usuarios/1"));
        assertNotNull(configuracion);
        assertEquals(List.of("https://maurux01.github.io", "https://giftcraft-drab.vercel.app",
                        "http://localhost:5173"),
                configuracion.getAllowedOrigins());
        assertEquals(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"),
                configuracion.getAllowedMethods());
        assertEquals(List.of("Authorization", "Content-Type", "Accept"),
                configuracion.getAllowedHeaders());
    }
}
