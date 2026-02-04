package kg.devcats.paysystemapi.modules.account.service;

import kg.devcats.paysystemapi.modules.account.dto.response.AccountResponse;
import org.springframework.data.domain.Page;

public interface AccountService {
  Page<AccountResponse> findAllRemovedAtIsNull(int page, int size);
}

