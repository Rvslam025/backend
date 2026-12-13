package cl.duoc.veterinaria.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaSolicitud(
        @NotBlank(message = "Ingresa el nombre de la categoría")
        @Size(min = 3, max = 30, message = "El nombre debe tener entre 3 y 30 caracteres") String nombre,
        @Size(max = 255, message = "La descripción puede tener hasta 255 caracteres") String descripcion,
        Boolean activa
) {}
