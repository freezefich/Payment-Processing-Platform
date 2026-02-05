package kg.devcats.paysystemapi.modules.service.mapper;

import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ServiceMapper {

    ServiceResponse toResponse(ServiceEntity entity);

    List<ServiceResponse> toResponseList(List<ServiceEntity> entities);
}
