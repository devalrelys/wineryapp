package be.alrelys.winestoragerestclients.service.impl;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.GrapeMapper;
import be.alrelys.winestoragerestclients.repository.GrapeRepository;
import be.alrelys.winestoragerestclients.service.GrapeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GrapeServiceImpl implements GrapeService {

    private final GrapeRepository grapeRepository;
    private final GrapeMapper mapper;

    @Override
    public GrapeResponse create(GrapeRequest grapeRequest) {
        Grape grape = mapper.toEntity(grapeRequest);
        return mapper.toResponse(grapeRepository.save(grape));
    }

    @Override
    public void delete(Long id) throws ResourceNotFoundException {
        Grape grape = grapeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Grape is niet gevonden."));
        grapeRepository.deleteById(id);
    }

    @Override
    public GrapeResponse update(Long id, GrapeRequest grapeRequest) throws ResourceNotFoundException {
        Grape grape = grapeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Grape is niet gevonden."));
        grape.setFamily(grapeRequest.getFamily());
        grape.setName(grapeRequest.getName());
        return mapper.toResponse(grapeRepository.save(grape));
    }

    @Override
    public GrapeResponse getById(Long id) throws ResourceNotFoundException {
        Grape grape = grapeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Grape is niet gevonden."));
        return mapper.toResponse(grape);
    }

    @Override
    public List<GrapeResponse> getAll() {
        return grapeRepository.findAll().stream().map(mapper::toResponse).collect(Collectors.toList());
    }
}
