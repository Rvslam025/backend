package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.ConteoRespuesta;
import cl.duoc.veterinaria.clinica.dto.ReporteRespuesta;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.repository.AtencionRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReporteService {

    private static final int MAXIMO_DIAS = 366;

    private final AtencionRepository atenciones;
    private final MascotaRepository mascotas;
    private final CitaRepository citas;

    public ReporteService(AtencionRepository atenciones, MascotaRepository mascotas, CitaRepository citas) {
        this.atenciones = atenciones;
        this.mascotas = mascotas;
        this.citas = citas;
    }

    @Transactional(readOnly = true)
    public ReporteRespuesta atenciones(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        return new ReporteRespuesta(desde.toString(), hasta.toString(),
                atenciones.countByFechaBetween(desde, hasta),
                convertir(atenciones.contarPorDia(desde, hasta)),
                convertir(atenciones.contarPorEspecie(desde, hasta)));
    }

    @Transactional(readOnly = true)
    public ReporteRespuesta pacientesNuevos(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        return new ReporteRespuesta(desde.toString(), hasta.toString(),
                mascotas.countByFechaRegistroBetween(desde, hasta),
                convertir(mascotas.contarNuevasPorDia(desde, hasta)),
                convertir(mascotas.contarNuevasPorEspecie(desde, hasta)));
    }

    @Transactional(readOnly = true)
    public ReporteRespuesta citas(LocalDate desde, LocalDate hasta) {
        validarPeriodo(desde, hasta);
        List<ConteoRespuesta> porEstado = convertir(citas.contarPorEstado(desde, hasta)).stream()
                .map(c -> new ConteoRespuesta(c.etiqueta().toLowerCase(), c.cantidad()))
                .toList();
        return new ReporteRespuesta(desde.toString(), hasta.toString(),
                citas.countByFechaBetween(desde, hasta),
                convertir(citas.contarPorDia(desde, hasta)),
                porEstado);
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new DatosInvalidosException("Indica las fechas desde y hasta");
        }
        if (hasta.isBefore(desde)) {
            throw new DatosInvalidosException("La fecha hasta no puede ser anterior a la fecha desde");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) > MAXIMO_DIAS) {
            throw new DatosInvalidosException("El período puede ser de hasta un año");
        }
    }

    private List<ConteoRespuesta> convertir(List<Object[]> filas) {
        return filas.stream().map(ConteoRespuesta::desde).toList();
    }
}
