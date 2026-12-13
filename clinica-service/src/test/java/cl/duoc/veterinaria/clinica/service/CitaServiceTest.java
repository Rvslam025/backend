package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.CitaSolicitud;
import cl.duoc.veterinaria.clinica.dto.DisponibilidadDiaRespuesta;
import cl.duoc.veterinaria.clinica.exception.AccesoDenegadoException;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.model.Cita;
import cl.duoc.veterinaria.clinica.model.CitaHistorial;
import cl.duoc.veterinaria.clinica.model.EstadoCita;
import cl.duoc.veterinaria.clinica.model.Mascota;
import cl.duoc.veterinaria.clinica.model.Servicio;
import cl.duoc.veterinaria.clinica.repository.CitaHistorialRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.MascotaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import cl.duoc.veterinaria.clinica.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    private static final ZoneId CHILE = ZoneId.of("America/Santiago");
    private static final Clock RELOJ = Clock.fixed(LocalDateTime.of(2026, 11, 2, 8, 0).atZone(CHILE).toInstant(), CHILE);
    private static final LocalDate MANANA = LocalDate.of(2026, 11, 3);

    @Mock
    private CitaRepository citas;
    @Mock
    private ServicioRepository servicios;
    @Mock
    private MascotaRepository mascotas;
    @Mock
    private CitaHistorialRepository historial;

    private CitaService citaService;

    private final UsuarioAutenticado ana = new UsuarioAutenticado(1L, "Ana", "CLIENTE");
    private final UsuarioAutenticado recepcion = new UsuarioAutenticado(5L, "Rosa", "RECEPCIONISTA");

    @BeforeEach
    void crearServicio() {
        citaService = new CitaService(citas, servicios, mascotas, historial, RELOJ);
    }

    private Servicio servicio(String codigo, String nombre, int precio) {
        Servicio s = new Servicio();
        s.setCodigo(codigo);
        s.setNombre(nombre);
        s.setPrecio(precio);
        return s;
    }

    private Mascota mascotaDe(Long duenoId) {
        Mascota m = new Mascota();
        m.setId(3L);
        m.setDuenoId(duenoId);
        m.setNombre("Luna");
        m.setEspecie("Perro");
        return m;
    }

    private Cita citaDe(Long clienteId, EstadoCita estado) {
        Cita c = new Cita();
        c.setId(10L);
        c.setClienteId(clienteId);
        c.setEstado(estado);
        c.setFecha(MANANA);
        c.setHora(LocalTime.of(10, 0));
        return c;
    }

    private Cita citaA(int hora) {
        Cita c = citaDe(2L, EstadoCita.CONFIRMADA);
        c.setHora(LocalTime.of(hora, 0));
        return c;
    }

    private CitaSolicitud solicitud(String codigo, LocalDate fecha, int hora) {
        return new CitaSolicitud(3L, codigo, fecha, LocalTime.of(hora, 0), "Control anual");
    }

    @Test
    void creaLaCitaPendienteConDuenoPrecioYComprobantePuestosPorElServidor() {
        when(servicios.findById("SV001")).thenReturn(Optional.of(servicio("SV001", "Consulta general", 15000)));
        when(mascotas.findById(3L)).thenReturn(Optional.of(mascotaDe(1L)));
        when(citas.existsByFechaAndHoraAndEstadoIn(eq(MANANA), eq(LocalTime.of(10, 0)), any())).thenReturn(false);
        when(citas.saveAndFlush(any(Cita.class))).thenAnswer(invocacion -> {
            Cita guardada = invocacion.getArgument(0);
            guardada.setId(15L);
            return guardada;
        });

        Cita cita = citaService.crear(solicitud("sv001", MANANA, 10), ana);

        assertEquals(EstadoCita.PENDIENTE, cita.getEstado());
        assertEquals(15000, cita.getPrecio());
        assertEquals(1L, cita.getClienteId());
        assertEquals("Luna", cita.getMascota());
        assertEquals("VSM-000015", cita.getComprobante());
        verify(historial).save(any(CitaHistorial.class));
    }

    @Test
    void urgenciaFueraDeHorarioSumaElRecargo() {
        when(servicios.findById("SV002")).thenReturn(Optional.of(servicio("SV002", "Consulta urgencia", 25000)));
        when(mascotas.findById(3L)).thenReturn(Optional.of(mascotaDe(1L)));
        when(citas.existsByFechaAndHoraAndEstadoIn(any(), any(), any())).thenReturn(false);
        when(citas.saveAndFlush(any(Cita.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Cita cita = citaService.crear(solicitud("SV002", MANANA, 20), ana);

        assertEquals(35000, cita.getPrecio());
    }

    @Test
    void horarioOcupadoDa409YNoGuarda() {
        when(servicios.findById("SV001")).thenReturn(Optional.of(servicio("SV001", "Consulta general", 15000)));
        when(mascotas.findById(3L)).thenReturn(Optional.of(mascotaDe(1L)));
        when(citas.existsByFechaAndHoraAndEstadoIn(any(), any(), any())).thenReturn(true);

        assertThrows(ConflictoException.class, () -> citaService.crear(solicitud("SV001", MANANA, 10), ana));
        verify(citas, never()).saveAndFlush(any());
    }

    @Test
    void noSePuedePedirCitaParaLaMascotaDeOtroDueno() {
        when(servicios.findById("SV001")).thenReturn(Optional.of(servicio("SV001", "Consulta general", 15000)));
        when(mascotas.findById(3L)).thenReturn(Optional.of(mascotaDe(2L)));

        assertThrows(AccesoDenegadoException.class, () -> citaService.crear(solicitud("SV001", MANANA, 10), ana));
        verify(citas, never()).saveAndFlush(any());
    }

    @Test
    void servicioNormalNoSeAgendaDespuesDeLas19() {
        when(servicios.findById("SV001")).thenReturn(Optional.of(servicio("SV001", "Consulta general", 15000)));

        assertThrows(DatosInvalidosException.class, () -> citaService.crear(solicitud("SV001", MANANA, 20), ana));
    }

    @Test
    void noSeAgendaEnElPasado() {
        when(servicios.findById("SV001")).thenReturn(Optional.of(servicio("SV001", "Consulta general", 15000)));
        LocalDate ayer = LocalDate.of(2026, 11, 1);

        assertThrows(DatosInvalidosException.class, () -> citaService.crear(solicitud("SV001", ayer, 10), ana));
    }

    @Test
    void clienteNoPuedeVerLaCitaDeOtroCambiandoElId() {
        when(citas.findById(10L)).thenReturn(Optional.of(citaDe(2L, EstadoCita.PENDIENTE)));

        assertThrows(AccesoDenegadoException.class, () -> citaService.ver(10L, ana));
    }

    @Test
    void recepcionPuedeVerCualquierCita() {
        when(citas.findById(10L)).thenReturn(Optional.of(citaDe(2L, EstadoCita.PENDIENTE)));

        assertEquals(10L, citaService.ver(10L, recepcion).getId());
    }

    @Test
    void noSePuedeConfirmarUnaCitaCancelada() {
        when(citas.findById(10L)).thenReturn(Optional.of(citaDe(1L, EstadoCita.CANCELADA)));

        assertThrows(ConflictoException.class, () -> citaService.confirmar(10L, recepcion));
    }

    @Test
    void elDuenoAceptaElHorarioPropuestoYQuedaEnElHistorial() {
        when(citas.findById(10L)).thenReturn(Optional.of(citaDe(1L, EstadoCita.REPROGRAMADA)));
        when(citas.save(any(Cita.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Cita cita = citaService.aceptar(10L, ana);

        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());
        verify(historial).save(any(CitaHistorial.class));
    }

    @Test
    void soloSePuedeAceptarUnaCitaReprogramada() {
        when(citas.findById(10L)).thenReturn(Optional.of(citaDe(1L, EstadoCita.PENDIENTE)));

        assertThrows(ConflictoException.class, () -> citaService.aceptar(10L, ana));
    }

    @Test
    void recepcionNoPuedeVerElHistorialDeUnUsuario() {
        assertThrows(AccesoDenegadoException.class, () -> citaService.listarTodas(null, 1L, recepcion));
        verify(citas, never()).findByClienteIdOrderByFechaAscHoraAsc(any());
    }

    @Test
    void laDisponibilidadDescuentaLasHorasOcupadas() {
        when(citas.findByFechaAndEstadoIn(eq(MANANA), any())).thenReturn(List.of(citaA(10)));

        List<String> libres = citaService.disponibilidad(MANANA, null);

        assertEquals(7, libres.size());
        assertFalse(libres.contains("10:00"));
    }

    @Test
    void unDiaConTresBloquesOMenosLibresEsCritico() {
        when(citas.findByFechaAndEstadoIn(any(), any())).thenReturn(List.of());
        when(citas.findByFechaAndEstadoIn(eq(MANANA), any()))
                .thenReturn(List.of(citaA(9), citaA(10), citaA(11), citaA(12), citaA(15)));

        List<DisponibilidadDiaRespuesta> dias = citaService.criticos();

        assertEquals(7, dias.size());
        assertFalse(dias.get(0).critico());
        assertTrue(dias.get(1).critico());
        assertEquals(3, dias.get(1).libres());
    }
}
