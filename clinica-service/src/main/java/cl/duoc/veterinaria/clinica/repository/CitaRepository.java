package cl.duoc.veterinaria.clinica.repository;

import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.model.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByClienteIdOrderByFechaAscHoraAsc(Long clienteId);

    List<Cita> findAllByOrderByFechaAscHoraAsc();

    List<Cita> findByEstadoOrderByFechaAscHoraAsc(EstadoCita estado);

    
    boolean existsByFechaAndHoraAndEstadoIn(LocalDate fecha, LocalTime hora, Collection<EstadoCita> estados);

    
    boolean existsByFechaAndHoraAndEstadoInAndIdNot(LocalDate fecha, LocalTime hora,
                                                    Collection<EstadoCita> estados, Long id);

    boolean existsByServicioCodigo(String codigo);

    List<Cita> findByFechaAndEstadoIn(LocalDate fecha, Collection<EstadoCita> estados);

    List<Cita> findByPacienteIdOrderByFechaDescHoraDesc(Long mascotaId);

    @Query("select c.estado, count(c) from Cita c where c.fecha between :desde and :hasta "
            + "group by c.estado order by count(c) desc")
    List<Object[]> contarPorEstado(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select c.fecha, count(c) from Cita c where c.fecha between :desde and :hasta "
            + "group by c.fecha order by c.fecha")
    List<Object[]> contarPorDia(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    long countByFechaBetween(LocalDate desde, LocalDate hasta);
}
