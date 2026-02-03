package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {



    List<ServiceEntity> findAllByEnabledTrue();

    boolean existsByServiceCode(String serviceCode);
}