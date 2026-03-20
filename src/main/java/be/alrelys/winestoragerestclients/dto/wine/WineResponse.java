package be.alrelys.winestoragerestclients.dto.wine;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Represents a wine response")
public class WineResponse {

    @Schema(description = "Unique identifier of the wine", example = "1")
    private Long id;

    @Schema(description = "Name of the wine", example = "Château Margaux")
    private String name;

    @Schema(description = "Vintage year", example = "2018")
    private Integer vintage;

    @Schema(description = "Price of the wine", example = "49.99")
    private BigDecimal price;
}
