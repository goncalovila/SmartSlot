package ua.ies.smartslot.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Floor {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank
    private String name;

    @ManyToOne
    @JoinColumn(name = "park_id")
    private Park park;

    @OneToMany(mappedBy = "floor", cascade = CascadeType.ALL)
    private List<Section> sections;

    public Floor(@NotBlank String name, Park park) {
        this.name = name;
        this.park= park;
        this.sections= new ArrayList<>();
    }

    public void addSection(Section section){
        sections.add(section);
        section.setFloor(this);
    }
}
