package be.alrelys.winestoragerestclients.repository;

import be.alrelys.winestoragerestclients.entity.Grape;
import be.alrelys.winestoragerestclients.entity.Wine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GrapeRepository extends JpaRepository<Grape, Long> {
}
