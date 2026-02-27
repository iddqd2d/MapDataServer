package com.location.config.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JWTVerifier verifier;
    private final String tokenWord;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.token_word}") String tokenWord
    ) {
        this.verifier = JWT.require(Algorithm.HMAC256(secret)).build();
        this.tokenWord = tokenWord;
    }

    public boolean isValid(String token) {
        try {
            DecodedJWT jwt = verifier.verify(token);
            String consumerName = jwt.getClaim("consumerName").asString();
            String accountPin = jwt.getClaim("accountPin").asString();

            return tokenWord.equals(consumerName + accountPin);
        } catch (JWTVerificationException ex) {
            return false;
        }
    }
}
