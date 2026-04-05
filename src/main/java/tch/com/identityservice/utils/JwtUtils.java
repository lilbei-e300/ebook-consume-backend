package tch.com.identityservice.utils;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtUtils {

    @Value("${jwt.signerKey}")
    private String signerKey;

    @Value("${jwt.expiration}")
    private long expiration;

    public long getExpiration() {
        return expiration;
    }


    public String generateToken(String username) {
        try {
            // Khởi tạo header với thuật toán HS512
            JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

            // Tạo claims
            JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                    .subject(username)
                    .issuer("tch.com")
                    .issueTime(new Date())
                    .expirationTime(new Date(Instant.now().plusMillis(expiration).toEpochMilli()))
                    .build();

            // Payload từ claims
            Payload payload = new Payload(jwtClaimsSet.toJSONObject());

            // Tạo JWS object
            JWSObject jwsObject = new JWSObject(jwsHeader, payload);

            // Ký token với secret key
            MACSigner signer = new MACSigner(signerKey.getBytes());
            jwsObject.sign(signer);

            // Trả về token dạng string
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to generate token", e);
        }
    }

    public boolean validateToken(String token) {
        try {
            JWSVerifier jwsVerifier = new MACVerifier(signerKey.getBytes());
            SignedJWT signedJWT = SignedJWT.parse(token);
            Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();

            return signedJWT.verify(jwsVerifier) && expiryTime.after(new Date());
        } catch (JOSEException | ParseException e) {
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet().getSubject();
        } catch (ParseException e) {
            return null;
        }
    }

    public LocalDateTime getExpiryDateFromToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            Date expiryDate = signedJWT.getJWTClaimsSet().getExpirationTime();
            return LocalDateTime.ofInstant(expiryDate.toInstant(), ZoneId.systemDefault());
        } catch (ParseException e) {
            throw new RuntimeException("Failed to extract expiry date from token", e);
        }
    }
}