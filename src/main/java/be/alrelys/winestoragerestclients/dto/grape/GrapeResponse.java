package be.alrelys.winestoragerestclients.dto.grape;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Schema(description = "Represents a grape variety response")
public class GrapeResponse {
    @Schema(description = "Unique identifier", example = "1")
    private Long id;

    @Schema(description = "Name of the grape variety", example = "Cabernet Sauvignon")
    private String name;

    @Schema(description = "Family of the grape variety", example = "Red")
    private String family;
}
