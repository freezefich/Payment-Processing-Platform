package kg.devcats.paysystem.paysystemadminapi.user.controller;

import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemadminapi.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserAdministrationController   {

    private final UserService userAdministrationService;

    @PostMapping
    public UserResponse createUser(@RequestBody UserCreateRequest req) {
        return userAdministrationService.createUser(req);
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest req) {
        return userAdministrationService.updateUser(id, req);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userAdministrationService.deleteUser(id);
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userAdministrationService.getAllUsers();
    }
}
