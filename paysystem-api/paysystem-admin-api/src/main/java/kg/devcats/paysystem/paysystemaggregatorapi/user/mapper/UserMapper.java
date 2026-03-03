package kg.devcats.paysystem.paysystemaggregatorapi.user.mapper;

import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.request.UserUpdateRequest;

import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.entity.UserRole;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", source = "userRoles")
    UserResponse toResponse(User user);

    @Mapping(target = "enabled", constant = "true")
    User fromCreate(UserCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "userRoles", ignore = true)
    void update(@MappingTarget User user, UserUpdateRequest request);

    default Set<String> map(Set<UserRole> userRoles) {
        if (userRoles == null) {
            return Set.of();
        }

        return userRoles.stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());
    }
}
