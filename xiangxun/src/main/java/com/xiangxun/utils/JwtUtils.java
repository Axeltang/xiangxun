package com.xiangxun.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成JWT Token
     *
     * @param claims 声明
     * @return JWT Token
     */
    public String generateToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expiration);

        Algorithm algorithm = Algorithm.HMAC256(secret);
        JWTCreator.Builder builder = JWT.create()
                .withIssuedAt(now)
                .withExpiresAt(expireDate);

        // 添加自定义声明
        for (Map.Entry<String, Object> entry : claims.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) {
                builder.withClaim(entry.getKey(), (String) value);
            } else if (value instanceof Long) {
                builder.withClaim(entry.getKey(), (Long) value);
            } else if (value instanceof Integer) {
                builder.withClaim(entry.getKey(), (Integer) value);
            } else if (value instanceof Boolean) {
                builder.withClaim(entry.getKey(), (Boolean) value);
            } else if (value instanceof Date) {
                builder.withClaim(entry.getKey(), (Date) value);
            } else {
                // 其他类型转换为字符串
                builder.withClaim(entry.getKey(), value.toString());
            }
        }

        return builder.sign(algorithm);
    }

    /**
     * 生成JWT Token（重载方法）
     *
     * @param userId 用户ID
     * @return JWT Token
     */
    public String generateToken(Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId); // 直接存储Long类型的userId，不转换为字符串
        return generateToken(claims);
    }

    /**
     * 解析JWT Token
     *
     * @param token JWT Token
     * @return 解码后的JWT
     */
    public DecodedJWT parseToken(String token) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.require(algorithm)
                .build()
                .verify(token);
    }

    /**
     * 从Token中获取用户ID
     *
     * @param token JWT Token
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        DecodedJWT jwt = parseToken(token);
        return jwt.getClaim("sub").asLong(); // 直接获取Long类型的userId
    }

    /**
     * 验证Token是否过期
     *
     * @param token JWT Token
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        DecodedJWT jwt = parseToken(token);
        return jwt.getExpiresAt().before(new Date());
    }

    /**
     * 刷新Token
     *
     * @param token 旧Token
     * @return 新Token
     */
    public String refreshToken(String token) {
        DecodedJWT jwt = parseToken(token);
        // 创建新的claims，复制旧的claims内容
        Map<String, Object> newClaims = new HashMap<>();
        jwt.getClaims().forEach((key, value) -> {
            if (!key.equals("iat") && !key.equals("exp")) {
                // 保留原有的数据类型
                if (key.equals("sub")) {
                    // userId字段保持Long类型
                    newClaims.put(key, value.asLong());
                } else if (value.asString() != null && value.asString().matches("\\d+")) {
                    // 尝试将数字字符串转换为Long类型
                    try {
                        newClaims.put(key, Long.parseLong(value.asString()));
                    } catch (NumberFormatException e) {
                        // 转换失败则保持字符串类型
                        newClaims.put(key, value.asString());
                    }
                } else {
                    // 其他类型保持原有类型
                    newClaims.put(key, value.asString());
                }
            }
        });
        return generateToken(newClaims);
    }

    /**
     * 从HttpServletRequest中获取Token
     *
     * @param request HTTP请求
     * @return Token
     */
    public String getTokenFromRequest(HttpServletRequest request) {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return token;
    }
    
    /**
     * 从HttpServletRequest中获取用户ID
     *
     * @param request HTTP请求
     * @return 用户ID
     */
    public Long getUserIdFromRequest(HttpServletRequest request) {
        // 从请求头获取token
        String token = getTokenFromRequest(request);
        return getUserIdFromToken(token);
    }

}