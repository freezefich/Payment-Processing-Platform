package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Client findClientById(Long id);
}
