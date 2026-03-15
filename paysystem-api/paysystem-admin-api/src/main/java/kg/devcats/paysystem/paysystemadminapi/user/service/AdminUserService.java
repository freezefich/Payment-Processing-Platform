package kg.devcats.paysystem.paysystemadminapi.user.service;

import kg.devcats.paysystem.paysystemadminapi.user.mapper.UserMapper;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemcore.exception.user.EmailAlreadyExistsException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Role;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.repository.RoleRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    public UserResponse create(UserCreateRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = userMapper.fromCreate(req);
        user.setPassword(passwordEncoder.encode(req.password()));

        if (req.roles() != null && !req.roles().isEmpty()) {
            for (String roleName : req.roles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new NoSuchElementException("Role not found: " + roleName));
                user.addRole(role);
            }
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest req) {
        User user = userRepository.findById(id).orElseThrow();
        if (!user.getEmail().equals(req.email()) && userRepository.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        userMapper.update(user, req);

        if (req.password() != null) {
            user.setPassword(passwordEncoder.encode(req.password()));
        }
        if (req.roles() != null && !req.roles().isEmpty()) {
            user.getUserRoles().clear();
            for (String roleName : req.roles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new NoSuchElementException("Role not found: " + roleName));
                user.addRole(role);
            }
        }
        return userMapper.toResponse(user);
    }

    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        user.setEnabled(false);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        List<User> users = userRepository.findAllWithRoles();
        return users.stream().map(userMapper::toResponse).toList();

    }
}
