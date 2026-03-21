package kg.devcats.paysystem.paysystemadminapi.config;

import kg.devcats.paysystem.paysystemadminapi.config.mail.MailService;
import kg.devcats.paysystem.paysystemadminapi.config.security.payload.JwtResponse;
import kg.devcats.paysystem.paysystemadminapi.config.security.service.JwtHelper;
import kg.devcats.paysystem.paysystemcore.exception.user.InvalidPasswordException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;
    private final MailService mailService;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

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

        var userOpt = userRepository.findByEmailWithRoles(email.trim());
        if (userOpt.isEmpty()) return;

        User user = userOpt.get();
        if (!user.isEnabled()) return;

        String resetToken = jwtHelper.issueReset(user.getEmail());

        String link = frontendBaseUrl + "/reset-password?token=" + resetToken;
        mailService.sendPasswordResetEmail(user.getEmail(), link);
    }

    @Transactional
    public JwtResponse confirmPasswordReset(String resetToken,
                                            String newPassword) {

        String email = jwtHelper.verifyAndGetSubjectByType(resetToken, "pwd_reset");

        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isEnabled()) throw new IllegalArgumentException("User disabled");

        user.setPassword(passwordEncoder.encode(newPassword));

        return new JwtResponse(
                jwtHelper.issueAccess(user.getEmail()),
                jwtHelper.issueRefresh(user.getEmail()),
                jwtHelper.getAccessTtlMs() / 1000
        );
    }
}

