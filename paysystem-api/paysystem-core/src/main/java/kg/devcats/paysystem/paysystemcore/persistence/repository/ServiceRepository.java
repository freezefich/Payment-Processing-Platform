package kg.devcats.paysystem.paysystemcore.persistence.repository;

import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {



    List<ServiceEntity> findAllByEnabledTrue();

}