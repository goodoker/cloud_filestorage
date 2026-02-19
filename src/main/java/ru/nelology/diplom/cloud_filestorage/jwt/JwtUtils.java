package ru.nelology.diplom.cloud_filestorage.jwt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.nelology.diplom.cloud_filestorage.model.Authority;
import ru.nelology.diplom.cloud_filestorage.model.User;

import java.util.Date;
import java.util.List;


@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${jwt.secret}")
    private byte[] secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Claims extractAllClaims(String token) throws Exception {
        JwtParserBuilder parserBuilder = Jwts
                .parserBuilder()
                .requireIssuer("cloud_filestorage")
                .setSigningKey(secret);
        Jws<Claims> jws = parserBuilder.build().parseClaimsJws(token);
        return jws.getBody();
    }

    public String extractUsername(String token) throws Exception {
        return extractAllClaims(token).getSubject();
    }

    public List<String> extractAuthorities(String token) throws Exception {
        return (List<String>) extractAllClaims(token).get("authorities");
    }

    public String generateToken(User user) {

        List<String> stringAuthorityList = user.getAuthorityList()
                .stream()
                .map(Authority::getName)
                .toList();
        logger.info("Token for user {} with authorities {} created", user.getUsername(), stringAuthorityList);

        return Jwts.builder()
                .setIssuer("cloud_filestorage")
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .claim("authorities", stringAuthorityList)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    public boolean isTokenValid(String token) {
        try {
            String username = extractUsername(token);
            logger.info("User {} presented a valid token", username);
            return true;
        } catch (ExpiredJwtException expEx) {
            logger.error("Token expired", expEx);
            return false;
        } catch (UnsupportedJwtException unsEx) {
            logger.error("Unsupported jwt", unsEx);
            return false;
        } catch (MalformedJwtException mjEx) {
            logger.error("Malformed jwt", mjEx);
            return false;
        } catch (SignatureException sEx) {
            logger.error("Invalid signature", sEx);
            return false;
        } catch (Exception e) {
            logger.error("invalid token", e);
            return false;
        }
    }
}