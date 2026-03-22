package kg.devcats.paysystem.paysystemadminapi.config;

import kg.devcats.paysystem.paysystemadminapi.config.mail.MailService;
import kg.devcats.paysystem.paysystemadminapi.config.security.payload.JwtResponse;
import kg.devcats.paysystem.paysystemadminapi.config.security.service.JwtHelper;
import kg.devcats.paysystem.paysystemcore.exception.user.InvalidPasswordException;
import kg.devcats.paysystem.paysystemcore.exception.user.UserNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import kg.devcats.paysystem.paysystemcore.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;
    private final MailService mailService;
    private final RedisService redisService;

    private static final String PWD_RESET_PREFIX = "pwd_reset:";


    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Value("${pwd-reset.token-ttl-minutes:30}")
    private long resetTokenTtlMinutes;

    public JwtResponse refresh(String refreshToken) {

        String email = jwtHelper.verifyAndGetSubjectByType(refreshToken, "refresh");

        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) throw new IllegalArgumentException("User disabled");

        return new JwtResponse(
                jwtHelper.issueAccess(user.getEmail()),
                jwtHelper.issueRefresh(user.getEmail()),
                jwtHelper.getAccessTtlMs() / 1000
        );
    }

    @Transactional
    public JwtResponse changePassword(String email,
                                      String oldPassword,
                                      String newPassword) {

        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) throw new IllegalArgumentException("User disabled");

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidPasswordException("Wrong old password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        return new JwtResponse(
                jwtHelper.issueAccess(user.getEmail()),
                jwtHelper.issueRefresh(user.getEmail()),
                jwtHelper.getAccessTtlMs() / 1000
        );
    }

    public void requestPasswordReset(String email) {

        Optional<User> userOpt = userRepository.findByEmailWithRoles(email.trim());
        if (userOpt.isEmpty()) return;

        User user = userOpt.get();
        if (!user.isEnabled()) return;

        String resetToken = UUID.randomUUID().toString();
        redisService.set(PWD_RESET_PREFIX + resetToken, user.getEmail(), resetTokenTtlMinutes, TimeUnit.MINUTES);

        String link = frontendBaseUrl + "/reset-password?token=" + resetToken;
        mailService.sendPasswordResetEmail(user.getEmail(), link);
    }

    @Transactional
    public JwtResponse confirmPasswordReset(String resetToken,
                                            String newPassword) {

        String email = redisService.get(PWD_RESET_PREFIX + resetToken);

        if (email == null) {
            throw new UserNotFoundException("Reset token is invalid or has expired");
        }

        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) throw new IllegalArgumentException("User disabled");

        user.setPassword(passwordEncoder.encode(newPassword));

        redisService.delete(PWD_RESET_PREFIX + resetToken);

        return new JwtResponse(
                jwtHelper.issueAccess(user.getEmail()),
                jwtHelper.issueRefresh(user.getEmail()),
                jwtHelper.getAccessTtlMs() / 1000
        );
    }
}

