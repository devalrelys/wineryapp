package be.alrelys.winestoragerestclients.dto.wine;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WineRequest {

    @Schema(description = "Name of the wine", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "{wine.name.notBlank}")
    private String name;

    @Schema(description = "Vintage year of the wine", example = "2020")
    @Min(value = 0, message = "{wine.vintage.min}")
    @Max(value = 2100, message = "{wine.vintage.max}")
    private Integer vintage;

    @Schema(description = "Price of the wine", requiredMode = Schema.RequiredMode.REQUIRED, example = "19.99")
    @Positive
    @NotNull(message = "{wine.price.notNull}")
    private BigDecimal price;

    @Schema(description = "ID of the associated winery", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @Positive
    @NotNull(message = "{wine.wineryId.notNull}")
    private Long wineryID;
}
