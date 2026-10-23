package ps.qaryati.village.api;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import ps.qaryati.village.api.dto.CreateVillageRequest;
import ps.qaryati.village.api.dto.VillageResponse;
import ps.qaryati.village.domain.Village;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VillageMapper {

    VillageResponse toResponse(Village village);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "names", ignore = true)
    Village toEntity(CreateVillageRequest request);
}