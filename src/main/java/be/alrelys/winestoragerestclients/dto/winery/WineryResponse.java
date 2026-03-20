package be.alrelys.winestoragerestclients.dto.winery;

import be.alrelys.winestoragerestclients.dto.wine.WineResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WineryResponse {
    private Long id;
    private String name;
    private String country;
    private List<WineResponse> wines;
}
