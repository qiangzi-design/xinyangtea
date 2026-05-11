package com.tea.mall.security;

import com.tea.mall.entity.User;
import com.tea.mall.exception.BusinessException;
import com.tea.mall.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {
    private static final long TOKEN_TTL_SECONDS = 60L * 60L * 24L; // 令牌有效期为 24 小时

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, TokenRecord> tokenStore = new ConcurrentHashMap<>();
    private final UserRepository userRepository;

    public TokenService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String issueToken(User user) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenStore.put(token, new TokenRecord(user.getId(), Instant.now().plusSeconds(TOKEN_TTL_SECONDS)));
        return token;
    }

    public User verify(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException("请先登录");
        }
        TokenRecord record = tokenStore.get(token);
        if (record == null || record.expiresAt().isBefore(Instant.now())) {
            tokenStore.remove(token);
            throw new BusinessException("登录已过期，请重新登录");
        }
        return userRepository.findById(record.userId()).orElseThrow(() -> new BusinessException("用户不存在"));
    }

    public void revoke(String token) {
        if (token != null) {
            tokenStore.remove(token);
        }
    }

    private record TokenRecord(Long userId, Instant expiresAt) {
    }
}
