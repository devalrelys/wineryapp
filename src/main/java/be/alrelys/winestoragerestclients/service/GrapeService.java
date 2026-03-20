package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;

import java.util.List;

public interface GrapeService {
    GrapeResponse create(GrapeRequest grapeRequest);

    void delete(Long id) throws ResourceNotFoundException;

    GrapeResponse update(Long id, GrapeRequest grapeRequest) throws ResourceNotFoundException;

    GrapeResponse getById(Long id) throws ResourceNotFoundException;

    List<GrapeResponse> getAll();
}
