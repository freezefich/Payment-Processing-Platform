package kg.devcats.paysystem.paysystemaggregatorapi.controller;

import jakarta.validation.Valid;
import kg.devcats.paysystem.paysystemaggregatorapi.payload.request.ValidateAccountRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.payload.response.ValidateAccountResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.AccountValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountValidationController {

    private final AccountValidationService accountValidationService;

    public AccountValidationController(AccountValidationService accountValidationService) {
        this.accountValidationService = accountValidationService;
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidateAccountResponse> validateAccount(
        @Valid @RequestBody ValidateAccountRequest request) {
        ValidateAccountResponse response = accountValidationService.validate(request);
        return ResponseEntity.ok(response);
    }
}
