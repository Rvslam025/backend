package cl.duoc.veterinaria.clinica.repository;

import cl.duoc.veterinaria.clinica.model.CitaHistorial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaHistorialRepository extends JpaRepository<CitaHistorial, Long> {

    List<CitaHistorial> findByCitaIdOrderByRegistradoEnAscIdAsc(Long citaId);
}
