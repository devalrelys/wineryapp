package be.alrelys.winestoragerestclients.mapper;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.entity.Wine;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GrapeMapper {

    GrapeResponse toResponse(Grape grape);

    Grape toEntity(GrapeRequest request);

    List<GrapeResponse> toDtoList(List<Grape> grapes);
}
