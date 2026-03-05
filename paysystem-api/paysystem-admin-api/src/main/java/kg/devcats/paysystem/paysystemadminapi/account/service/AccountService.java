package kg.devcats.paysystem.paysystemadminapi.account.service;

import kg.devcats.paysystem.paysystemadminapi.account.payload.request.CreateAccountRequest;
import kg.devcats.paysystem.paysystemadminapi.account.payload.request.UpdateAccountRequest;
import kg.devcats.paysystem.paysystemadminapi.account.payload.response.AccountResponse;
import org.springframework.data.domain.Page;

public interface AccountService {
  Page<AccountResponse> findAllRemovedAtIsNull(int page, int size);
  AccountResponse create(CreateAccountRequest request);
  AccountResponse update(Long id, UpdateAccountRequest request);
  AccountResponse getById(Long id);
  void delete(Long id);
}

