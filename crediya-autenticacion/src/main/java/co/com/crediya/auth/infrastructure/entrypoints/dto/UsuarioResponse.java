package co.com.crediya.auth.infrastructure.entrypoints.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UsuarioResponse(
        Long id,
        String nombres,
        String apellidos,
        @JsonProperty("documento_identidad") String documentoIdentidad,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase,
        @JsonProperty("id_rol") Long idRol) {}
