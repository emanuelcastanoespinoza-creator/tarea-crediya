package co.com.crediya.auth.infrastructure.entrypoints.handler;

import co.com.crediya.auth.domain.model.Usuario;
import co.com.crediya.auth.domain.ports.in.CrearUsuarioUseCase;
import co.com.crediya.auth.infrastructure.entrypoints.dto.CrearUsuarioRequest;
import co.com.crediya.auth.infrastructure.entrypoints.dto.UsuarioResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UsuarioHandler {

    private static final Logger log = LoggerFactory.getLogger(UsuarioHandler.class);
    private final CrearUsuarioUseCase crearUsuario;
    private final Validator validator;

    public UsuarioHandler(CrearUsuarioUseCase crearUsuario, Validator validator) {
        this.crearUsuario = crearUsuario;
        this.validator = validator;
    }

    public Mono<ServerResponse> crear(ServerRequest request) {
        return request.bodyToMono(CrearUsuarioRequest.class)
                .switchIfEmpty(Mono.error(new BodyInvalidoException(java.util.List.of("El cuerpo de la petición es obligatorio"))))
                .doOnNext(this::validar)
                .doOnNext(r -> log.info("POST /api/v1/usuarios correo={}", r.correoElectronico()))
                .flatMap(r -> crearUsuario.ejecutar(toDomain(r), r.nombreRol()))
                .map(this::toResponse)
                .flatMap(resp -> ServerResponse.created(URI.create("/api/v1/usuarios/" + resp.id()))
                        .bodyValue(resp));
    }

    private void validar(CrearUsuarioRequest r) {
        Set<ConstraintViolation<CrearUsuarioRequest>> v = validator.validate(r);
        if (!v.isEmpty()) {
            throw new BodyInvalidoException(v.stream().map(ConstraintViolation::getMessage).sorted().collect(Collectors.toList()));
        }
    }

    private Usuario toDomain(CrearUsuarioRequest r) {
        return new Usuario(null, r.nombres(), r.apellidos(), r.documentoIdentidad(), r.fechaNacimiento(),
                r.direccion(), r.telefono(), r.correoElectronico(), r.salarioBase(), null);
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.id(), u.nombres(), u.apellidos(), u.documentoIdentidad(), u.fechaNacimiento(),
                u.direccion(), u.telefono(), u.correoElectronico(), u.salarioBase(), u.idRol());
    }

    public static class BodyInvalidoException extends RuntimeException {
        private final java.util.List<String> detalles;
        public BodyInvalidoException(java.util.List<String> detalles) {
            super("Solicitud inválida");
            this.detalles = detalles;
        }
        public java.util.List<String> getDetalles() { return detalles; }
    }
}
