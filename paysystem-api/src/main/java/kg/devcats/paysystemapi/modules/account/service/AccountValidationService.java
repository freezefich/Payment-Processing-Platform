package kg.devcats.paysystemapi.modules.account.service;

import kg.devcats.paysystemapi.modules.account.dto.request.ValidateAccountRequest;
import kg.devcats.paysystemapi.modules.account.dto.response.ValidateAccountResponse;
import kg.devcats.paysystemapi.persistence.entity.Account;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountValidationService {

    private final AccountRepository accountRepo;

    public AccountValidationService(AccountRepository accountRepo) {
        this.accountRepo = accountRepo;
    }

    public ValidateAccountResponse validate(ValidateAccountRequest req) {

        Optional<Account> accountOpt = accountRepo
                .findByService_IdAndRequisiteAndRemovedAtIsNull(req.getServiceId(), req.getRequisite());

        if (accountOpt.isEmpty()) {
            return ValidateAccountResponse.builder()
                    .exists(false)
                    .requisite(req.getRequisite())
                    .message("Реквизит не найден")
                    .build();
        }

        Account account = accountOpt.get();

        return ValidateAccountResponse.builder()
                .exists(true)
                .requisite(account.getRequisite())
                .fullName(account.getFullName())
                .message("Реквизит найден")
                .build();
    }
}
