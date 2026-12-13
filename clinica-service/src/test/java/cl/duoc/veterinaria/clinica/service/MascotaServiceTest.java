package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.MascotaSolicitud;
import cl.duoc.veterinaria.clinica.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    private static final ZoneId CHILE = ZoneId.of("America/Santiago");
    private static final Clock RELOJ = Clock.fixed(LocalDateTime.of(2026, 11, 2, 8, 0).atZone(CHILE).toInstant(), CHILE);

    @Mock
    private MascotaRepository mascotas;
    @Mock
    private CitaRepository citas;

    private MascotaService mascotaService;

    private final UsuarioAutenticado ana = new UsuarioAutenticado(1L, "Ana", "CLIENTE");
    private final UsuarioAutenticado recepcion = new UsuarioAutenticado(5L, "Rosa", "RECEPCIONISTA");

    @BeforeEach
    void crearServicio() {
        mascotaService = new MascotaService(mascotas, citas, RELOJ);
    }

    private MascotaSolicitud solicitud(LocalDate nacimiento, Long duenoId, String duenoNombre) {
        return new MascotaSolicitud("Luna", "Perro", "Mestiza", "Hembra", nacimiento, new BigDecimal("12.5"),
                null, duenoId, duenoNombre);
    }

    private Mascota mascota(Long id, String nombre, Long duenoId, String duenoNombre) {
        Mascota m = new Mascota();
        m.setId(id);
        m.setNombre(nombre);
        m.setDuenoId(duenoId);
        m.setDuenoNombre(duenoNombre);
        return m;
    }

    @Test
    void elDuenoRegistraLaMascotaASuNombreAunqueEnvieOtroDueno() {
        when(mascotas.save(any(Mascota.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Mascota creada = mascotaService.crear(solicitud(LocalDate.of(2022, 5, 10), 99L, "Otro"), ana);

        assertEquals(1L, creada.getDuenoId());
        assertEquals("Ana", creada.getDuenoNombre());
        assertEquals(LocalDate.of(2026, 11, 2), creada.getFechaRegistro());
    }

    @Test
    void recepcionDebeIndicarElDuenoDeLaFicha() {
        assertThrows(DatosInvalidosException.class,
                () -> mascotaService.crear(solicitud(LocalDate.of(2022, 5, 10), null, null), recepcion));
        verify(mascotas, never()).save(any());
    }

    @Test
    void noSeAceptaUnaFechaDeNacimientoFutura() {
        assertThrows(DatosInvalidosException.class,
                () -> mascotaService.crear(solicitud(LocalDate.of(2027, 1, 1), null, null), ana));
    }

    @Test
    void elDuenoNoPuedeVerLaMascotaDeOtro() {
        when(mascotas.findById(7L)).thenReturn(Optional.of(mascota(7L, "Toby", 2L, "Pedro")));

        assertThrows(AccesoDenegadoException.class, () -> mascotaService.ver(7L, ana));
    }

    @Test
    void recepcionBuscaPorNombreDeLaMascotaODelDueno() {
        when(mascotas.findAllByOrderByNombre()).thenReturn(List.of(
                mascota(1L, "Luna", 1L, "Ana"), mascota(2L, "Toby", 2L, "Pedro"), mascota(3L, "Michi", 3L, "Anabel")));

        List<Mascota> encontradas = mascotaService.listarTodas("ana");

        assertEquals(List.of("Luna", "Michi"), encontradas.stream().map(Mascota::getNombre).toList());
    }
}
