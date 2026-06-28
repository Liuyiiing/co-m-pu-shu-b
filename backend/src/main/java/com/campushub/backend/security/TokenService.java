package com.campushub.backend.security;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.Role;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class TokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String SECRET = "campushub-p4-local-demo-secret";

    public String createAccessToken(Long userId, Role role, long expiresInSeconds) {
        long expiresAt = Instant.now().plusSeconds(expiresInSeconds).getEpochSecond();
        String payload = userId + ":" + role.name() + ":" + expiresAt;
        return base64Url(payload) + "." + sign(payload);
    }

    public AuthenticatedUser parseAccessToken(String token) {
        String[] parts = token == null ? new String[0] : token.split("\\.", 2);
        if (parts.length != 2) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        if (!sign(payload).equals(parts[1])) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String[] fields = payload.split(":", 3);
        if (fields.length != 3) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        try {
            long userId = Long.parseLong(fields[0]);
            Role role = Role.valueOf(fields[1]);
            long expiresAt = Long.parseLong(fields[2]);
            if (Instant.now().getEpochSecond() > expiresAt) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            return new AuthenticatedUser(userId, role);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign token", exception);
        }
    }

    private String base64Url(String payload) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }
}
