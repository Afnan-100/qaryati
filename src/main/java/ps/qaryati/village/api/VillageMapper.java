package ps.qaryati.village.api;

import org.mapstruct.*;
import ps.qaryati.village.api.dto.*;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.domain.VillageName;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VillageMapper {

    @Mapping(target = "nameAr", source = "currentNameAr")
    @Mapping(target = "nameEn", source = "currentNameEn")
    @Mapping(target = "elevation", source = "elevationM")
    @Mapping(target = "area", source = "areaKm2")
    VillageResponse toResponse(Village village);

    @Mapping(target = "currentNameAr", source = "nameAr")
    @Mapping(target = "currentNameEn", source = "nameEn")
    @Mapping(target = "elevationM", source = "elevation")
    @Mapping(target = "areaKm2", source = "area")
    Village toEntity(CreateVillageRequest request);

   
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "currentNameAr", source = "nameAr")
    @Mapping(target = "currentNameEn", source = "nameEn")
    @Mapping(target = "elevationM", source = "elevation")
    @Mapping(target = "areaKm2", source = "area")
    void updateEntity(UpdateVillageRequest request, @MappingTarget Village village);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "village", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    VillageName toEntity(CreateVillageNameRequest request);

    VillageNameResponse toResponse(VillageName name);
}