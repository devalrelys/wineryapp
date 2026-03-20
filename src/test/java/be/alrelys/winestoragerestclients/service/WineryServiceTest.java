package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.entity.Winery;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.WineryMapper;
import be.alrelys.winestoragerestclients.repository.WineRepository;
import be.alrelys.winestoragerestclients.repository.WineryRepository;
import be.alrelys.winestoragerestclients.service.impl.WineryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WineryService Unit Tests")
public class WineryServiceTest {

    @Mock
    private WineryRepository wineryRepository;

    @Mock
    private WineRepository wineRepository;

    @Mock
    private WineryMapper mapper;

    @InjectMocks
    private WineryServiceImpl wineryService;

    private WineryRequest wineryRequest;
    private Winery winery;
    private WineryResponse wineryResponse;

    @BeforeEach
    void setUp() {
        // Setup test data
        wineryRequest = new WineryRequest("Château Margaux", "France");

        winery = new Winery();
        winery.setId(1L);
        winery.setName("Château Margaux");
        winery.setCountry("France");

        wineryResponse = new WineryResponse(1L, "Château Margaux", "France", null);
    }

    @Test
    @DisplayName("Should create winery successfully")
    void create_ShouldReturnWineryResponse_WhenValidRequest() {
        // Arrange
        when(mapper.toEntity(wineryRequest)).thenReturn(winery);
        when(wineryRepository.save(any(Winery.class))).thenReturn(winery);
        when(mapper.toResponse(winery)).thenReturn(wineryResponse);

        // Act
        WineryResponse result = wineryService.create(wineryRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Château Margaux");
        assertThat(result.getCountry()).isEqualTo("France");

        verify(mapper).toEntity(wineryRequest);
        verify(wineryRepository).save(any(Winery.class));
        verify(mapper).toResponse(winery);
    }

    @Test
    @DisplayName("Should update winery successfully")
    void update_ShouldReturnUpdatedWinery_WhenWineryExists() throws ResourceNotFoundException {
        // Arrange
        Long wineryId = 1L;
        WineryRequest updateRequest = new WineryRequest("Updated Name", "Italy");

        Winery updatedWinery = new Winery();
        updatedWinery.setId(wineryId);
        updatedWinery.setName("Updated Name");
        updatedWinery.setCountry("Italy");

        WineryResponse updatedResponse = new WineryResponse(wineryId, "Updated Name", "Italy", null);

        when(wineryRepository.findById(wineryId)).thenReturn(Optional.of(winery));
        when(wineryRepository.save(any(Winery.class))).thenReturn(updatedWinery);
        when(mapper.toResponse(any(Winery.class))).thenReturn(updatedResponse);

        // Act
        WineryResponse result = wineryService.update(updateRequest, wineryId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getCountry()).isEqualTo("Italy");

        verify(wineryRepository).findById(wineryId);
        verify(wineryRepository).save(any(Winery.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent winery")
    void update_ShouldThrowException_WhenWineryNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(wineryRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> wineryService.update(wineryRequest, nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Winery is niet gevonden");

        verify(wineryRepository).findById(nonExistentId);
        verify(wineryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should get winery by ID successfully")
    void getById_ShouldReturnWinery_WhenWineryExists() throws ResourceNotFoundException {
        // Arrange
        Long wineryId = 1L;
        when(wineryRepository.findById(wineryId)).thenReturn(Optional.of(winery));
        when(mapper.toResponse(winery)).thenReturn(wineryResponse);

        // Act
        WineryResponse result = wineryService.getById(wineryId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(wineryId);
        assertThat(result.getName()).isEqualTo("Château Margaux");

        verify(wineryRepository).findById(wineryId);
        verify(mapper).toResponse(winery);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent winery")
    void getById_ShouldThrowException_WhenWineryNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(wineryRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> wineryService.getById(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Winery is niet gevonden");

        verify(wineryRepository).findById(nonExistentId);
        verify(mapper, never()).toResponse(any());
    }

    @Test
    @DisplayName("Should delete winery successfully")
    void delete_ShouldCallRepository_WhenDeletingWinery() throws Exception {
        // Arrange
        Long wineryId = 1L;
        Winery winery = new Winery();
        winery.setId(wineryId);

        when(wineryRepository.findById(wineryId)).thenReturn(Optional.of(winery));
        doNothing().when(wineryRepository).deleteById(wineryId);

        // Act
        wineryService.delete(wineryId);

        // Assert
        verify(wineryRepository).findById(wineryId);
        verify(wineryRepository).deleteById(wineryId);
    }

    @Test
    @DisplayName("Should get all wineries successfully")
    void getAll_ShouldReturnListOfWineries_WhenWineriesExist() {
        // Arrange
        Winery winery2 = new Winery();
        winery2.setId(2L);
        winery2.setName("Penfolds");
        winery2.setCountry("Australia");

        WineryResponse response2 = new WineryResponse(2L, "Penfolds", "Australia", null);

        List<Winery> wineries = Arrays.asList(winery, winery2);

        when(wineryRepository.findAll()).thenReturn(wineries);
        when(mapper.toResponse(winery)).thenReturn(wineryResponse);
        when(mapper.toResponse(winery2)).thenReturn(response2);

        // Act
        List<WineryResponse> result = wineryService.getAll();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Château Margaux");
        assertThat(result.get(1).getName()).isEqualTo("Penfolds");

        verify(wineryRepository).findAll();
        verify(mapper, times(2)).toResponse(any(Winery.class));
    }

    @Test
    @DisplayName("Should return empty list when no wineries exist")
    void getAll_ShouldReturnEmptyList_WhenNoWineriesExist() {
        // Arrange
        when(wineryRepository.findAll()).thenReturn(List.of());

        // Act
        List<WineryResponse> result = wineryService.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(wineryRepository).findAll();
    }
}
