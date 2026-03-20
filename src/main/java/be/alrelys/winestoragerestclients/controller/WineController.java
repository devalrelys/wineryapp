package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.wine.WineRequest;
import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeRequest;
import be.alrelys.winestoragerestclients.dto.winegrapes.WineGrapeResponse;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.WineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/wines")
@RequiredArgsConstructor
@Validated
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Validation failed",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "404", description = "Wine not found",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
})
public class WineController {
    private final WineService wineService;

    @Operation(summary = "Create a new Wine.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wine successfully created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PostMapping
    public ResponseEntity<WineResponse> create(@RequestBody @Valid WineRequest request) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineService.create(request));
    }

    @Operation(summary = "Get wine by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wine found.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineResponse.class))),
            @ApiResponse(responseCode = "404", description = "Wine not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<WineResponse> getByID(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineService.getById(id));
    }

    @Operation(summary = "Update wine with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wine updated.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineResponse.class))),
            @ApiResponse(responseCode = "404", description = "Wine not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<WineResponse> update(@PathVariable Long id, @RequestBody @Valid WineRequest request) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineService.update(request, id));
    }

    @Operation(summary = "Get all wines.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get all wines.",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = WineResponse.class), arraySchema = @Schema(description = "List of WineResponse objects")))),
            @ApiResponse(responseCode = "404", description = "Wine not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping
    public ResponseEntity<List<WineResponse>> getAll() {
        return ResponseEntity.ok(wineService.getAll());
    }

    @Operation(summary = "Delete wine with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wine deleted.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineResponse.class))),
            @ApiResponse(responseCode = "404", description = "Wine not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) throws ResourceNotFoundException {
        wineService.delete(id);
    }

    @Operation(summary = "Add a Grape to a wine with ID.")
    @PutMapping("/{id}/grape")
    public ResponseEntity<WineResponse> addGrape(@PathVariable Long id, @RequestBody @Valid List<WineGrapeRequest> wineGrapeRequest) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineService.addGrape(id, wineGrapeRequest));
    }

    @Operation(summary = "Get a list of grapes for a wine with ID.")
    @GetMapping("/{id}/grape")
    public ResponseEntity<List<WineGrapeResponse>> getGrapes(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineService.getGrapes(id));
    }
}
