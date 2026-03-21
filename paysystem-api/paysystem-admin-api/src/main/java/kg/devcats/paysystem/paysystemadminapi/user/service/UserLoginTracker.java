package kg.devcats.paysystem.paysystemadminapi.user.service;

import kg.devcats.paysystem.paysystemcore.exception.user.UserNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class UserLoginTracker {

    private final UserRepository userRepository;

    public UserLoginTracker(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Transactional
    public void updateLastLogin(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or blank");
        }
        int updated = userRepository.updateLastLogin(email);

        if (updated == 0) {
            throw new UserNotFoundException("User not found with email" + email);
        }
    }
}
