package kg.devcats.paysystem.paysystemaggregatorapi.account.service;

import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request.ValidateAccountRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.ValidateAccountResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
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
