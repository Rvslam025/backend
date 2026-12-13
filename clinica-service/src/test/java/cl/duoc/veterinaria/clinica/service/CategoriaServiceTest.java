package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.CategoriaSolicitud;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Categoria;
import cl.duoc.veterinaria.clinica.repository.CategoriaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categorias;
    @Mock
    private ServicioRepository servicios;

    private CategoriaService categoriaService;

    @BeforeEach
    void crearServicio() {
        categoriaService = new CategoriaService(categorias, servicios);
    }

    private Categoria categoria(int id, String nombre) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    @Test
    void creaLaCategoriaSinEspaciosSobrantes() {
        when(categorias.existsByNombreIgnoreCase("Peluquería")).thenReturn(false);
        when(categorias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        Categoria creada = categoriaService.crear(new CategoriaSolicitud("  Peluquería ", " Baño y corte ", null));

        assertEquals("Peluquería", creada.getNombre());
        assertEquals("Baño y corte", creada.getDescripcion());
    }

    @Test
    void nombreRepetidoDa409() {
        when(categorias.existsByNombreIgnoreCase("Vacunación")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> categoriaService.crear(new CategoriaSolicitud("Vacunación", "", null)));
        verify(categorias, never()).save(any());
    }

    @Test
    void alEditarNoChocaConsigoMisma() {
        when(categorias.findById(2)).thenReturn(Optional.of(categoria(2, "Vacunacion")));
        when(categorias.existsByNombreIgnoreCaseAndIdNot("Vacunación", 2)).thenReturn(false);
        when(categorias.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        Categoria editada = categoriaService.actualizar(2, new CategoriaSolicitud("Vacunación", "Refuerzos", false));

        assertEquals("Vacunación", editada.getNombre());
        assertFalse(editada.isActiva());
    }

    @Test
    void noSeEliminaUnaCategoriaConServicios() {
        when(categorias.findById(1)).thenReturn(Optional.of(categoria(1, "Consultas")));
        when(servicios.countByCategoriaId(1)).thenReturn(6L);

        assertThrows(ConflictoException.class, () -> categoriaService.eliminar(1));
        verify(categorias, never()).delete(any());
    }

    @Test
    void eliminarUnaQueNoExisteDa404() {
        when(categorias.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaService.eliminar(99));
    }
}
