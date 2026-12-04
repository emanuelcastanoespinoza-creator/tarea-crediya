package co.com.crediya.auth.domain.ports.in;

import co.com.crediya.auth.domain.model.Usuario;
import reactor.core.publisher.Mono;

public interface CrearUsuarioUseCase {
    /** Registra un usuario; {@code nombreRol} es Cliente, Asesor o Administrador. */
    Mono<Usuario> ejecutar(Usuario usuario, String nombreRol);
}
