package co.com.crediya.auth.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Usuario(
        Long id,
        String nombres,
        String apellidos,
        String documentoIdentidad,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        BigDecimal salarioBase,
        Long idRol) {

    public Usuario withIdRol(Long nuevoIdRol) {
        return new Usuario(id, nombres, apellidos, documentoIdentidad, fechaNacimiento,
                direccion, telefono, correoElectronico, salarioBase, nuevoIdRol);
    }
}
