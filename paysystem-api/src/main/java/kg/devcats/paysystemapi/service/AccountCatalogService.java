package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.response.AccountResponse;
import kg.devcats.paysystemapi.entity.Account;
import kg.devcats.paysystemapi.mapper.AccountMapper;
import kg.devcats.paysystemapi.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountCatalogService implements AccountService {

  private final AccountRepository accountRepository;
  private final AccountMapper accountMapper;

  public AccountCatalogService(AccountRepository accountRepository, AccountMapper accountMapper) {
    this.accountRepository = accountRepository;
    this.accountMapper = accountMapper;
  }

  @Override
  public List<AccountResponse> getAllAccounts() {
    List<Account> accountList = accountRepository.findAll();
    return accountMapper.toResponseList(accountList);
  }
}
