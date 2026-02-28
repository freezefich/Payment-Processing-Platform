package kg.devcats.paysystem.paysystemaggregatorapi.account.controller.external;

import jakarta.validation.Valid;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request.ValidateAccountRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.ValidateAccountResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.account.service.AccountValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
