package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepositoryServiceJPA extends JpaRepository<Client, Long> {
    Client findClientById(Long id);
}
