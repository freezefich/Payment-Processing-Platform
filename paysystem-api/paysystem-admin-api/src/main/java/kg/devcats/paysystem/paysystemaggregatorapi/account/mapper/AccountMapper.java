package kg.devcats.paysystem.paysystemaggregatorapi.account.mapper;

import kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response.AccountResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;


@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(source = "service.id", target = "serviceId")
    AccountResponse toResponse(Account account);

    List<AccountResponse> toResponseList(List<Account> accounts);

}
