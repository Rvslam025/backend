package cl.duoc.veterinaria.clinica.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AtencionSolicitud(
        Long citaId,
        @NotBlank(message = "Ingresa el motivo de la atención")
        @Size(max = 255, message = "El motivo puede tener hasta 255 caracteres") String motivo,
        @NotBlank(message = "Ingresa el diagnóstico")
        @Size(max = 500, message = "El diagnóstico puede tener hasta 500 caracteres") String diagnostico,
        @Size(max = 500, message = "El tratamiento puede tener hasta 500 caracteres") String tratamiento,
        @Size(max = 500, message = "Los medicamentos pueden tener hasta 500 caracteres") String medicamentos,
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
        @DecimalMax(value = "150", message = "El peso no puede superar 150 kg") BigDecimal peso,
        LocalDate proximoControl,
        @Size(max = 80, message = "El nombre de la vacuna puede tener hasta 80 caracteres") String vacuna,
        LocalDate vencimientoVacuna
) {}
