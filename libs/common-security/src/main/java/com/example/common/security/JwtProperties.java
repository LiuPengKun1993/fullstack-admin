package com.example.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置，对应 application.yml 中的 app.jwt。
 */
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /**
     * HMAC 签名密钥，至少 32 字节。生产环境应通过环境变量 APP_JWT_SECRET 注入。
     */
    private String secret;

    /**
     * Token 有效期（秒），默认 2 小时。
     */
    private long expirationSeconds = 7200;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public void setExpirationSeconds(long expirationSeconds) {
        this.expirationSeconds = expirationSeconds;
    }
}
