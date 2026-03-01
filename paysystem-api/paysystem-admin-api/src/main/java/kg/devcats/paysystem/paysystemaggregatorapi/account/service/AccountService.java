package kg.devcats.paysystem.paysystemaggregatorapi.account.service;

import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.AccountResponse;
import org.springframework.data.domain.Page;

public interface AccountService {
  Page<AccountResponse> findAllRemovedAtIsNull(int page, int size);
}

