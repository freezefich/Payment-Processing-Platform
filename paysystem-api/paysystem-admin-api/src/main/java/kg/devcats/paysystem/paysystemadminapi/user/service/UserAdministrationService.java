package kg.devcats.paysystem.paysystemadminapi.user.service;

import kg.devcats.paysystem.paysystemadminapi.user.mapper.UserMapper;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.request.UserUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.user.payload.response.UserResponse;
import kg.devcats.paysystem.paysystemcore.exception.BadRequestException;
import kg.devcats.paysystem.paysystemcore.exception.user.EmailAlreadyExistsException;
import kg.devcats.paysystem.paysystemcore.exception.user.UserNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Role;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import kg.devcats.paysystem.paysystemcore.persistence.repository.RoleRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserAdministrationService implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;

    @Transactional
    public UserResponse createUser(UserCreateRequest req) {
        String actor = loggingContextProvider.resolveActor();

        if (userRepository.existsByEmailAndRemovedAtIsNull(req.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = userMapper.fromCreate(req);
        user.setPassword(passwordEncoder.encode(req.password()));

        if (req.role() == null || req.role().isBlank()) {
            throw new BadRequestException("Role is required");
        }

        Role role = roleRepository.findByName(req.role())
                .orElseThrow(() -> new NoSuchElementException("Role not found: " + req.role()));

        user.setRole(role);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAllWithRole();
        return users.stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest req) {
        User user = userRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
        if (!user.getEmail().equals(req.email()) && userRepository.existsByEmailAndRemovedAtIsNull(req.email())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        userMapper.update(user, req);

        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.password()));
        if (req.roles() != null && !req.roles().isEmpty()) {
            user.getUserRoles().clear();
            for (String roleName : req.roles()) {
                Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new NoSuchElementException("Role not found: " + roleName));
                user.addRole(role);
            }
        }

        User saved = userRepository.save(user);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_USER_CREATE.name())
            .message("User created: " + saved.getEmail())
            .actor(actor)
            .build());

        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAllWithRoles();
        return users.stream().map(userMapper::toResponse).toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest req) {
        String actor = loggingContextProvider.resolveActor();

        User user = userRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
        if (!user.getEmail().equals(req.email()) && userRepository.existsByEmailAndRemovedAtIsNull(req.email())) {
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

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_USER_UPDATE.name())
            .message("User updated: " + user.getEmail())
            .actor(actor)
            .build());

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        String actor = loggingContextProvider.resolveActor();

        User user = userRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));


        user.setRemovedAt(LocalDateTime.now());
        userRepository.save(user);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_USER_DELETE.name())
            .message("User deleted: " + user.getEmail())
            .actor(actor)
            .build());
    }
}