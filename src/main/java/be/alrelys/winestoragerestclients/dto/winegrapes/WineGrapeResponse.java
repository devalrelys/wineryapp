package be.alrelys.winestoragerestclients.dto.winegrapes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WineGrapeResponse {
    private long id;
    private double quantity;
    private Long wineId;
    private Long grapeId;
}
