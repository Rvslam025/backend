package cl.duoc.veterinaria.auth.dto;

import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioRespuesta(Long id, String nombre, String email, Rol rol, boolean activo, LocalDateTime creadoEn,
                              String telefono, String direccion) {

    public static UsuarioRespuesta desde(Usuario u) {
        return new UsuarioRespuesta(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.isActivo(), u.getCreadoEn(),
                u.getTelefono(), u.getDireccion());
    }
}
