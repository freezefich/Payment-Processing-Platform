package kg.devcats.paysystem.paysystemaggregatorapi.config.security;

import kg.devcats.paysystem.paysystemcore.persistence.entity.Role;
import kg.devcats.paysystem.paysystemcore.persistence.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("=== Data Initialization: Roles ===");

        createRoleIfNotExists("ADMIN");
        createRoleIfNotExists("MANAGER");
        createRoleIfNotExists("INCIDENT_MANAGER");

        log.info("=== Data Initialization Complete ===");
    }

    private void createRoleIfNotExists(String roleName) {
        roleRepository.findByName(roleName).ifPresentOrElse(
                role -> log.debug("Role already exists: {}", roleName),
                () -> {
                    Role role = new Role();
                    role.setName(roleName);
                    roleRepository.save(role);
                    log.info("Created role: {}", roleName);
                }
        );
    }
}
