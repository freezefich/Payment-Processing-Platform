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

    public ValidateAccountResponse validate(ValidateAccountRequest request) {

        Optional<Account> accountOpt = accountRepo
                .findByService_IdAndRequisiteAndRemovedAtIsNull(request.serviceId(), request.requisite());

        if (accountOpt.isEmpty()) {
            return new ValidateAccountResponse(
                false,
                request.requisite(),
                null,
                "Requisite not found");
        }

        Account account = accountOpt.get();

        return new ValidateAccountResponse (
            true,
            account.getRequisite(),
            account.getFullName(),
            "Requisite valid");
    }
}
