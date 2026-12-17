package tn.isims.location.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

/** Utilitaires de jetons : génération / validation des jetons d'accès (courte durée) et de rafraîchissement. */
@Service
public class JwtService {
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final SecretKey key;
    @Getter
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
                      @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(UserPrincipal user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", TYPE_ACCESS);
        claims.put("uid", user.getId());
        claims.put("roles", new ArrayList<>(user.getRoles()));
        if (user.getClientId() != null) claims.put("clientId", user.getClientId());
        if (user.getAgenceId() != null) claims.put("agenceId", user.getAgenceId());
        return build(user.getUsername(), claims, accessExpirationMs);
    }

    public String generateRefreshToken(UserPrincipal user) {
        return build(user.getUsername(), Map.of("type", TYPE_REFRESH, "uid", user.getId()), refreshExpirationMs);
    }

    private String build(String subject, Map<String, Object> claims, long validityMs) {
        Date now = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(subject)
                .claims(claims)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + validityMs))
                .signWith(key)
                .compact();
    }

    /** @throws JwtException si le jeton est invalide, expiré ou falsifié */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    /** Reconstruit le principal à partir des claims : aucune requête en base (API sans état). */
    @SuppressWarnings("unchecked")
    public UserPrincipal toPrincipal(Claims claims) {
        List<String> roles = claims.get("roles", List.class);
        return new UserPrincipal(toLong(claims.get("uid")), claims.getSubject(), "", true,
                new HashSet<>(roles == null ? List.of() : roles),
                toLong(claims.get("clientId")), toLong(claims.get("agenceId")));
    }

    private static Long toLong(Object o) {
        return o == null ? null : ((Number) o).longValue();
    }
}
