package cl.duoc.veterinaria.clinica.service;

import cl.duoc.veterinaria.clinica.dto.ServicioSolicitud;
import cl.duoc.veterinaria.clinica.exception.ConflictoException;
import cl.duoc.veterinaria.clinica.exception.DatosInvalidosException;
import cl.duoc.veterinaria.clinica.exception.RecursoNoEncontradoException;
import cl.duoc.veterinaria.clinica.model.Categoria;
import cl.duoc.veterinaria.clinica.model.Servicio;
import cl.duoc.veterinaria.clinica.repository.CategoriaRepository;
import cl.duoc.veterinaria.clinica.repository.CitaRepository;
import cl.duoc.veterinaria.clinica.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicioService {

    private final ServicioRepository servicios;
    private final CitaRepository citas;
    private final CategoriaRepository categorias;

    public ServicioService(ServicioRepository servicios, CitaRepository citas, CategoriaRepository categorias) {
        this.servicios = servicios;
        this.citas = citas;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<Servicio> listar(String categoria, boolean soloDestacados) {
        if (soloDestacados) {
            return servicios.findByDestacadoTrueOrderByCodigo();
        }
        if (categoria == null || categoria.isBlank()) {
            return servicios.findAllByOrderByCodigo();
        }
        return servicios.findByCategoriaNombreOrderByCodigo(categoria.trim());
    }

    @Transactional(readOnly = true)
    public Servicio buscar(String codigo) {
        return servicios.findById(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un servicio con el código " + codigo));
    }

    @Transactional
    public Servicio crear(ServicioSolicitud solicitud) {
        if (solicitud.codigo() == null || solicitud.codigo().isBlank()) {
            throw new DatosInvalidosException("Ingresa el código del servicio");
        }
        String codigo = solicitud.codigo().trim().toUpperCase();
        if (servicios.existsById(codigo)) {
            throw new ConflictoException("Ya existe un servicio con el código " + codigo);
        }
        Servicio s = new Servicio();
        s.setCodigo(codigo);
        copiarDatos(solicitud, s);
        return servicios.save(s);
    }

    
    @Transactional
    public Servicio actualizar(String codigo, ServicioSolicitud solicitud) {
        Servicio s = buscar(codigo);
        copiarDatos(solicitud, s);
        return servicios.save(s);
    }

    @Transactional
    public void eliminar(String codigo) {
        Servicio s = buscar(codigo);
        if (citas.existsByServicioCodigo(s.getCodigo())) {
            throw new ConflictoException("No se puede eliminar " + s.getNombre() + ": tiene citas asociadas");
        }
        servicios.delete(s);
    }

    private void copiarDatos(ServicioSolicitud solicitud, Servicio s) {
        Categoria categoria = categorias.findById(solicitud.categoriaId())
                .orElseThrow(() -> new DatosInvalidosException("La categoría seleccionada no existe"));
        if (!categoria.isActiva()) {
            throw new DatosInvalidosException("La categoría " + categoria.getNombre() + " está desactivada");
        }
        s.setCategoria(categoria);
        s.setNombre(solicitud.nombre().trim());
        s.setEspecie(solicitud.especie().trim());
        s.setDuracion(solicitud.duracion().trim());
        s.setPrecio(solicitud.precio());
        s.setObservaciones(solicitud.observaciones() == null ? "" : solicitud.observaciones().trim());
        s.setDestacado(Boolean.TRUE.equals(solicitud.destacado()));
    }
}
