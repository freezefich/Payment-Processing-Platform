package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.response.AccountResponse;
import org.springframework.data.domain.Page;

public interface AccountService {
  Page<AccountResponse> findAllRemovedAtIsNull(int page, int size);
}

