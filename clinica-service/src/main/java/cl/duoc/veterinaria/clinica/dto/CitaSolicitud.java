package cl.duoc.veterinaria.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record CitaSolicitud(
        @NotNull(message = "Selecciona una mascota") Long mascotaId,
        @NotBlank(message = "Selecciona un servicio") String codigoServicio,
        @NotNull(message = "Selecciona una fecha") LocalDate fecha,
        @NotNull(message = "Selecciona una hora") LocalTime hora,
        @NotBlank(message = "Cuéntanos el motivo de la consulta")
        @Size(max = 255, message = "El motivo puede tener hasta 255 caracteres") String motivo
) {}
