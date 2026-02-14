package kg.devcats.paysystemapi.modules.account.service;

import kg.devcats.paysystemapi.modules.account.dto.response.AccountResponse;
import kg.devcats.paysystemapi.persistence.entity.Account;
import kg.devcats.paysystemapi.modules.account.mapper.AccountMapper;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountCatalogService implements AccountService {

  private final AccountRepository accountRepository;
  private final AccountMapper accountMapper;

  public AccountCatalogService(AccountRepository accountRepository, AccountMapper accountMapper) {
    this.accountRepository = accountRepository;
    this.accountMapper = accountMapper;
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
  public Page<AccountResponse> findAllRemovedAtIsNull(int page, int size) {
    int safeSize = Math.min(Math.max(size, 1), 100);
    Pageable pageable = PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "id"));

    Page<Account> accounts = accountRepository.findAllByRemovedAtIsNull(pageable);

    return accounts.map(accountMapper::toResponse);
  }
}
