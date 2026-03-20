package be.alrelys.winestoragerestclients.dto.winery;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WineryRequest {

    @NotBlank(message = "{winery.name.notBlank}")
    private String name;

    @NotBlank(message = "{winery.country.notBlank}")
    private String country;
}
