package cl.duoc.veterinaria.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PerfilSolicitud(
        @NotBlank(message = "Ingresa tu nombre")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres") String nombre,
        @Pattern(regexp = "^$|^(\\+?56 ?)?9 ?\\d{4} ?\\d{4}$", message = "Teléfono inválido (ej. +56 9 1234 5678)")
        String telefono,
        @Size(max = 150, message = "La dirección puede tener hasta 150 caracteres") String direccion
) {}
