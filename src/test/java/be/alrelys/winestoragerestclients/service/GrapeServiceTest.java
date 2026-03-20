package be.alrelys.winestoragerestclients.service;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.mapper.GrapeMapper;
import be.alrelys.winestoragerestclients.repository.GrapeRepository;
import be.alrelys.winestoragerestclients.service.impl.GrapeServiceImpl;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GrapeService Integration Tests")
public class GrapeServiceTest {

    @Mock
    private GrapeRepository grapeRepository;
    @Mock
    private GrapeMapper grapeMapper;
    @InjectMocks
    private GrapeServiceImpl grapeService;
    private GrapeRequest grapeRequest;
    private GrapeResponse grapeResponse;
    private Grape grape;

    @BeforeEach
    void setUp() {
        grapeRequest = new GrapeRequest("Pinot Bianco", "Pinot");
        grapeResponse = new GrapeResponse(1L, "Pinot Bianco", "Pinot");

        grape = new Grape();
        grape.setId(1L);
        grape.setName("Pinot Bianco");
        grape.setFamily("Pinot");
    }

    /**
     * Tests the create method of GrapeServiceImpl.
     * Verifies that a valid GrapeRequest is mapped, saved, and the response is returned correctly.
     */
    @Test
    void testCreate_ValidRequest_SuccessfulCreation() {
        // Arrange
        GrapeRequest grapeRequest = new GrapeRequest("Cabernet", "Red");
        Grape grapeEntity = new Grape();
        grapeEntity.setId(1L);
        grapeEntity.setName("Cabernet");
        grapeEntity.setFamily("Red");

        GrapeResponse grapeResponse = new GrapeResponse(1L, "Cabernet", "Red");

        when(grapeMapper.toEntity(grapeRequest)).thenReturn(grapeEntity);
        when(grapeRepository.save(grapeEntity)).thenReturn(grapeEntity);
        when(grapeMapper.toResponse(grapeEntity)).thenReturn(grapeResponse);

        // Act
        GrapeResponse result = grapeService.create(grapeRequest);

        // Assert
        assertEquals(grapeResponse, result);
        verify(grapeMapper, times(1)).toEntity(grapeRequest);
        verify(grapeRepository, times(1)).save(grapeEntity);
        verify(grapeMapper, times(1)).toResponse(grapeEntity);
    }

    /**
     * Tests the create method of GrapeServiceImpl.
     * Verifies the behavior when null is provided as input.
     */
    @Test
    void testCreate_NullRequest_ThrowsException() {
        // Arrange
        GrapeRequest nullRequest = null;

        when(grapeMapper.toEntity(nullRequest)).thenReturn(null);

        // Act
        GrapeResponse result = grapeService.create(nullRequest);

        // Assert
        assertNull(result);
        verify(grapeMapper, times(1)).toEntity(nullRequest);
        verify(grapeRepository, times(1)).save(null);
        verify(grapeMapper, times(1)).toResponse(null);
    }

    @Test
    @DisplayName("create - Successful creation")
    void create_SuccessfulCreation() {
        // Arrange
        GrapeRequest grapeRequest = new GrapeRequest("Cabernet Sauvignon", "Cabernet");
        Grape grapeEntity = new Grape();
        grapeEntity.setId(1L);
        grapeEntity.setName("Cabernet Sauvignon");
        grapeEntity.setFamily("Cabernet");

        GrapeResponse grapeResponse = new GrapeResponse(1L, "Cabernet Sauvignon", "Cabernet");

        when(grapeMapper.toEntity(grapeRequest)).thenReturn(grapeEntity);
        when(grapeRepository.save(grapeEntity)).thenReturn(grapeEntity);
        when(grapeMapper.toResponse(grapeEntity)).thenReturn(grapeResponse);

        // Act
        GrapeResponse result = grapeService.create(grapeRequest);

        // Assert
        assertEquals(grapeResponse, result);
        verify(grapeMapper, times(1)).toEntity(grapeRequest);
        verify(grapeRepository, times(1)).save(grapeEntity);
        verify(grapeMapper, times(1)).toResponse(grapeEntity);
    }


    /**
     * Test case for empty fields in the request.
     * Verifies that the service correctly handles the request with empty name and family fields.
     */
    @Test
    @DisplayName("create - Empty fields in request")
    void create_EmptyFieldsInRequest() {
        // Arrange
        GrapeRequest invalidRequest = new GrapeRequest("", "");

        Grape grapeEntity = new Grape();
        grapeEntity.setId(1L);
        grapeEntity.setName("");
        grapeEntity.setFamily("");

        GrapeResponse grapeResponse = new GrapeResponse(1L, "", "");

        when(grapeMapper.toEntity(invalidRequest)).thenReturn(grapeEntity);
        when(grapeRepository.save(grapeEntity)).thenReturn(grapeEntity);
        when(grapeMapper.toResponse(grapeEntity)).thenReturn(grapeResponse);

        // Act
        GrapeResponse result = grapeService.create(invalidRequest);

        // Assert
        assertEquals(grapeResponse, result);
        verify(grapeMapper, times(1)).toEntity(invalidRequest);
        verify(grapeRepository, times(1)).save(grapeEntity);
        verify(grapeMapper, times(1)).toResponse(grapeEntity);
    }

    @Test
    @DisplayName("Should get all wineries successfully")
    void getAll_ShouldReturnListOfGrapes_WhenGrapesExist() {
        // Arrange
        Grape grape2 = new Grape();
        grape2.setId(2L);
        grape2.setName("Penfolds Grange");
        grape2.setFamily("Pinot");

        GrapeResponse response2 = new GrapeResponse(2L, "Penfolds Grange", "Pinot");

        List<Grape> grapes = Arrays.asList(grape, grape2);

        when(grapeRepository.findAll()).thenReturn(grapes);
        when(grapeMapper.toResponse(grape)).thenReturn(grapeResponse);
        when(grapeMapper.toResponse(grape2)).thenReturn(response2);

        // Act
        List<GrapeResponse> result = grapeService.getAll();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Pinot Bianco");
        assertThat(result.get(1).getName()).isEqualTo("Penfolds Grange");

        verify(grapeRepository).findAll();
        verify(grapeMapper, times(2)).toResponse(any(Grape.class));
    }

    @Test
    @DisplayName("Should get Grape by ID successfully")
    void getById_ShouldReturnGrape_WhenGrapeExists() throws ResourceNotFoundException {
        // Arrange
        Long grapeID = 1L;
        when(grapeRepository.findById(grapeID)).thenReturn(Optional.of(grape));
        when(grapeMapper.toResponse(grape)).thenReturn(grapeResponse);

        // Act
        GrapeResponse result = grapeService.getById(grapeID);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(grapeID);
        assertThat(result.getName()).isEqualTo("Pinot Bianco");

        verify(grapeRepository).findById(grapeID);
        verify(grapeMapper).toResponse(grape);
    }

    @Test
    @DisplayName("Should return empty list when no grapes exist")
    void getAll_ShouldReturnEmptyList_WhenNoWineriesExist() {
        // Arrange
        when(grapeRepository.findAll()).thenReturn(List.of());

        // Act
        List<GrapeResponse> result = grapeService.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(grapeRepository).findAll();
    }

    @Test
    @DisplayName("delete an existing grape")
    void delete_ShouldCallRepository_WhenDeletingGrape() throws ResourceNotFoundException {
        // Arrange
        Long grapeId = 1L;
        Grape grape = new Grape();
        grape.setId(grapeId);

        when(grapeRepository.findById(grapeId)).thenReturn(Optional.of(grape));

        // Act
        grapeService.delete(grapeId);

        // Assert
        verify(grapeRepository).findById(grapeId);
        verify(grapeRepository).deleteById(grapeId);
    }

    @Test
    @DisplayName("Should update grape successfully")
    void update_ShouldReturnUpdatedGrape_WhenGrapeExists() throws ResourceNotFoundException {
        // Arrange
        Long grapeId = 1L;
        GrapeRequest updateRequest = new GrapeRequest("Penfolds Grange", "Italy");

        Grape updatedGrape = new Grape();
        updatedGrape.setId(grapeId);
        updatedGrape.setName("Updated Name");
        updatedGrape.setFamily("Italy");

        GrapeResponse updatedResponse = new GrapeResponse(grapeId, "Updated Name", "Italy");

        when(grapeRepository.findById(grapeId)).thenReturn(Optional.of(grape));
        when(grapeRepository.save(any(Grape.class))).thenReturn(updatedGrape);
        when(grapeMapper.toResponse(any(Grape.class))).thenReturn(updatedResponse);

        // Act
        GrapeResponse result = grapeService.update(grapeId, updateRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getFamily()).isEqualTo("Italy");

        verify(grapeRepository).findById(grapeId);
        verify(grapeRepository).save(any(Grape.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent grape")
    void update_ShouldThrowException_WhenWineryNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(grapeRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> grapeService.update(nonExistentId, grapeRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Grape is niet gevonden.");

        verify(grapeRepository).findById(nonExistentId);
        verify(grapeRepository, never()).save(any());
    }

}
