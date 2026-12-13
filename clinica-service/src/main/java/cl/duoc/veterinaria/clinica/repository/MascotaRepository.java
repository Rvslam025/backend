package cl.duoc.veterinaria.clinica.repository;

import cl.duoc.veterinaria.clinica.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {

    List<Mascota> findByDuenoIdOrderByNombre(Long duenoId);

    List<Mascota> findAllByOrderByNombre();

    long countByFechaRegistroBetween(LocalDate desde, LocalDate hasta);

    @Query("select m.fechaRegistro, count(m) from Mascota m where m.fechaRegistro between :desde and :hasta "
            + "group by m.fechaRegistro order by m.fechaRegistro")
    List<Object[]> contarNuevasPorDia(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select m.especie, count(m) from Mascota m where m.fechaRegistro between :desde and :hasta "
            + "group by m.especie order by count(m) desc")
    List<Object[]> contarNuevasPorEspecie(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
