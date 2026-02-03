package kg.devcats.paysystemapi.modules.account.mapper;

import kg.devcats.paysystemapi.modules.account.dto.response.AccountResponse;
import kg.devcats.paysystemapi.persistence.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;


@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(source = "service.id", target = "serviceId")
    AccountResponse toResponse(Account account);

    List<AccountResponse> toResponseList(List<Account> accounts);

}
