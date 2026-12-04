package com.giftcraft.giftcraft_api.service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import com.giftcraft.giftcraft_api.model.Usuario;
@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final long minutos;
    public TokenService(JwtEncoder encoder, @Value("${jwt.minutos}") long minutos) {
        if (minutos <= 0) {
            throw new IllegalArgumentException("jwt.minutos debe ser mayor que cero.");
        }
        this.encoder = encoder;
        this.minutos = minutos;
    }
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getId().toString())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();
    }
}