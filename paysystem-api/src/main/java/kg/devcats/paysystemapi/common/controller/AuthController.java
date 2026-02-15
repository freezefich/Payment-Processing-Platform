package kg.devcats.paysystemapi.common.controller;

import kg.devcats.paysystemapi.common.service.AuthService;
import kg.devcats.paysystemapi.config.security.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

