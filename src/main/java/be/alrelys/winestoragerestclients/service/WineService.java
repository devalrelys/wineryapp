package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeRequest;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeResponse;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;

import java.util.List;

public interface WineService {

    WineResponse create(WineRequest request) throws ResourceNotFoundException;

    WineResponse update(WineRequest request, Long id) throws ResourceNotFoundException;

    WineResponse getById(Long id) throws ResourceNotFoundException;

    void delete(Long id) throws ResourceNotFoundException;

    List<WineResponse> getAll();

    WineResponse addGrape(long wineId, List<WineGrapeRequest> wineGrapeRequest) throws ResourceNotFoundException;

    WineResponse removeGrape(long wineId, Grape grape) throws ResourceNotFoundException;

    List<WineGrapeResponse> getGrapes(Long id) throws ResourceNotFoundException;
}
