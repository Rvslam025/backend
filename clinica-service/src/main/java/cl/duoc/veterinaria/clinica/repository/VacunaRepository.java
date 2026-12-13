package cl.duoc.veterinaria.clinica.repository;

import cl.duoc.veterinaria.clinica.model.Vacuna;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface VacunaRepository extends JpaRepository<Vacuna, Long> {

    List<Vacuna> findByMascotaIdOrderByFechaVencimientoDesc(Long mascotaId);

    List<Vacuna> findByFechaVencimientoBetweenOrderByFechaVencimiento(LocalDate desde, LocalDate hasta);

    List<Vacuna> findByMascotaDuenoIdAndFechaVencimientoBetweenOrderByFechaVencimiento(Long duenoId,
                                                                                       LocalDate desde,
                                                                                       LocalDate hasta);
}
