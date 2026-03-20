package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeRequest;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.entity.Wine;
import be.alrelys.winestoragerestclients.entity.WineGrape;
import be.alrelys.winestoragerestclients.entity.Winery;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.WineGrapeMapper;
import be.alrelys.winestoragerestclients.mapper.WineMapper;
import be.alrelys.winestoragerestclients.repository.WineRepository;
import be.alrelys.winestoragerestclients.repository.WineryRepository;
import be.alrelys.winestoragerestclients.service.impl.WineServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WineService Unit Tests")
class WineServiceTest {

    @Mock
    private WineRepository wineRepository;

    @Mock
    private WineryRepository wineryRepository;

    @Mock
    private WineMapper wineMapper;

    @Mock
    private WineGrapeMapper mapperWineGrape;

    @InjectMocks
    private WineServiceImpl wineService;

    private WineRequest wineRequest;
    private Wine wine;
    private WineResponse wineResponse;
    private Winery winery;

    @BeforeEach
    void setUp() {
        //Set up a winery
        winery = new Winery();
        winery.setId(1L);
        winery.setName("Château Margaux");
        winery.setCountry("France");

        // Setup test data
        wineRequest = new WineRequest("Margaux", 2015, new BigDecimal("299.99"), 1L);

        wine = new Wine();
        wine.setId(1L);
        wine.setName("Margaux");
        wine.setVintage(2015);
        wine.setPrice(new BigDecimal("299.99"));
        wine.setWinery(winery);

        wineResponse = new WineResponse(1L, "Margaux", 2015, new BigDecimal("299.99"));
    }

    @Test
    @DisplayName("Should create wine successfully when winery exists")
    void create_ShouldReturnWineResponse_WhenValidRequest() throws ResourceNotFoundException {
        // Arrange
        when(wineryRepository.findById(1L)).thenReturn(Optional.of(winery));
        when(wineMapper.toEntity(wineRequest)).thenReturn(wine);
        when(wineRepository.save(any(Wine.class))).thenReturn(wine);
        when(wineMapper.toResponse(wine)).thenReturn(wineResponse);

        // Act
        WineResponse result = wineService.create(wineRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Margaux");
        assertThat(result.getVintage()).isEqualTo(2015);
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("299.99"));
        //assertThat(result.wineryID()).isEqualTo(1L);

        verify(wineryRepository).findById(1L);
        verify(wineMapper).toEntity(wineRequest);
        verify(wineRepository).save(any(Wine.class));
        verify(wineMapper).toResponse(wine);
    }

    @Test
    @DisplayName("Should throw exception when creating wine with non-existent winery")
    void create_ShouldThrowException_WhenWineryNotFound() {
        // Arrange
        Long nonExistentWineryId = 999L;
        WineRequest invalidRequest = new WineRequest("Test Wine", 2020, new BigDecimal(50), nonExistentWineryId);

        when(wineryRepository.findById(nonExistentWineryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> wineService.create(invalidRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Winery not found.");

        verify(wineryRepository).findById(nonExistentWineryId);
        verify(wineRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should verify winery is set on wine during creation")
    void create_ShouldSetWineryOnWine_WhenCreating() throws ResourceNotFoundException {
        // Arrange
        Wine wineWithoutWinery = new Wine();
        wineWithoutWinery.setName("Margaux");
        wineWithoutWinery.setVintage(2015);
        wineWithoutWinery.setPrice(new BigDecimal("299.99"));

        when(wineryRepository.findById(1L)).thenReturn(Optional.of(winery));
        when(wineMapper.toEntity(wineRequest)).thenReturn(wineWithoutWinery);
        when(wineRepository.save(any(Wine.class))).thenReturn(wine);
        when(wineMapper.toResponse(any(Wine.class))).thenReturn(wineResponse);

        // Act
        wineService.create(wineRequest);

        // Assert
        verify(wineRepository).save(argThat(savedWine ->
                savedWine.getWinery() != null && savedWine.getWinery().getId().equals(1L)
        ));
    }

    @Test
    @DisplayName("Should update wine successfully")
    void update_ShouldReturnUpdatedWine_WhenValidRequest() throws ResourceNotFoundException {
        // Arrange
        Long wineId = 1L;
        WineRequest updateRequest = new WineRequest("Updated Wine", 2020, new BigDecimal("350.0"), 1L);

        Wine updatedWine = new Wine();
        updatedWine.setId(wineId);
        updatedWine.setName("Updated Wine");
        updatedWine.setVintage(2020);
        updatedWine.setPrice(new BigDecimal("350.0"));
        updatedWine.setWinery(winery);

        WineResponse updatedResponse = new WineResponse(wineId, "Updated Wine", 2020, new BigDecimal("350.0"));

        when(wineMapper.toEntity(updateRequest)).thenReturn(updatedWine);
        when(wineRepository.save(any(Wine.class))).thenReturn(updatedWine);
        when(wineMapper.toResponse(updatedWine)).thenReturn(updatedResponse);

        // Act
        WineResponse result = wineService.update(updateRequest, wineId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Wine");
        assertThat(result.getVintage()).isEqualTo(2020);
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("350.0"));

        verify(wineMapper).toEntity(updateRequest);
        verify(wineRepository).save(any(Wine.class));
        verify(wineMapper).toResponse(updatedWine);
    }

    @Test
    @DisplayName("Should get wine by ID successfully")
    void getById_ShouldReturnWine_WhenWineExists() throws ResourceNotFoundException {
        // Arrange
        Long wineId = 1L;
        when(wineRepository.findById(wineId)).thenReturn(Optional.of(wine));
        when(wineMapper.toResponse(wine)).thenReturn(wineResponse);

        // Act
        WineResponse result = wineService.getById(wineId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(wineId);
        assertThat(result.getName()).isEqualTo("Margaux");
        assertThat(result.getVintage()).isEqualTo(2015);

        verify(wineRepository).findById(wineId);
        verify(wineMapper).toResponse(wine);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent wine")
    void getById_ShouldThrowException_WhenWineNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(wineRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> wineService.getById(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Wine not found.");

        verify(wineRepository).findById(nonExistentId);
        verify(wineMapper, never()).toResponse(any());
    }

    @Test
    @DisplayName("Should delete wine successfully")
    void delete_ShouldCallRepository_WhenDeletingWine() throws Exception {
        // Arrange
        Long wineId = 1L;
        Wine wine = new Wine();
        wine.setId(wineId);

        when(wineRepository.findById(wineId)).thenReturn(Optional.of(wine));

        // Act
        wineService.delete(wineId);

        // Assert
        verify(wineRepository).findById(wineId);
        verify(wineRepository).deleteById(wineId);

    }

    @Test
    @DisplayName("Should get all wines successfully")
    void getAll_ShouldReturnListOfWines_WhenWinesExist() {
        // Arrange
        Wine wine2 = new Wine();
        wine2.setId(2L);
        wine2.setName("Penfolds Grange");
        wine2.setVintage(2018);
        wine2.setPrice(new BigDecimal("450.0"));
        wine2.setWinery(winery);

        WineResponse response2 = new WineResponse(2L, "Penfolds Grange", 2018, new BigDecimal("450.0"));

        List<Wine> wines = Arrays.asList(wine, wine2);

        when(wineRepository.findAll()).thenReturn(wines);
        when(wineMapper.toResponse(wine)).thenReturn(wineResponse);
        when(wineMapper.toResponse(wine2)).thenReturn(response2);

        // Act
        List<WineResponse> result = wineService.getAll();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Margaux");
        assertThat(result.get(1).getName()).isEqualTo("Penfolds Grange");

        verify(wineRepository).findAll();
        verify(wineMapper, times(2)).toResponse(any(Wine.class));
    }

    @Test
    @DisplayName("Should return empty list when no wines exist")
    void getAll_ShouldReturnEmptyList_WhenNoWinesExist() {
        // Arrange
        when(wineRepository.findAll()).thenReturn(List.of());

        // Act
        List<WineResponse> result = wineService.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(wineRepository).findAll();
    }

    private Grape createGrape(Long id, String name, String family) {
        Grape grape = new Grape();
        grape.setId(id);
        grape.setName(name);
        grape.setFamily(family);
        return grape;
    }

    private WineGrape createWineGrape(Long id, Wine wine, Grape grape) {
        WineGrape wineGrape = new WineGrape();
        wineGrape.setId(id);
        wineGrape.setWine(wine);
        wineGrape.setGrape(grape);
        return wineGrape;
    }

    private Wine createWine(Long id, List<WineGrape> grapes) {
        Wine wine = new Wine();
        wine.setId(id);
        wine.setGrapes(grapes);
        return wine;
    }

    @Test
    @DisplayName("Should remove the grape successfully when it exists in the wine's grape list")
    void removeGrape_SuccessfulRemoval() throws ResourceNotFoundException {
        // Arrange
        Grape grapeToRemove = createGrape(1L, "Cabernet Sauvignon", "Cabernet");
        WineGrape wineGrapeToRemove = createWineGrape(1L, null, grapeToRemove);
        Wine wine = createWine(1L, new ArrayList<>(List.of(wineGrapeToRemove)));

        when(wineRepository.findById(1L)).thenReturn(java.util.Optional.of(wine));

        // Act
        wineService.removeGrape(1L, grapeToRemove);

        // Assert
        verify(wineRepository, times(1)).save(wine);
        assertTrue(wine.getGrapes().isEmpty(), "The grape should be removed from the wine's grape list");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when the wine does not exist")
    void removeGrape_WineNotFound() {
        // Arrange
        Grape grape = createGrape(1L, "Cabernet Sauvignon", "Cabernet");
        when(wineRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> wineService.removeGrape(1L, grape),
                "Expected ResourceNotFoundException to be thrown, but it wasn't"
        );
        assertEquals("Wine not found.", exception.getMessage());
        verify(wineRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should not remove a grape that does not exist in the wine's grape list")
    void removeGrape_GrapeNotInWine() throws ResourceNotFoundException {
        // Arrange
        Grape grape1 = createGrape(1L, "Cabernet Sauvignon", "Cabernet");
        Grape grape2 = createGrape(2L, "Merlot", "Cabernet");
        WineGrape wineGrape1 = createWineGrape(1L, null, grape1);
        Wine wine = createWine(1L, new ArrayList<>(List.of(wineGrape1)));

        when(wineRepository.findById(1L)).thenReturn(java.util.Optional.of(wine));

        // Act
        wineService.removeGrape(1L, grape2);

        // Assert
        verify(wineRepository, times(1)).save(wine);
        assertFalse(wine.getGrapes().isEmpty(), "The grape list should remain unchanged");
        assertEquals(1, wine.getGrapes().size());
        assertEquals(grape1, wine.getGrapes().get(0).getGrape(), "Only the existing grape should be in the list");
    }

    @Test
    @DisplayName("Should successfully add a list of grapes to a wine")
    void addListOfGrapes_Success() throws ResourceNotFoundException {
        // Arrange
        Long wineId = 1L;
        Wine wine = new Wine();
        wine.setId(wineId);
        wine.setName("Pinot Noir");
        wine.setVintage(2020);
        wine.setPrice(new BigDecimal("49.99"));
        wine.setGrapes(new ArrayList<>());

        WineResponse expectedResponse = new WineResponse(wineId, "Pinot Noir", 2020, new BigDecimal("49.99"));
        WineGrape wineGrape = new WineGrape();

        List<WineGrapeRequest> grapeRequests = List.of(
                new WineGrapeRequest(new BigDecimal(10), 1L, 1L), // Example grape requests
                new WineGrapeRequest(new BigDecimal(90), 1L, 2L)
        );

        when(wineRepository.findById(wineId)).thenReturn(Optional.of(wine));
        when(mapperWineGrape.toEntity(any(WineGrapeRequest.class))).thenReturn(wineGrape);
        when(wineRepository.save(any(Wine.class))).thenReturn(wine);
        when(wineMapper.toResponse(wine)).thenReturn(expectedResponse);

        // Act
        WineResponse actualResponse = wineService.addGrape(wineId, grapeRequests);

        // Assert
        assertEquals(expectedResponse, actualResponse);
        verify(wineRepository).findById(wineId);
        verify(mapperWineGrape, times(grapeRequests.size())).toEntity(any(WineGrapeRequest.class));
        verify(wineRepository).save(wine);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when the wine does not exist")
    void addListOfGrapes_WineNotFound() {
        // Arrange
        Long wineId = 999L;
        List<WineGrapeRequest> grapeRequests = List.of(new WineGrapeRequest());

        when(wineRepository.findById(wineId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> wineService.addGrape(wineId, grapeRequests),
                "Wine not found.");
        verify(wineRepository).findById(wineId);
        verify(wineMapper, never()).toEntity(any());
        verify(wineRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully handle an empty list of grapes")
    void addListOfGrapes_EmptyList() throws ResourceNotFoundException {
        // Arrange
        Long wineId = 1L;
        Wine wine = new Wine();
        wine.setId(wineId);
        wine.setGrapes(new ArrayList<>());

        WineResponse expectedResponse = new WineResponse(wineId, "Test Wine", 2020, new BigDecimal("49.99"));

        List<WineGrapeRequest> emptyGrapeRequests = new ArrayList<>();

        when(wineRepository.findById(wineId)).thenReturn(Optional.of(wine));
        when(wineRepository.save(any(Wine.class))).thenReturn(wine);
        when(wineMapper.toResponse(wine)).thenReturn(expectedResponse);

        // Act
        WineResponse actualResponse = wineService.addGrape(wineId, emptyGrapeRequests);

        // Assert
        assertEquals(expectedResponse, actualResponse);
        verify(wineRepository).findById(wineId);
        verify(wineMapper, never()).toEntity(any());
        verify(wineRepository).save(wine);
    }
}
