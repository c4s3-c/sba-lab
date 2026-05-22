package com.company.publicapi.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    private String secret;
    private long expirationMs;
    private String issuer;

    public String getSecret() { return secret; }
    public long getExpirationMs() { return expirationMs; }
    public String getIssuer() { return issuer; }

    public void setSecret(String secret) { this.secret = secret; }
    public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    public void setIssuer(String issuer) { this.issuer = issuer; }
}