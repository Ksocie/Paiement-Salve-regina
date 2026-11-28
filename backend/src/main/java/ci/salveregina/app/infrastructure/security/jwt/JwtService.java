package ci.salveregina.app.infrastructure.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    // Clé secrète par défaut de 256 bits (32 octets minimum) pour HMAC-SHA256
    private static final String DEFAULT_SECRET = "SalveReginaSecretKey2026ChoraleParoisseSaintJeanAbidjanSecureTokenKey";

    private final SecretKey cleSignee;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret:" + DEFAULT_SECRET + "}") String secret,
            @Value("${app.jwt.expiration-ms:604800000}") long expirationMs // 7 jours par défaut
    ) {
        String cleanSecret = (secret == null || secret.length() < 32) ? DEFAULT_SECRET : secret;
        this.cleSignee = Keys.hmacShaKeyFor(cleanSecret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Génère un jeton JWT contenant l'identifiant, le nom et le rôle.
     */
    public String genererToken(String identifiant, String nom, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("nom", nom);
        claims.put("role", role);

        Date maintenant = new Date();
        Date expiration = new Date(maintenant.getTime() + expirationMs);

        return Jwts.builder()
                .claims(claims)
                .subject(identifiant)
                .issuedAt(maintenant)
                .expiration(expiration)
                .signWith(cleSignee)
                .compact();
    }

    /**
     * Valide un jeton JWT.
     */
    public boolean validerToken(String token) {
        try {
            Claims claims = extraireTousLesClaims(token);
            return claims != null && !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Jeton JWT invalide ou expiré: {}", e.getMessage());
            return false;
        }
    }

    public String extraireIdentifiant(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    public String extraireNom(String token) {
        Claims claims = extraireTousLesClaims(token);
        return claims != null ? claims.get("nom", String.class) : null;
    }

    public String extraireRole(String token) {
        Claims claims = extraireTousLesClaims(token);
        return claims != null ? claims.get("role", String.class) : null;
    }

    public <T> T extraireClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraireTousLesClaims(token);
        return claims != null ? claimsResolver.apply(claims) : null;
    }

    private Claims extraireTousLesClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(cleSignee)
                    .build()
                    .parseSignedClaims(token.trim())
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }
}
