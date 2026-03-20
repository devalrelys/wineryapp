package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;

import java.util.List;

public interface WineryService {

    WineryResponse create(WineryRequest request) throws ResourceNotFoundException;

    WineryResponse update(WineryRequest request, Long id) throws ResourceNotFoundException;

    WineryResponse getById(Long id) throws ResourceNotFoundException;

    void delete(Long id) throws ResourceNotFoundException;

    List<WineryResponse> getAll();

}
