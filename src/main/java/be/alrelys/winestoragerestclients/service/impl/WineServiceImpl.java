package be.alrelys.winestoragerestclients.service.impl;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeRequest;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeResponse;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.entity.Wine;
import be.alrelys.winestoragerestclients.entity.WineGrape;
import be.alrelys.winestoragerestclients.entity.Winery;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.WineGrapeMapper;
import be.alrelys.winestoragerestclients.mapper.WineMapper;
import be.alrelys.winestoragerestclients.repository.WineRepository;
import be.alrelys.winestoragerestclients.repository.WineryRepository;
import be.alrelys.winestoragerestclients.service.WineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WineServiceImpl implements WineService {
    private final WineRepository wineRepository;
    private final WineryRepository wineryRepository;
    private final WineMapper mapper;
    private final WineGrapeMapper mapperWineGrape;

    @Override
    public WineResponse create(WineRequest request) throws ResourceNotFoundException {
        Winery winery = wineryRepository.findById(request.getWineryID())
                .orElseThrow(() -> new ResourceNotFoundException("Winery not found."));

        Wine wine = mapper.toEntity(request);
        wine.setWinery(winery);

        return mapper.toResponse(wineRepository.save(wine));
    }

    @Override
    public WineResponse update(WineRequest request, Long id) throws ResourceNotFoundException {
        Wine wine = mapper.toEntity(request);
        return mapper.toResponse(wineRepository.save(wine));
    }

    @Override
    public WineResponse getById(Long id) throws ResourceNotFoundException {
        Wine wine = wineRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Wine not found."));
        return mapper.toResponse(wine);
    }

    @Override
    public void delete(Long id) throws ResourceNotFoundException {
        Wine wine = wineRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Wine not found."));
        wineRepository.deleteById(id);
    }

    @Override
    public List<WineResponse> getAll() {
        return wineRepository.findAll().stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    public WineResponse addGrape(long wineId, List<WineGrapeRequest> wineGrapeRequests) throws ResourceNotFoundException {
        Wine wine = wineRepository.findById(wineId).orElseThrow(() -> new ResourceNotFoundException("Wine not found."));

        List<WineGrape> grapes = wineGrapeRequests.stream().map(mapperWineGrape::toEntity).collect(Collectors.toList());
        wine.setGrapes(grapes);
        return mapper.toResponse(wineRepository.save(wine));
    }

    public WineResponse removeGrape(long wineId, Grape grape) throws ResourceNotFoundException {
        Wine wine = wineRepository.findById(wineId).orElseThrow(() -> new ResourceNotFoundException("Wine not found."));
        wine.getGrapes().removeIf(wineGrape -> wineGrape.getGrape().equals(grape));

        return mapper.toResponse(wineRepository.save(wine));
    }

    @Override
    public List<WineGrapeResponse> getGrapes(Long id) throws ResourceNotFoundException {
        Wine wine = wineRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Wine not found."));
        return wine.getGrapes().stream().map(mapperWineGrape::toResponse).collect(Collectors.toList());
    }
}
