package be.alrelys.winestoragerestclients.repository;

import be.alrelys.winestoragerestclients.entity.Winery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WineryRepository extends JpaRepository<Winery, Long> {
}
