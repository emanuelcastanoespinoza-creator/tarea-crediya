package co.com.crediya.auth.infrastructure.entrypoints.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearUsuarioRequest(
        @NotBlank(message = "nombres es obligatorio") String nombres,
        @NotBlank(message = "apellidos es obligatorio") String apellidos,
        @NotBlank(message = "documento_identidad es obligatorio")
        @JsonProperty("documento_identidad") String documentoIdentidad,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        @NotBlank(message = "correo_electronico es obligatorio")
        @Email(message = "correo_electronico no tiene formato válido")
        @JsonProperty("correo_electronico") String correoElectronico,
        @NotNull(message = "salario_base es obligatorio")
        @DecimalMin(value = "0", message = "salario_base debe ser >= 0")
        @DecimalMax(value = "15000000", message = "salario_base debe ser <= 15.000.000")
        @JsonProperty("salario_base") BigDecimal salarioBase,
        @NotBlank(message = "nombre_rol es obligatorio")
        @JsonProperty("nombre_rol") String nombreRol) {}
