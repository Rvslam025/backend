package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.CategoriaSolicitud;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Categoria;
import cl.duoc.veterinaria.clinica.repository.CategoriaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ServicioRepository servicios;

    public CategoriaService(CategoriaRepository categorias, ServicioRepository servicios) {
        this.categorias = categorias;
        this.servicios = servicios;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar(boolean incluirInactivas) {
        return incluirInactivas ? categorias.findAllByOrderByNombre() : categorias.findByActivaTrueOrderByNombre();
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Integer id) {
        return categorias.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría " + id));
    }

    @Transactional(readOnly = true)
    public long contarServicios(Integer id) {
        return servicios.countByCategoriaId(id);
    }

    @Transactional
    public Categoria crear(CategoriaSolicitud solicitud) {
        String nombre = solicitud.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe la categoría " + nombre);
        }
        Categoria c = new Categoria();
        copiarDatos(solicitud, c);
        return categorias.save(c);
    }

    @Transactional
    public Categoria actualizar(Integer id, CategoriaSolicitud solicitud) {
        Categoria c = buscar(id);
        String nombre = solicitud.nombre().trim();
        if (categorias.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe la categoría " + nombre);
        }
        copiarDatos(solicitud, c);
        return categorias.save(c);
    }

    @Transactional
    public void eliminar(Integer id) {
        Categoria c = buscar(id);
        long cantidad = servicios.countByCategoriaId(id);
        if (cantidad > 0) {
            throw new ConflictoException("No se puede eliminar " + c.getNombre() + ": tiene " + cantidad
                    + " servicio(s). Muévelos a otra categoría o desactívala");
        }
        categorias.delete(c);
    }

    private void copiarDatos(CategoriaSolicitud solicitud, Categoria c) {
        c.setNombre(solicitud.nombre().trim());
        c.setDescripcion(solicitud.descripcion() == null ? "" : solicitud.descripcion().trim());
        if (solicitud.activa() != null) {
            c.setActiva(solicitud.activa());
        }
    }
}
