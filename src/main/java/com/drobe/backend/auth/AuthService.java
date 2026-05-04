package com.drobe.backend.auth;

import com.drobe.backend.auth.dto.AuthResponse;
import com.drobe.backend.auth.dto.UserResponse;
import com.drobe.backend.common.ResourceNotFoundException;
import com.drobe.backend.common.UnauthorizedException;
import com.drobe.backend.config.AppProperties;
import com.drobe.backend.security.JwtService;
import com.drobe.backend.user.User;
import com.drobe.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private final GoogleTokenVerifierService googleTokenVerifierService;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthService(
            GoogleTokenVerifierService googleTokenVerifierService,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            AppProperties appProperties
    ) {
        this.googleTokenVerifierService = googleTokenVerifierService;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @Transactional
    public AuthResponse authenticateWithGoogle(String idToken) {
        String googleSub = googleTokenVerifierService.verifyAndExtractGoogleSub(idToken);
        Instant now = Instant.now();

        User user = userRepository.findByGoogleSub(googleSub)
                .map(existing -> {
                    existing.setUpdatedAt(now);
                    existing.setLastLoginAt(now);
                    return existing;
                })
                .orElseGet(() -> new User(googleSub, now, now, now));

        User savedUser = userRepository.save(user);
        return issueTokens(savedUser);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenValue) {
        String tokenHash = hashToken(refreshTokenValue);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));

        if (refreshToken.getRevokedAt() != null || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        refreshToken.setRevokedAt(Instant.now());
        User user = refreshToken.getUser();
        user.setUpdatedAt(Instant.now());

        return issueTokens(user);
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        String tokenHash = hashToken(refreshTokenValue);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.setRevokedAt(Instant.now());
            refreshTokenRepository.save(token);
        });
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new UserResponse(user.getId());
    }

    private AuthResponse issueTokens(User user) {
        Instant now = Instant.now();

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshTokenValue = jwtService.generateRefreshTokenValue();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(refreshTokenValue));
        refreshToken.setCreatedAt(now);
        refreshToken.setExpiresAt(now.plus(appProperties.getAuth().getJwt().getRefreshTokenTtl()));
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenValue, new UserResponse(user.getId()));
    }

    private String hashToken(String tokenValue) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hash = messageDigest.digest(tokenValue.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable");
        }
    }
}
