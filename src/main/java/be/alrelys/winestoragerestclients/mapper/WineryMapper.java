package be.alrelys.winestoragerestclients.mapper;

import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.entity.Winery;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring", uses = WineMapper.class)
public interface WineryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "wines", ignore = true)
   /* @Mapping(source = "name", target = "name")
    @Mapping(source = "country", target = "country")*/
    Winery toEntity(WineryRequest request);

    WineryResponse toResponse(Winery winery);
/*
    @AfterMapping
    default void linkWines(@MappingTarget Winery winery) {
        if (winery.getWines() != null)
        {
            winery.getWines().forEach(w -> w.setWinery(winery));
        }
    }*/
}


