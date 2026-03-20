package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.exception.GlobalExceptionHandler;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.WineService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WineController.class)
@Import({ObjectMapper.class, GlobalExceptionHandler.class})
@DisplayName("WineController Integration Tests")
public class WineControllerTest {

    private final String baseURL = "/api/public";
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private WineService wineService;
    private WineRequest wineRequest;
    private WineResponse wineResponse;

    @BeforeEach
    void setUp() {
        wineRequest = new WineRequest("Margaux", 2015, new BigDecimal("299.99"), 1L);
        wineResponse = new WineResponse(1L, "Margaux", 2015, new BigDecimal("299.99"));
    }

    @Test
    @DisplayName("POST /api/wines - Should return 200 when create wine successfully")
    void create_ShouldReturnCreatedWine_WhenValidRequest() throws Exception {
        // Arrange
        when(wineService.create(any(WineRequest.class))).thenReturn(wineResponse);

        // Act & Assert
        mockMvc.perform(post(baseURL + "/wines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wineRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Margaux")))
                .andExpect(jsonPath("$.vintage", is(2015)))
                .andExpect(jsonPath("$.price").value(new BigDecimal("299.99")));

        verify(wineService).create(any(WineRequest.class));
    }

    @Test
    @DisplayName("POST /api/wines - Should return 404 when winery not found")
    void create_ShouldReturnInternalServerError_WhenWineryNotFound() throws Exception {
        // Arrange
        when(wineService.create(any(WineRequest.class)))
                .thenThrow(new ResourceNotFoundException("Wijnhuis niet gevonden"));

        // Act & Assert
        mockMvc.perform(post(baseURL + "/wines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wineRequest)))
                .andExpect(status().isNotFound());

        verify(wineService).create(any(WineRequest.class));
    }

    // ... existing code ...

    @Test
    @DisplayName("POST /api/wines - Should return 400 with validation errors when request is invalid")
    void create_ShouldReturnBadRequestWithValidationErrors_WhenInvalidRequest() throws Exception {
        // Arrange
        WineRequest invalidRequest = new WineRequest("", 2150, BigDecimal.valueOf(-1.0), null);

        // Act & Assert
        mockMvc.perform(post(baseURL + "/wines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Validation failed")))
                .andExpect(jsonPath("$.path", is(baseURL + "/wines")))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.name", notNullValue()))
                .andExpect(jsonPath("$.errors.vintage", notNullValue()))
                .andExpect(jsonPath("$.errors.price", notNullValue()))
                .andExpect(jsonPath("$.errors.wineryID", notNullValue()));

        verify(wineService, never()).create(any());
    }

// ... existing code ...

    @Test
    @DisplayName("GET /api/wines/{id} - Should return 200 when wine when exists")
    void getById_ShouldReturnWine_WhenWineExists() throws Exception {
        // Arrange
        Long wineId = 1L;
        when(wineService.getById(wineId)).thenReturn(wineResponse);

        // Act & Assert
        mockMvc.perform(get(baseURL + "/wines/{id}", wineId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Margaux")))
                .andExpect(jsonPath("$.vintage", is(2015)))
                .andExpect(jsonPath("$.price").value(new BigDecimal("299.99")));

        verify(wineService).getById(wineId);
    }

    @Test
    @DisplayName("GET /api/public/wines/{id} - Should return 404 when wine not found")
    void getById_ShouldReturnInternalServerError_WhenWineDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        when(wineService.getById(nonExistentId))
                .thenThrow(new ResourceNotFoundException("Wijn is niet gevonden"));

        // Act & Assert
        mockMvc.perform(get(baseURL + "/wines/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(wineService).getById(nonExistentId);
    }

    @Test
    @DisplayName("PUT /api/wines/{id} - Should update wine successfully")
    void update_ShouldReturnUpdatedWine_WhenValidRequest() throws Exception {
        // Arrange
        Long wineId = 1L;
        WineRequest updateRequest = new WineRequest("Updated Wine", 2020, new BigDecimal("350.0"), 1L);
        WineResponse updatedResponse = new WineResponse(wineId, "Updated Wine", 2020, new BigDecimal("350.0"));

        when(wineService.update(any(WineRequest.class), eq(wineId)))
                .thenReturn(updatedResponse);

        // Act & Assert
        mockMvc.perform(put(baseURL + "/wines/{id}", wineId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Updated Wine")))
                .andExpect(jsonPath("$.vintage", is(2020)))
                .andExpect(jsonPath("$.price").value(new BigDecimal("350.0")));

        verify(wineService).update(any(WineRequest.class), eq(wineId));
    }

    @Test
    @DisplayName("PUT /api/wines/{id} - Should return 404 when wine not found")
    void update_ShouldReturnInternalServerError_WhenWineDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        when(wineService.update(any(WineRequest.class), eq(nonExistentId)))
                .thenThrow(new ResourceNotFoundException("Wijn is niet gevonden"));

        // Act & Assert
        mockMvc.perform(put(baseURL + "/wines/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wineRequest)))
                .andExpect(status().isNotFound());

        verify(wineService).update(any(WineRequest.class), eq(nonExistentId));
    }

    @Test
    @DisplayName("DELETE /api/wines/{id} - Should return 200 delete wine successfully")
    void delete_ShouldReturnOk_WhenWineExists() throws Exception {
        // Arrange
        Long wineId = 1L;
        doNothing().when(wineService).delete(wineId);

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/wines/{id}", wineId))
                .andExpect(status().isOk());

        verify(wineService).delete(wineId);
    }

    @Test
    @DisplayName("DELETE /api/wines/{id} - Should handle deletion of non-existent wine")
    void delete_ShouldHandleInternalServerError_WhenWineDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        doThrow(new ResourceNotFoundException("Wijn is niet gevonden"))
                .when(wineService).delete(nonExistentId);

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/wines/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(wineService).delete(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/wines - Should return all wines")
    void getAll_ShouldReturnListOfWines() throws Exception {
        // Arrange
        WineResponse wine1 = new WineResponse(1L, "Margaux", 2015, new BigDecimal("299.99"));
        WineResponse wine2 = new WineResponse(2L, "Bordeaux", 2018, new BigDecimal("199.99"));
        List<WineResponse> wines = Arrays.asList(wine1, wine2);

        when(wineService.getAll()).thenReturn(wines);

        // Act & Assert
        mockMvc.perform(get(baseURL + "/wines"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("Margaux")))
                .andExpect(jsonPath("$[0].vintage", is(2015)))
                .andExpect(jsonPath("$[0].price").value(new BigDecimal("299.99")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Bordeaux")))
                .andExpect(jsonPath("$[1].vintage", is(2018)))
                .andExpect(jsonPath("$[1].price").value(new BigDecimal("199.99")));

        verify(wineService).getAll();
    }

}
