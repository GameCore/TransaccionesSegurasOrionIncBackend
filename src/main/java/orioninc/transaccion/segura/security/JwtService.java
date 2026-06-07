package orioninc.transaccion.segura.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.private-key}")
    private String privateKeyStr;

    @Value("${jwt.public-key}")
    private String publicKeyStr;

    private PrivateKey privateKey;
    private PublicKey publicKey;

    /**
     * Inicializa y parsea las llaves RSA una sola vez al levantar la aplicación
     */
    @PostConstruct
    protected void init() throws Exception {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        // Limpiar posibles espacios o remanentes del string e interpretar Base64
        byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyStr.replaceAll("\\s+", ""));
        PKCS8EncodedKeySpec privateSpec = new PKCS8EncodedKeySpec(privateKeyBytes);
        this.privateKey = keyFactory.generatePrivate(privateSpec);

        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyStr.replaceAll("\\s+", ""));
        X509EncodedKeySpec publicSpec = new X509EncodedKeySpec(publicKeyBytes);
        this.publicKey = keyFactory.generatePublic(publicSpec);
    }

    /**
     * Validación del token: Utiliza la LLAVE PÚBLICA para verificar la firma asimétrica
     */
    public boolean esTokenValido(String token) {
        try {
            return !extraerClaim(token, Claims::getExpiration).before(new Date());
        } catch (Exception e) {
            return false; // Firma inválida o token alterado
        }
    }

    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    @SuppressWarnings("unchecked")
    public List<String> extraerRoles(String token) {
        Claims claims = extraerTodosLosClaims(token);
        return claims.get("roles", List.class);
    }

    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosLosClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * El parser ahora se configura obligatoriamente con la LLAVE PÚBLICA
     */
    private Claims extraerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey) // <-- Aquí descifra con RSA usando la llave pública
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Método utilitario (Por si en el futuro necesitas firmar tokens en este mismo backend)
     * Utiliza la LLAVE PRIVADA para realizar la firma digital
     */
    public String generarTokenSimulado(String username, List<String> roles) {
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 86400000)) // 1 día
                .signWith(privateKey, Jwts.SIG.RS256) // <-- Firma asimétrica activa con algoritmo RS256
                .compact();
    }
}