package kg.devcats.paysystem.paysystemcore.persistence.repository;

import kg.devcats.paysystem.paysystemcore.persistence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.userRoles ur LEFT JOIN FETCH ur.role WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);

    Optional<User> findByIdAndRemovedAtIsNull(Long id);

    boolean existsByEmailAndRemovedAtIsNull(String email);

    @Modifying
    @Query("update User u set u.lastLoginAt = CURRENT_TIMESTAMP where u.email = :email and u.removedAt is null")
    int updateLastLogin(String email);

    @Query("SELECT DISTINCT u FROM User u " +
            "LEFT JOIN FETCH u.userRoles ur " +
            "LEFT JOIN FETCH ur.role " +
            "WHERE u.removedAt IS NULL")
    List<User> findAllWithRoles();

}
