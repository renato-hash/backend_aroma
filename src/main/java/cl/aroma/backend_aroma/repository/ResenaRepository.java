package cl.aroma.backend_aroma.repository;

import cl.aroma.backend_aroma.entity.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByProductoIdOrderByIdDesc(Long productoId);
    boolean existsByProductoIdAndEmailIgnoreCase(Long productoId, String email);
}