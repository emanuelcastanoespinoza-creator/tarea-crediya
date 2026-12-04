package co.com.crediya.auth.infrastructure.entrypoints;

import co.com.crediya.auth.domain.exception.*;
import co.com.crediya.auth.infrastructure.entrypoints.dto.ErrorResponse;
import co.com.crediya.auth.infrastructure.entrypoints.handler.UsuarioHandler.BodyInvalidoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

/** Manejo centralizado de excepciones: respuestas legibles sin exponer trazas internas. */
@Component
@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ObjectMapper mapper;

    public GlobalExceptionHandler(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status;
        List<String> detalles;
        if (ex instanceof BodyInvalidoException b) {
            status = HttpStatus.BAD_REQUEST; detalles = b.getDetalles();
        } else if (ex instanceof ValidacionException || ex instanceof RolNoEncontradoException) {
            status = HttpStatus.BAD_REQUEST; detalles = List.of(ex.getMessage());
        } else if (ex instanceof CorreoYaRegistradoException || ex instanceof DocumentoYaRegistradoException
                || ex instanceof DataIntegrityViolationException) {
            status = HttpStatus.CONFLICT;
            detalles = List.of(ex instanceof DataIntegrityViolationException
                    ? "El correo o el documento ya está registrado" : ex.getMessage());
        } else if (ex instanceof org.springframework.web.server.ServerWebInputException) {
            status = HttpStatus.BAD_REQUEST; detalles = List.of("Cuerpo de la petición mal formado");
        } else if (ex instanceof ResponseStatusException rse) {
            status = HttpStatus.valueOf(rse.getStatusCode().value()); detalles = List.of(status.getReasonPhrase());
        } else {
            log.error("Error no controlado en {}", exchange.getRequest().getPath(), ex);
            status = HttpStatus.INTERNAL_SERVER_ERROR; detalles = List.of("Error interno del servidor");
        }
        if (status.is4xxClientError()) log.warn("{} {} -> {}", exchange.getRequest().getMethod(), exchange.getRequest().getPath(), detalles);

        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), detalles,
                exchange.getRequest().getPath().value());
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) return Mono.error(ex);
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            DataBuffer buf = response.bufferFactory().wrap(mapper.writeValueAsBytes(body));
            return response.writeWith(Mono.just(buf));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}
