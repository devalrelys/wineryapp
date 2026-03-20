package be.alrelys.winestoragerestclients.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Wine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer vintage;
    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "winery_id")
    private Winery winery;

    @OneToMany(mappedBy = "wine", fetch = FetchType.LAZY)
    private List<WineGrape> grapes = new ArrayList<>();
}
