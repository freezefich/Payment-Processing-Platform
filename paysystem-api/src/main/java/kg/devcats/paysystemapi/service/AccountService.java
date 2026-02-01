package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

  List<AccountResponse> getAllAccounts();

}
