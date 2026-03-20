package be.alrelys.winestoragerestclients.controller;

import be.alrelys.winestoragerestclients.dto.winery.WineryRequest;
import be.alrelys.winestoragerestclients.dto.winery.WineryResponse;
import be.alrelys.winestoragerestclients.exception.ResourceNotFoundException;
import be.alrelys.winestoragerestclients.service.WineryService;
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
@RequestMapping("/api/public/winery")
@RequiredArgsConstructor
@Validated
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Validation failed",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "404", description = "Winery not found",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",
                content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
})
public class WineryController {
    private final WineryService wineryService;

    @Operation(summary = "Create a new Winery.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Winery succesfully created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed ",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError"))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PostMapping
    public ResponseEntity<WineryResponse> create(@RequestBody @Valid WineryRequest request) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineryService.create(request));
    }

    @Operation(summary = "Get winery by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Winery found.",
                    content = @Content(schema = @Schema(implementation = WineryResponse.class))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<WineryResponse> getByID(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineryService.getById(id));
    }

    @Operation(summary = "update winery with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Winery updated.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineryResponse.class))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<WineryResponse> update(@PathVariable Long id, @RequestBody @Valid WineryRequest request) throws ResourceNotFoundException {
        return ResponseEntity.ok(wineryService.update(request, id));
    }

    @Operation(summary = "get all wineries.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Get all wineries.",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = WineryResponse.class), arraySchema = @Schema(description = "List of WineryResponse objects")))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @GetMapping
    public ResponseEntity<List<WineryResponse>> getAll() {
        return ResponseEntity.ok(wineryService.getAll());
    }

    @Operation(summary = "delete winery with ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Winery deleted.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = WineryResponse.class))),
            @ApiResponse(responseCode = "404", description = "Winery not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(ref = "#/components/schemas/ApiError")))
    })
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) throws ResourceNotFoundException {
        wineryService.delete(id);
    }
}

