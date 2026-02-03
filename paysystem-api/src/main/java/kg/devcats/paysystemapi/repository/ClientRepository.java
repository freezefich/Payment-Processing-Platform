package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Client findClientById(Long id);
    List<Client> findAllByRemovedAtIsNull();
}
