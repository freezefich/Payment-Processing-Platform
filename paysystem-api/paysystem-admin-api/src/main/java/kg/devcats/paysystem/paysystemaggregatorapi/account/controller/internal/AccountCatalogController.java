package kg.devcats.paysystem.paysystemaggregatorapi.account.controller.internal;

import jakarta.validation.Valid;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request.CreateAccountRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request.UpdateAccountRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.AccountResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.account.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountCatalogController {

    private final AccountService accountService;

    public AccountCatalogController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<PagedModel<AccountResponse>> getAllActiveAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<AccountResponse> result = accountService.findAllRemovedAtIsNull(page, size);
        return ResponseEntity.ok(new PagedModel<>(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getById(id));
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long id,
            @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
