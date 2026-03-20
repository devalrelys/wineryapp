package be.alrelys.winestoragerestclients.mapper;

import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeRequest;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeResponse;
import be.alrelys.winestoragerestclients.entity.WineGrape;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WineGrapeMapper {
    WineGrapeResponse toResponse(WineGrape wineGrapes);

    WineGrape toEntity(WineGrapeRequest request);

    List<WineGrapeResponse> toDtoList(List<WineGrape> Winegrapes);
}
