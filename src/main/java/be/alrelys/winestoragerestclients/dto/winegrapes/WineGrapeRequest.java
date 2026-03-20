package be.alrelys.winestoragerestclients.dto.winegrapes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WineGrapeRequest {
    private BigDecimal quantity;
    private Long wineId;
    private Long grapeId;
}
