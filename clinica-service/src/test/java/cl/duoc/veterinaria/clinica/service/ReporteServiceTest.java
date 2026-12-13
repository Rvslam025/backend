package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.ReporteRespuesta;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.model.EstadoCita;
import cl.duoc.veterinaria.clinica.repository.AtencionRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 11, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    @Mock
    private AtencionRepository atenciones;
    @Mock
    private MascotaRepository mascotas;
    @Mock
    private CitaRepository citas;

    private ReporteService reporteService;

    @BeforeEach
    void crearServicio() {
        reporteService = new ReporteService(atenciones, mascotas, citas);
    }

    @Test
    void elReporteDeAtencionesUsaLasConsultasDeLaBase() {
        when(atenciones.countByFechaBetween(DESDE, HASTA)).thenReturn(3L);
        when(atenciones.contarPorDia(DESDE, HASTA)).thenReturn(List.<Object[]>of(
                new Object[]{LocalDate.of(2026, 11, 5), 2L}, new Object[]{LocalDate.of(2026, 11, 9), 1L}));
        when(atenciones.contarPorEspecie(DESDE, HASTA)).thenReturn(List.<Object[]>of(new Object[]{"Perro", 3L}));

        ReporteRespuesta reporte = reporteService.atenciones(DESDE, HASTA);

        assertEquals(3, reporte.total());
        assertEquals("2026-11-05", reporte.porDia().get(0).etiqueta());
        assertEquals(2, reporte.porDia().get(0).cantidad());
        assertEquals("Perro", reporte.detalle().get(0).etiqueta());
    }

    @Test
    void elReporteDeCitasEntregaLosEstadosEnMinusculas() {
        when(citas.countByFechaBetween(DESDE, HASTA)).thenReturn(4L);
        when(citas.contarPorDia(DESDE, HASTA)).thenReturn(List.of());
        when(citas.contarPorEstado(DESDE, HASTA)).thenReturn(List.<Object[]>of(new Object[]{EstadoCita.CONFIRMADA, 4L}));

        ReporteRespuesta reporte = reporteService.citas(DESDE, HASTA);

        assertEquals("confirmada", reporte.detalle().get(0).etiqueta());
    }

    @Test
    void unPeriodoInvertidoDa400() {
        assertThrows(DatosInvalidosException.class, () -> reporteService.pacientesNuevos(HASTA, DESDE));
        verifyNoInteractions(mascotas);
    }
}
