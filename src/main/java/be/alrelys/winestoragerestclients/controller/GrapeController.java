package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.grape.GrapeRequest;
import be.alrelys.winestoragerestclients.dto.grape.GrapeResponse;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.GrapeService;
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
@RequestMapping("/api/public/grape")
@RequiredArgsConstructor
@Validated
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Validation failed",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "404", description = "Grape not found",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
})
public class GrapeController {

    private final GrapeService grapeService;

    @Operation(summary = "Create a new Grape.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grape succesfully created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = GrapeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed ",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
            @ApiResponse(responseCode = "404", description = "Grape not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PostMapping
    public ResponseEntity<GrapeResponse> create(@RequestBody @Valid GrapeRequest request) {
        return ResponseEntity.ok(grapeService.create(request));
    }

    @Operation(summary = "Get grape by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grape found.",
                    content = @Content(schema = @Schema(implementation = GrapeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Grape not found",
                    content = @Content(schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<GrapeResponse> getByID(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(grapeService.getById(id));
    }

    @Operation(summary = "update grape with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grape updated.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = GrapeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Grape not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<GrapeResponse> update(@PathVariable Long id, @RequestBody @Valid GrapeRequest request) throws ResourceNotFoundException {
        return ResponseEntity.ok(grapeService.update(id, request));
    }

    @Operation(summary = "get all grapes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get all grapes.",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = GrapeResponse.class), arraySchema = @Schema(description = "List of GrapeResponse objects")))),
            @ApiResponse(responseCode = "404", description = "Grape not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping
    public ResponseEntity<List<GrapeResponse>> getAll() {
        return ResponseEntity.ok(grapeService.getAll());
    }

    @Operation(summary = "delete grape with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grape deleted.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = GrapeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Grape not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) throws ResourceNotFoundException {
        grapeService.delete(id);
    }

}
