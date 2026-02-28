package kg.devcats.paysystem.paysystemaggregatorapi.service.mapper;

import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response.ServiceResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ServiceMapper {

    ServiceResponse toResponse(ServiceEntity entity);

    List<ServiceResponse> toResponseList(List<ServiceEntity> entities);
}
