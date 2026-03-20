package be.alrelys.winestoragerestclients.repository;

import be.alrelys.winestoragerestclients.entity.Wine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WineRepository extends JpaRepository<Wine, Long> {

}
