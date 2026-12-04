package co.com.crediya.auth.application.usecase;

import co.com.crediya.auth.domain.exception.*;
import co.com.crediya.auth.domain.model.Usuario;
import co.com.crediya.auth.domain.ports.in.CrearUsuarioUseCase;
import co.com.crediya.auth.domain.ports.out.RolRepositoryPort;
import co.com.crediya.auth.domain.ports.out.UsuarioRepositoryPort;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class CrearUsuarioService implements CrearUsuarioUseCase {

    static final BigDecimal SALARIO_MIN = BigDecimal.ZERO;
    static final BigDecimal SALARIO_MAX = new BigDecimal("15000000");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final UsuarioRepositoryPort usuarios;
    private final RolRepositoryPort roles;

    public CrearUsuarioService(UsuarioRepositoryPort usuarios, RolRepositoryPort roles) {
        this.usuarios = usuarios;
        this.roles = roles;
    }

    @Override
    public Mono<Usuario> ejecutar(Usuario u, String nombreRol) {
        return Mono.defer(() -> {
            validar(u, nombreRol);
            String correo = u.correoElectronico().trim().toLowerCase();
            return usuarios.existePorCorreo(correo)
                    .flatMap(existe -> existe
                            ? Mono.<Boolean>error(new CorreoYaRegistradoException(correo))
                            : usuarios.existePorDocumento(u.documentoIdentidad()))
                    .flatMap(existe -> existe
                            ? Mono.<co.com.crediya.auth.domain.model.Rol>error(
                                    new DocumentoYaRegistradoException(u.documentoIdentidad()))
                            : roles.buscarPorNombre(nombreRol))
                    .switchIfEmpty(Mono.error(new RolNoEncontradoException(nombreRol)))
                    .flatMap(rol -> usuarios.guardar(
                            new Usuario(null, u.nombres().trim(), u.apellidos().trim(),
                                    u.documentoIdentidad().trim(), u.fechaNacimiento(), u.direccion(),
                                    u.telefono(), correo, u.salarioBase(), rol.id())));
        });
    }

    private void validar(Usuario u, String rol) {
        if (blank(u.nombres())) throw new ValidacionException("nombres es obligatorio");
        if (blank(u.apellidos())) throw new ValidacionException("apellidos es obligatorio");
        if (blank(u.documentoIdentidad())) throw new ValidacionException("documento_identidad es obligatorio");
        if (blank(u.correoElectronico()) || !EMAIL.matcher(u.correoElectronico().trim()).matches())
            throw new ValidacionException("correo_electronico es obligatorio y debe tener formato válido");
        if (u.salarioBase() == null) throw new ValidacionException("salario_base es obligatorio");
        if (u.salarioBase().compareTo(SALARIO_MIN) < 0 || u.salarioBase().compareTo(SALARIO_MAX) > 0)
            throw new ValidacionException("salario_base debe estar entre 0 y 15.000.000");
        if (blank(rol)) throw new ValidacionException("rol es obligatorio");
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }
}
