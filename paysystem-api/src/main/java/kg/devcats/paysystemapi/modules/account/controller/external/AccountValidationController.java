package kg.devcats.paysystemapi.modules.account.controller.external;

import jakarta.validation.Valid;
import kg.devcats.paysystemapi.modules.account.dto.request.ValidateAccountRequest;
import kg.devcats.paysystemapi.modules.account.dto.response.ValidateAccountResponse;
import kg.devcats.paysystemapi.modules.account.service.AccountValidationService;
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
