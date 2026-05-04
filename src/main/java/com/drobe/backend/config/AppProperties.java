package com.drobe.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String uploadDir = "uploads";
    private String baseUrl = "http://localhost:8080";
    private final Auth auth = new Auth();
    private final Media media = new Media();

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Auth getAuth() {
        return auth;
    }

    public Media getMedia() {
        return media;
    }

    public static class Auth {
        private List<String> googleClientIds = new ArrayList<>();
        private final Jwt jwt = new Jwt();

        public List<String> getGoogleClientIds() {
            return googleClientIds;
        }

        public void setGoogleClientIds(List<String> googleClientIds) {
            this.googleClientIds = googleClientIds;
        }

        public Jwt getJwt() {
            return jwt;
        }
    }

    public static class Jwt {
        private String secret;
        private Duration accessTokenTtl = Duration.ofMinutes(15);
        private Duration refreshTokenTtl = Duration.ofDays(30);

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public Duration getAccessTokenTtl() {
            return accessTokenTtl;
        }

        public void setAccessTokenTtl(Duration accessTokenTtl) {
            this.accessTokenTtl = accessTokenTtl;
        }

        public Duration getRefreshTokenTtl() {
            return refreshTokenTtl;
        }

        public void setRefreshTokenTtl(Duration refreshTokenTtl) {
            this.refreshTokenTtl = refreshTokenTtl;
        }
    }

    public static class Media {
        private final Cloudinary cloudinary = new Cloudinary();

        public Cloudinary getCloudinary() {
            return cloudinary;
        }
    }

    public static class Cloudinary {
        private boolean enabled;
        private String cloudName;
        private String apiKey;
        private String apiSecret;
        private String folder = "drobe-dev";
        private int pollAttempts = 8;
        private Duration pollDelay = Duration.ofSeconds(2);

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getCloudName() {
            return cloudName;
        }

        public void setCloudName(String cloudName) {
            this.cloudName = cloudName;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getApiSecret() {
            return apiSecret;
        }

        public void setApiSecret(String apiSecret) {
            this.apiSecret = apiSecret;
        }

        public String getFolder() {
            return folder;
        }

        public void setFolder(String folder) {
            this.folder = folder;
        }

        public int getPollAttempts() {
            return pollAttempts;
        }

        public void setPollAttempts(int pollAttempts) {
            this.pollAttempts = pollAttempts;
        }

        public Duration getPollDelay() {
            return pollDelay;
        }

        public void setPollDelay(Duration pollDelay) {
            this.pollDelay = pollDelay;
        }
    }
}
