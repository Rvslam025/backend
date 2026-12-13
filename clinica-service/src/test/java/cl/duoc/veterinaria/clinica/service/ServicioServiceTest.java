package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.ServicioSolicitud;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.model.Categoria;
import cl.duoc.veterinaria.clinica.model.Servicio;
import cl.duoc.veterinaria.clinica.repository.CategoriaRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicios;
    @Mock
    private CitaRepository citas;
    @Mock
    private CategoriaRepository categorias;

    private ServicioService servicioService;

    @BeforeEach
    void crearServicio() {
        servicioService = new ServicioService(servicios, citas, categorias);
    }

    private Categoria categoria(int id, String nombre, boolean activa) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setActiva(activa);
        return c;
    }

    @Test
    void codigoRepetidoDa409() {
        when(servicios.existsById("SV001")).thenReturn(true);
        var solicitud = new ServicioSolicitud("sv001", 1, "Otra consulta", "Perro", "30 min", 15000, "", false);

        assertThrows(ConflictoException.class, () -> servicioService.crear(solicitud));
        verify(servicios, never()).save(any());
    }

    @Test
    void noSeEliminaUnServicioConCitas() {
        Servicio consulta = new Servicio();
        consulta.setCodigo("SV001");
        consulta.setNombre("Consulta general");
        when(servicios.findById("SV001")).thenReturn(Optional.of(consulta));
        when(citas.existsByServicioCodigo("SV001")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicioService.eliminar("SV001"));
        verify(servicios, never()).delete(any());
    }

    @Test
    void creaElServicioConLaCategoriaDeLaBase() {
        when(servicios.existsById("SV007")).thenReturn(false);
        when(categorias.findById(1)).thenReturn(Optional.of(categoria(1, "Consultas", true)));
        when(servicios.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        var solicitud = new ServicioSolicitud("sv007", 1, "Control geriátrico", "Perro", "30 min", 16000, null, true);

        Servicio creado = servicioService.crear(solicitud);

        assertEquals("SV007", creado.getCodigo());
        assertEquals("Consultas", creado.getCategoria().getNombre());
        assertTrue(creado.isDestacado());
    }

    @Test
    void noSeAsignaUnaCategoriaDesactivada() {
        when(servicios.existsById("SV007")).thenReturn(false);
        when(categorias.findById(9)).thenReturn(Optional.of(categoria(9, "Antigua", false)));
        var solicitud = new ServicioSolicitud("SV007", 9, "Servicio", "Perro", "30 min", 10000, "", false);

        assertThrows(DatosInvalidosException.class, () -> servicioService.crear(solicitud));
        verify(servicios, never()).save(any());
    }
}
