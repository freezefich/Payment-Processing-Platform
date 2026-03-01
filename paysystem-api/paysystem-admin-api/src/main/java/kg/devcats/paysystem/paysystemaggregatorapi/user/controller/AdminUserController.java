package kg.devcats.paysystem.paysystemaggregatorapi.user.controller;

import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.user.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @PostMapping
    public UserResponse create(@RequestBody UserCreateRequest req) {
        return adminUserService.create(req);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody UserUpdateRequest req) {
        return adminUserService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        adminUserService.delete(id);
    }

    @GetMapping
    public List<UserResponse> list() {
        return adminUserService.list();
    }
}
