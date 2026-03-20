package be.alrelys.winestoragerestclients.dto.grape;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Schema(description = "Represents a grape variety Request")
public class GrapeRequest {
    @Schema(description = "The name of the grape", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "{grape.name.notBlank}")
    private String name;

    @Schema(description = "The family of the grape", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "{grape.family.notBlank}")
    private String family;
}
