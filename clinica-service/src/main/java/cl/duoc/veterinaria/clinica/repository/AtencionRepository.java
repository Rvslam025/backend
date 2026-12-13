package cl.duoc.veterinaria.clinica.repository;

import cl.duoc.veterinaria.clinica.model.Atencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {

    List<Atencion> findByMascotaIdOrderByFechaDescIdDesc(Long mascotaId);

    long countByFechaBetween(LocalDate desde, LocalDate hasta);

    @Query("select a.fecha, count(a) from Atencion a where a.fecha between :desde and :hasta "
            + "group by a.fecha order by a.fecha")
    List<Object[]> contarPorDia(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select a.mascota.especie, count(a) from Atencion a where a.fecha between :desde and :hasta "
            + "group by a.mascota.especie order by count(a) desc")
    List<Object[]> contarPorEspecie(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
