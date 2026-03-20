package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.exception.GlobalExceptionHandler;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.GrapeService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GrapeController.class)
@Import({ObjectMapper.class, GlobalExceptionHandler.class})
@DisplayName("GrapeController Integration Tests")
public class GrapeControllerTest {

    private final String baseURL = "/api/public";
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GrapeService grapeService;
    @Autowired
    private ObjectMapper objectMapper;
    private GrapeRequest grapeRequest;
    private GrapeResponse grapeResponse;
    private GrapeRequest invalidGrapeRequest;
    private GrapeRequest nullNameRequest;
    private GrapeRequest nullFamilyRequest;

    @BeforeEach
    void setUp() {
        grapeRequest = new GrapeRequest("Pinot Bianco", "Pinot");
        grapeResponse = new GrapeResponse(1L, "Pinot Bianco", "Pinot");
        invalidGrapeRequest = new GrapeRequest("", "");
        nullNameRequest = new GrapeRequest(null, "Pinot");
        nullFamilyRequest = new GrapeRequest("Pinot Bianco", null);
    }

    /**
     * Test case: Successful creation of a grape.
     * Ensures that when a valid request is sent, the controller properly processes it and returns the expected response.
     */
    @Test
    void testCreate_ValidRequest_SuccessfulCreation() throws Exception {
        // Arrange
        when(grapeService.create(any(GrapeRequest.class))).thenReturn(grapeResponse);

        // Act & Assert
        mockMvc.perform(post(baseURL + "/grape")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(grapeRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Pinot Bianco"))
                .andExpect(jsonPath("$.family").value("Pinot"));

        verify(grapeService).create(any(GrapeRequest.class));
    }

    /**
     * Test case: Attempted creation with invalid input.
     * Ensures that the controller correctly handles validation errors when the request is invalid.
     */
    @Test
    void testCreate_InvalidRequest_ValidationError() throws Exception {
        // Act & Assert
        mockMvc.perform(post(baseURL + "/grape")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidGrapeRequest)))
                .andExpect(status().isBadRequest());

        verify(grapeService, never()).create(any());
    }

    /**
     * Test case: ResourceNotFoundException thrown by the service.
     * Ensures that the controller handles service-level exceptions correctly.
     */
    @Test
    void testCreate_ServiceThrowsResourceNotFoundException() throws Exception {
        // Arrange
        Long nonExistingId = 999L;
        when(grapeService.getById(nonExistingId)).thenThrow(new ResourceNotFoundException("Winery is niet gevonden."));

        // Act & Assert
        mockMvc.perform(get(baseURL + "/grape/{id}", nonExistingId)).andExpect(status().isNotFound());
    }

    /**
     * Test case: Attempted creation with null 'name' field.
     * Ensures that the controller returns a Bad Request status.
     */
    @Test
    void testCreate_NullNameField_BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(post(baseURL + "/grape")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nullNameRequest)))
                .andExpect(status().isBadRequest());

        verify(grapeService, never()).create(any());
    }

    /**
     * Test case: Attempted creation with null 'family' field.
     * Ensures that the controller returns a Bad Request status.
     */
    @Test
    void testCreate_NullFamilyField_BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(post(baseURL + "/grape")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nullFamilyRequest)))
                .andExpect(status().isBadRequest());

        verify(grapeService, never()).create(any());
    }

    @Test
    void tesGetAll_shouldReturnListOfGrapes() throws Exception {
        GrapeResponse grape1 = new GrapeResponse(1L, "Pinot Bianco", "Pinot");
        GrapeResponse grape2 = new GrapeResponse(2L, "Pinot Grigio", "Pinot");
        List<GrapeResponse> grapes = Arrays.asList(grape1, grape2);

        when(grapeService.getAll()).thenReturn(grapes);

        mockMvc.perform(get(baseURL + "/grape"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Pinot Bianco")))
                .andExpect(jsonPath("$[1].name", is("Pinot Grigio")));

        verify(grapeService).getAll();
    }

    @Test
    @DisplayName("DELETE /api/grape/{id} - Should handle deletion of grape")
    void delete_ShouldHandleInternalServerError_WhenGrapeDoesExist() throws Exception {
        // Arrange
        Long existentId = 1L;

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/grape/{id}", existentId))
                .andExpect(status().isOk());

        verify(grapeService).delete(existentId);
    }

    @Test
    @DisplayName("DELETE /api/grape/{id} - Should handle deletion of non existing grape")
    void delete_ShouldHandleInternalServerError_WhenGrapeDoesNotExist() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        doThrow(new ResourceNotFoundException("Grape is niet gevonden."))
                .when(grapeService).delete(nonExistentId);

        // Act & Assert
        mockMvc.perform(delete(baseURL + "/grape/{id}", nonExistentId))
                .andExpect(status().isNotFound());

        verify(grapeService).delete(nonExistentId);
    }

    @Test
    @DisplayName("PUT /api/grape/{id} - Should update grape successfully")
    void update_ShouldReturnUpdatedGrape_WhenValidRequest() throws Exception {
        // Arrange
        Long grapeId = 1L;
        GrapeRequest updateRequest = new GrapeRequest("Pinot Bianco", "Pinot");
        GrapeResponse updatedResponse = new GrapeResponse(1L, "Pinot Bianco", "Pinot");

        when(grapeService.update(eq(grapeId), any(GrapeRequest.class)))
                .thenReturn(updatedResponse);

        // Act & Assert
        mockMvc.perform(put(baseURL + "/grape/{id}", grapeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Pinot Bianco")))
                .andExpect(jsonPath("$.family", is("Pinot")));

        verify(grapeService).update(eq(grapeId), any(GrapeRequest.class));
    }

}
