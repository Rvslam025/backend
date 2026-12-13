package cl.duoc.veterinaria.clinica.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MascotaSolicitud(
        @NotBlank(message = "Ingresa el nombre de la mascota")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres") String nombre,
        @NotBlank(message = "Selecciona la especie")
        @Pattern(regexp = "Perro|Gato|Ave|Conejo|Otro", message = "Especie no válida") String especie,
        @Size(max = 60, message = "La raza puede tener hasta 60 caracteres") String raza,
        @NotBlank(message = "Selecciona el sexo")
        @Pattern(regexp = "Macho|Hembra", message = "Sexo no válido") String sexo,
        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura") LocalDate fechaNacimiento,
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
        @DecimalMax(value = "150", message = "El peso no puede superar 150 kg") BigDecimal peso,
        Boolean activa,
        Long duenoId,
        @Size(max = 100) String duenoNombre
) {}
