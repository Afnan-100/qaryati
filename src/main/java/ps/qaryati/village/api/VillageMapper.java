package ps.qaryati.village.api;

import org.mapstruct.*;
import ps.qaryati.village.api.dto.CreateVillageRequest;
import ps.qaryati.village.api.dto.UpdateVillageRequest;
import ps.qaryati.village.api.dto.VillageResponse;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.api.dto.VillageNameResponse;
import ps.qaryati.village.api.dto.CreateVillageNameRequest;
import ps.qaryati.village.domain.VillageName;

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

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "names", ignore = true)
    void updateEntity(UpdateVillageRequest request, @MappingTarget Village village);
        VillageNameResponse toResponse(VillageName villageName);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "village", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    VillageName toEntity(CreateVillageNameRequest request);
}