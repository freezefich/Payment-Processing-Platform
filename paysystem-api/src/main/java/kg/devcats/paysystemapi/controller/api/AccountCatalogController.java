package kg.devcats.paysystemapi.controller.api;

import kg.devcats.paysystemapi.dto.response.AccountResponse;
import kg.devcats.paysystemapi.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountCatalogController {

    private final AccountService accountService;

    public AccountCatalogController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<AccountResponse> accountsList = accountService.getAllAccounts();
        return ResponseEntity.ok(accountsList);
    }
}
