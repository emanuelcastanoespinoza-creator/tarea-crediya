package co.com.crediya.auth.infrastructure.drivenadapters.r2dbc;

import co.com.crediya.auth.domain.model.Usuario;
import co.com.crediya.auth.domain.ports.out.UsuarioRepositoryPort;
import co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.entity.UsuarioEntity;
import co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.repository.UsuarioR2dbcRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Component
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(UsuarioRepositoryAdapter.class);
    private final UsuarioR2dbcRepository repo;
    private final TransactionalOperator tx;

    public UsuarioRepositoryAdapter(UsuarioR2dbcRepository repo, TransactionalOperator tx) {
        this.repo = repo;
        this.tx = tx;
    }

    @Override
    public Mono<Usuario> guardar(Usuario u) {
        log.info("Guardando usuario con correo {}", u.correoElectronico());
        return repo.save(toEntity(u)).map(this::toDomain).as(tx::transactional);
    }

    @Override
    public Mono<Boolean> existePorCorreo(String correo) { return repo.existsByCorreoElectronico(correo); }

    @Override
    public Mono<Boolean> existePorDocumento(String documento) { return repo.existsByDocumentoIdentidad(documento); }

    private UsuarioEntity toEntity(Usuario u) {
        UsuarioEntity e = new UsuarioEntity();
        e.setId(u.id());
        e.setNombres(u.nombres());
        e.setApellidos(u.apellidos());
        e.setDocumentoIdentidad(u.documentoIdentidad());
        e.setFechaNacimiento(u.fechaNacimiento());
        e.setDireccion(u.direccion());
        e.setTelefono(u.telefono());
        e.setCorreoElectronico(u.correoElectronico());
        e.setSalarioBase(u.salarioBase());
        e.setIdRol(u.idRol());
        return e;
    }

    private Usuario toDomain(UsuarioEntity e) {
        return new Usuario(e.getId(), e.getNombres(), e.getApellidos(), e.getDocumentoIdentidad(),
                e.getFechaNacimiento(), e.getDireccion(), e.getTelefono(), e.getCorreoElectronico(),
                e.getSalarioBase(), e.getIdRol());
    }
}
