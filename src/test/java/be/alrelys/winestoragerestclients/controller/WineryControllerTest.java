package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.exception.GlobalExceptionHandler;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.WineryService;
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

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WineryController.class)
@Import({ObjectMapper.class, GlobalExceptionHandler.class})
@DisplayName("WineryController Integration Tests")
class WineryControllerTest {

    private final String baseURL = "/api/public";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WineryService wineryService;

    private WineryRequest wineryRequest;
    private WineryResponse wineryResponse;

    @BeforeEach
    void setUp() {
        wineryRequest = new WineryRequest("Château Margaux", "France");
        wineryResponse = new WineryResponse(1L, "Château Margaux", "France", null);
    }

    @Test
    @DisplayName("POST /api/winery - Should create winery successfully")
    void create_ShouldReturnCreatedWinery_WhenValidRequest() throws Exception {
        // Arrange
        when(wineryService.create(any(WineryRequest.class))).thenReturn(wineryResponse);

        // Act & Assert
        mockMvc.perform(post(baseURL + "/winery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wineryRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Château Margaux")))
                .andExpect(jsonPath("$.country", is("France")));

        verify(wineryService).create(any(WineryRequest.class));
    }

    @Test
    @DisplayName("POST /api/winery - Should return 400 when invalid request")
    void create_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Arrange - empty request
        WineryRequest invalidRequest = new WineryRequest("", "");

        // Act & Assert
        mockMvc.perform(post(baseURL + "/winery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(wineryService, never()).create(any());
    }

    @Test
    @DisplayName("GET /api/winery/{id} - Should return winery when exists")
    void getById_ShouldReturnWinery_WhenWineryExists() throws Exception {
        // Arrange
        Long wineryId = 1L;
        when(wineryService.getById(wineryId)).thenReturn(wineryResponse);

        // Act & Assert
        mockMvc.perform(get(baseURL + "/winery/{id}", wineryId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Château Margaux")))
                .andExpect(jsonPath("$.country", is("France")));

        verify(wineryService).getById(wineryId);
    }

    @Test
    @DisplayName("GET /api/winery/{id} - Should return 500 when winery not found")
    void getById_ShouldReturnNotFound_WhenWineryDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        when(wineryService.getById(nonExistentId))
                .thenThrow(new ResourceNotFoundException("Winery is niet gevonden"));

        // Act & Assert
        mockMvc.perform(get(baseURL + "/winery/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(wineryService).getById(nonExistentId);
    }

    @Test
    @DisplayName("PUT /api/winery/{id} - Should update winery successfully")
    void update_ShouldReturnUpdatedWinery_WhenValidRequest() throws Exception {
        // Arrange
        Long wineryId = 1L;
        WineryRequest updateRequest = new WineryRequest("Updated Name", "Italy");
        WineryResponse updatedResponse = new WineryResponse(wineryId, "Updated Name", "Italy", null);

        when(wineryService.update(any(WineryRequest.class), eq(wineryId)))
                .thenReturn(updatedResponse);

        // Act & Assert
        mockMvc.perform(put(baseURL + "/winery/{id}", wineryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.country", is("Italy")));

        verify(wineryService).update(any(WineryRequest.class), eq(wineryId));
    }

    @Test
    @DisplayName("PUT /api/winery/{id} - Should return 500 when winery not found")
    void update_ShouldReturnNotFound_WhenWineryDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        when(wineryService.update(any(WineryRequest.class), eq(nonExistentId)))
                .thenThrow(new ResourceNotFoundException("Winery is niet gevonden"));

        // Act & Assert
        mockMvc.perform(put(baseURL + "/winery/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wineryRequest)))
                .andExpect(status().isNotFound());

        verify(wineryService).update(any(WineryRequest.class), eq(nonExistentId));
    }

    @Test
    @DisplayName("DELETE /api/winery/{id} - Should delete winery successfully")
    void delete_ShouldReturnNoContent_WhenWineryExists() throws Exception {
        // Arrange
        Long wineryId = 1L;
        doNothing().when(wineryService).delete(wineryId);

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/winery/{id}", wineryId))
                .andExpect(status().isOk());

        verify(wineryService).delete(wineryId);
    }

    @Test
    @DisplayName("DELETE /api/winery/{id} - Should handle deletion of non-existent winery")
    void delete_ShouldHandleNotFound_WhenWineryDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        doThrow(new ResourceNotFoundException("Winery is niet gevonden"))
                .when(wineryService).delete(nonExistentId);

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/winery/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(wineryService).delete(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/winery - Should return list of wineries")
    void getAll_ShouldReturnListOfWineries_WhenWineriesExist() throws Exception {
        // Arrange
        WineryResponse winery1 = new WineryResponse(1L, "Château Margaux", "France", null);
        WineryResponse winery2 = new WineryResponse(2L, "Bodegas Vega Sicilia", "Spain", null);
        List<WineryResponse> wineries = Arrays.asList(winery1, winery2);

        when(wineryService.getAll()).thenReturn(wineries);

        // Act & Assert
        mockMvc.perform(get(baseURL + "/winery"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("Château Margaux")))
                .andExpect(jsonPath("$[0].country", is("France")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Bodegas Vega Sicilia")))
                .andExpect(jsonPath("$[1].country", is("Spain")));

        verify(wineryService).getAll();
    }
}
