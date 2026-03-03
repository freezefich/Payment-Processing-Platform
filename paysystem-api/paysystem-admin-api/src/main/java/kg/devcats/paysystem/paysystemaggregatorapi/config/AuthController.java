package kg.devcats.paysystem.paysystemaggregatorapi.config;

import kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload.JwtResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload.RefreshRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload.ChangePasswordRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload.PasswordResetRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload.PasswordResetConfirmRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/refresh")
    public JwtResponse refresh(@RequestBody RefreshRequest req) {
        return authService.refresh(req.getRefreshToken());
    }

    @PostMapping("/password/change")
    public JwtResponse change(Authentication auth,
                              @RequestBody ChangePasswordRequest req) {
        return authService.changePassword(auth.getName(),
                req.getOldPassword(),
                req.getNewPassword());
    }

    @PostMapping("/password/reset/request")
    public void resetRequest(@RequestBody PasswordResetRequest req) {
        authService.requestPasswordReset(req.getEmail());
    }

    @PostMapping("/password/reset/confirm")
    public JwtResponse resetConfirm(@RequestBody PasswordResetConfirmRequest req) {
        return authService.confirmPasswordReset(req.getToken(), req.getNewPassword());
    }
}

