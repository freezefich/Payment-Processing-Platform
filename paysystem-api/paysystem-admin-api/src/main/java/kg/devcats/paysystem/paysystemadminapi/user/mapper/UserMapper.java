package kg.devcats.paysystem.paysystemadminapi.user.mapper;

import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", source = "role.name")
    UserResponse toResponse(User user);

    @Mapping(target = "enabled", constant = "true")
    @Mapping(target = "role", ignore = true)
    User fromCreate(UserCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    void update(@MappingTarget User user, UserUpdateRequest request);
}