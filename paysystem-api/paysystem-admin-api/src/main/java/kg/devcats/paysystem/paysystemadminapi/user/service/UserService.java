package kg.devcats.paysystem.paysystemadminapi.user.service;

import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreateRequest userCreateRequest);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserUpdateRequest req);
    void deleteUser(Long userId);
}
