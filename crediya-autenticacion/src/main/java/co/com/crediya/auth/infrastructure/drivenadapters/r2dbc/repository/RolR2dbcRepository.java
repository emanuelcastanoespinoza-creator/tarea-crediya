package co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.repository;

import co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.entity.RolEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RolR2dbcRepository extends ReactiveCrudRepository<RolEntity, Long> {
    Mono<RolEntity> findByNombreIgnoreCase(String nombre);
}
