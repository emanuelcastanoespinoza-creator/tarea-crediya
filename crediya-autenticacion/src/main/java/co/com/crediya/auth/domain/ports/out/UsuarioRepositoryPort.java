package co.com.crediya.auth.domain.ports.out;

import co.com.crediya.auth.domain.model.Usuario;
import reactor.core.publisher.Mono;

public interface UsuarioRepositoryPort {
    Mono<Usuario> guardar(Usuario usuario);
    Mono<Boolean> existePorCorreo(String correo);
    Mono<Boolean> existePorDocumento(String documento);
}
