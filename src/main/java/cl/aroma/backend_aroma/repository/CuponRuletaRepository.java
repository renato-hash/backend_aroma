package cl.aroma.backend_aroma.repository;

import cl.aroma.backend_aroma.entity.CuponRuleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CuponRuletaRepository extends JpaRepository<CuponRuleta, Long> {
    Optional<CuponRuleta> findByUsuarioEmailIgnoreCase(String usuarioEmail);
    Optional<CuponRuleta> findByCodigoIgnoreCase(String codigo);
}