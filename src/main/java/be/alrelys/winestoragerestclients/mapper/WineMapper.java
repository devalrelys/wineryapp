package be.alrelys.winestoragerestclients.mapper;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.entity.Wine;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface WineMapper {
    //@Mapping(source = "winery.id", target = "wineryID")
    WineResponse toResponse(Wine wine);

    //@Mapping(target = "winery.id", ignore = true)
    Wine toEntity(WineRequest request);

    List<WineResponse> toDtoList(List<Wine> wines);
}
