package co.com.crediya.auth.domain.ports.out;

import co.com.crediya.auth.domain.model.Rol;
import reactor.core.publisher.Mono;

public interface RolRepositoryPort {
    Mono<Rol> buscarPorNombre(String nombre);
}
