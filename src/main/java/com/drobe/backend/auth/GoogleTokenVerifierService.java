package com.drobe.backend.auth;

import com.drobe.backend.common.UnauthorizedException;
import com.drobe.backend.config.AppProperties;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
public class GoogleTokenVerifierService {
    private final GoogleIdTokenVerifier verifier;
    private final List<String> audiences;

    public GoogleTokenVerifierService(AppProperties appProperties) {
        this.audiences = appProperties.getAuth().getGoogleClientIds().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .toList();

        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(audiences)
                .build();
    }

    public String verifyAndExtractGoogleSub(String idToken) {
        if (audiences.isEmpty()) {
            throw new UnauthorizedException("Google client IDs are not configured");
        }
        try {
            GoogleIdToken googleIdToken = verifier.verify(idToken);
            if (googleIdToken == null) {
                throw new UnauthorizedException("Invalid Google ID token");
            }
            return googleIdToken.getPayload().getSubject();
        } catch (GeneralSecurityException | IOException ex) {
            throw new UnauthorizedException("Unable to verify Google ID token");
        }
    }
}
