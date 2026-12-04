package co.com.crediya.auth.infrastructure;

import co.com.crediya.auth.domain.exception.CorreoYaRegistradoException;
import co.com.crediya.auth.domain.model.Usuario;
import co.com.crediya.auth.domain.ports.in.CrearUsuarioUseCase;
import co.com.crediya.auth.infrastructure.entrypoints.GlobalExceptionHandler;
import co.com.crediya.auth.infrastructure.entrypoints.UsuarioRouter;
import co.com.crediya.auth.infrastructure.entrypoints.handler.UsuarioHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunctions;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

class UsuarioHandlerTest {

    private WebTestClient client;
    private boolean duplicado;

    @BeforeEach
    void setUp() {
        duplicado = false;
        CrearUsuarioUseCase uc = (u, rol) -> duplicado
                ? Mono.error(new CorreoYaRegistradoException(u.correoElectronico()))
                : Mono.just(new Usuario(7L, u.nombres(), u.apellidos(), u.documentoIdentidad(), null, null, null,
                        u.correoElectronico(), u.salarioBase(), 1L));
        var handler = new UsuarioHandler(uc, Validation.buildDefaultValidatorFactory().getValidator());
        var routes = new UsuarioRouter().usuarioRoutes(handler);
        client = WebTestClient.bindToWebHandler(RouterFunctions.toWebHandler(routes))
                .exceptionHandlers(l -> l.add(new GlobalExceptionHandler(new ObjectMapper().findAndRegisterModules())))
                .build();
    }

    private static final String OK = """
        {"nombres":"Ana","apellidos":"Pérez","documento_identidad":"123","correo_electronico":"ana@mail.com",
         "salario_base":1000000,"nombre_rol":"Cliente"}""";

    @Test
    void creaYRetorna201() {
        client.post().uri("/api/v1/usuarios").header("Content-Type", "application/json").bodyValue(OK)
                .exchange().expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isEqualTo(7).jsonPath("$.correo_electronico").isEqualTo("ana@mail.com");
    }

    @Test
    void retorna400ConDatosInvalidos() {
        client.post().uri("/api/v1/usuarios").header("Content-Type", "application/json")
                .bodyValue("{\"nombres\":\"\",\"salario_base\":99999999}")
                .exchange().expectStatus().isBadRequest()
                .expectBody().jsonPath("$.detalles").isArray();
    }

    @Test
    void retorna409SiCorreoDuplicado() {
        duplicado = true;
        client.post().uri("/api/v1/usuarios").header("Content-Type", "application/json").bodyValue(OK)
                .exchange().expectStatus().isEqualTo(409);
    }
}
