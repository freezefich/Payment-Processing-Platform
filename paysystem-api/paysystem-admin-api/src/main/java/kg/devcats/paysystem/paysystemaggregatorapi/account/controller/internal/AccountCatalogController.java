package kg.devcats.paysystem.paysystemaggregatorapi.account.controller.internal;

import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.AccountResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.account.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
