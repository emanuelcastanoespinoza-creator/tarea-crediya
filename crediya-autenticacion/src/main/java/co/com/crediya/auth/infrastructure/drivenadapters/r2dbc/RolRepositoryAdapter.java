package co.com.crediya.auth.infrastructure.drivenadapters.r2dbc;

import co.com.crediya.auth.domain.model.Rol;
import co.com.crediya.auth.domain.ports.out.RolRepositoryPort;
import co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.repository.RolR2dbcRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RolRepositoryAdapter implements RolRepositoryPort {

    private final RolR2dbcRepository repo;

    public RolRepositoryAdapter(RolR2dbcRepository repo) { this.repo = repo; }

    @Override
    public Mono<Rol> buscarPorNombre(String nombre) {
        return repo.findByNombreIgnoreCase(nombre).map(e -> new Rol(e.getId(), e.getNombre()));
    }
}
