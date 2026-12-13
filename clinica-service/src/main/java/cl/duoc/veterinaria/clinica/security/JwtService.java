package cl.duoc.veterinaria.clinica.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;


@Service
public class JwtService {

    private final SecretKey llave;
    private final String emisor;
    private final String destinatario;

    public JwtService(@Value("${app.jwt.secreto}") String secreto,
                      @Value("${app.jwt.emisor}") String emisor,
                      @Value("${app.jwt.destinatario}") String destinatario) {
        this.llave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.emisor = emisor;
        this.destinatario = destinatario;
    }

    
    public Claims leer(String token) {
        Jws<Claims> firmado = Jwts.parser()
                .verifyWith(llave)
                .requireIssuer(emisor)
                .requireAudience(destinatario)
                .build()
                .parseSignedClaims(token);
        if (!Jwts.SIG.HS256.getId().equals(firmado.getHeader().getAlgorithm())) {
            throw new UnsupportedJwtException("Algoritmo no permitido");
        }
        return firmado.getPayload();
    }
}
