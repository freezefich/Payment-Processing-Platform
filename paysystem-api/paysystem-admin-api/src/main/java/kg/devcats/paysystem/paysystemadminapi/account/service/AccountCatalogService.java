package kg.devcats.paysystem.paysystemadminapi.account.service;

import kg.devcats.paysystem.paysystemadminapi.account.mapper.AccountMapper;
import kg.devcats.paysystem.paysystemadminapi.account.payload.request.CreateAccountRequest;
import kg.devcats.paysystem.paysystemadminapi.account.payload.request.UpdateAccountRequest;
import kg.devcats.paysystem.paysystemadminapi.account.payload.response.AccountResponse;
import kg.devcats.paysystem.paysystemcore.exception.account.AccountNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.service.ServiceNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccountCatalogService implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final ServiceRepository serviceRepository;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;

    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> findAllRemovedAtIsNull(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "id"));

        Page<Account> accounts = accountRepository.findAllByRemovedAtIsNull(pageable);

        return accounts.map(accountMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getById(Long id) {
        return accountRepository.findByIdAndRemovedAtIsNull(id)
            .map(accountMapper::toResponse)
            .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    @Override
    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        String actor = loggingContextProvider.resolveActor();

        accountRepository.findByService_IdAndRequisiteAndRemovedAtIsNull(request.serviceId(), request.requisite())
            .ifPresent(a -> {
                throw new RuntimeException("Account already exists for this service");
            });

        ServiceEntity serviceEntity = serviceRepository.findById(request.serviceId())
            .orElseThrow(() -> new ServiceNotFoundException("Service not found"));


        Account account = accountMapper.toEntity(request);
        account.setService(serviceEntity);
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }

        Account saved = accountRepository.save(account);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_ACCOUNT_CREATE.name())
            .message("Account created: " + saved.getRequisite())
            .actor(actor)
            .serviceId(saved.getService().getId())
            .requisite(saved.getRequisite())
            .build());
        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountResponse update(Long id, UpdateAccountRequest request) {
        String actor = loggingContextProvider.resolveActor();

        Account account = accountRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        if (request.fullName() != null) account.setFullName(request.fullName());
        if (request.balance() != null) account.setBalance(request.balance());
        if (request.enabled() != null) account.setEnabled(request.enabled());

        Account saved = accountRepository.save(account);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_ACCOUNT_UPDATE.name())
            .message("Account updated: " + saved.getRequisite())
            .actor(actor)
            .serviceId(saved.getService().getId())
            .requisite(saved.getRequisite())
            .build());

        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        String actor = loggingContextProvider.resolveActor();

        Account account = accountRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        account.setRemovedAt(LocalDateTime.now());
        account.setEnabled(false);
        accountRepository.save(account);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_ACCOUNT_DELETE.name())
            .message("Account deleted: " + account.getRequisite())
            .actor(actor)
            .serviceId(account.getService().getId())
            .requisite(account.getRequisite())
            .build());
    }
}
