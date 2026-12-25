package com.restovision.security;

import com.restovision.api.Dtos.LoginResponse;
import com.restovision.domain.AppUser;
import com.restovision.repo.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 12;
    /** Au-delà, bcrypt ignore la fin du mot de passe. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder encoder;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtEncoder encoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(String email, String password) {
        AppUser user = authenticate(email, password);
        if (user.isMustChangePassword()) {
            // Aucun jeton : un mot de passe provisoire, qui a circulé par téléphone ou par e-mail, n'ouvre rien.
            return response(user, null);
        }
        return response(user, token(user));
    }

    /** Remplace le mot de passe et ouvre la session. */
    @Transactional
    public LoginResponse changePassword(String email, String currentPassword, String newPassword) {
        AppUser user = authenticate(email, currentPassword);
        if (newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le mot de passe doit faire au moins " + MIN_PASSWORD_LENGTH + " caractères.");
        }
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce mot de passe est trop long.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez un mot de passe différent de l'actuel.");
        }
        user.setChosenPassword(passwordEncoder.encode(newPassword));
        return response(user, token(user));
    }

    private AppUser authenticate(String email, String password) {
        return users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect"));
    }

    private static LoginResponse response(AppUser user, String token) {
        return new LoginResponse(token, user.getRestaurant().getCode(), user.getRestaurant().getName(),
                user.getRole().name(), user.isMustChangePassword());
    }

    private String token(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plus(12, ChronoUnit.HOURS))
                .claim("restaurant", user.getRestaurant().getCode())
                .claim("role", user.getRole().name())
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
