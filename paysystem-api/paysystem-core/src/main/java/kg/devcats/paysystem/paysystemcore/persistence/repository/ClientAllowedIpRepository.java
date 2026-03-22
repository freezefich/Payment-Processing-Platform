package kg.devcats.paysystem.paysystemcore.persistence.repository;


import kg.devcats.paysystem.paysystemcore.persistence.entity.ClientAllowedIp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientAllowedIpRepository extends JpaRepository<ClientAllowedIp, Long> {

    boolean existsByClientIdAndIpAddressAndActiveTrue(Long clientId, String ipAddress);

    List<ClientAllowedIp> findAllByClientIdAndActiveTrue(Long clientId);

    Optional<ClientAllowedIp> findByClientIdAndIpAddress(Long clientId, String ipAddress);

    List<ClientAllowedIp> findByClientId(Long clientId);

}