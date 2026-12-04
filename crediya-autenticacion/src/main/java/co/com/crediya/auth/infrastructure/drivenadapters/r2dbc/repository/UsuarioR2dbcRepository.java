package co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.repository;

import co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.entity.UsuarioEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UsuarioR2dbcRepository extends ReactiveCrudRepository<UsuarioEntity, Long> {
    Mono<Boolean> existsByCorreoElectronico(String correoElectronico);
    Mono<Boolean> existsByDocumentoIdentidad(String documentoIdentidad);
}
