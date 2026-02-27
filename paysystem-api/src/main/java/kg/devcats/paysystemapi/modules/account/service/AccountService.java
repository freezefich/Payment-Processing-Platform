package kg.devcats.paysystemapi.modules.account.service;

import kg.devcats.paysystemapi.modules.account.dto.request.CreateAccountRequest;
import kg.devcats.paysystemapi.modules.account.dto.request.UpdateAccountRequest;
import kg.devcats.paysystemapi.modules.account.dto.response.AccountResponse;
import org.springframework.data.domain.Page;

public interface AccountService {
  Page<AccountResponse> findAllRemovedAtIsNull(int page, int size);
  AccountResponse create(CreateAccountRequest request);
  AccountResponse update(Long id, UpdateAccountRequest request);
  AccountResponse getById(Long id);
  void delete(Long id);
}

