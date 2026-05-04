package ua.ies.smartslot.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.ies.smartslot.model.Section;

public interface SectionRepository extends JpaRepository<Section, Long> {

    Section findByIdAndFloorParkId(Long sectionId, Long parkId);
}