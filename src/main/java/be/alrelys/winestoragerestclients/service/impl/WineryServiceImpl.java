package be.alrelys.winestoragerestclients.service.impl;

import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.entity.Winery;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.WineryMapper;
import be.alrelys.winestoragerestclients.repository.WineRepository;
import be.alrelys.winestoragerestclients.repository.WineryRepository;
import be.alrelys.winestoragerestclients.service.WineryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WineryServiceImpl implements WineryService {
    private final WineRepository wineRepository;
    private final WineryRepository wineryRepository;
    private final WineryMapper mapper;

    @Override
    public WineryResponse create(WineryRequest request) {
        Winery winery = mapper.toEntity(request);
        return mapper.toResponse(wineryRepository.save(winery));
    }

    @Override
    public WineryResponse update(WineryRequest request, Long id) throws ResourceNotFoundException {
        Winery winery = wineryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Winery is niet gevonden."));
        winery.setCountry(request.getCountry());
        winery.setName(request.getName());
        return mapper.toResponse(wineryRepository.save(winery));
    }

    @Override
    public WineryResponse getById(Long id) throws ResourceNotFoundException {
        Winery winery = wineryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Winery is niet gevonden."));
        return mapper.toResponse(winery);
    }

    @Override
    public void delete(Long id) throws ResourceNotFoundException {
        Winery winery = wineryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Winery is niet gevonden."));
        wineryRepository.deleteById(id);
    }

    @Override
    public List<WineryResponse> getAll() {
        return wineryRepository.findAll().stream().map(mapper::toResponse).collect(Collectors.toList());
    }
}
