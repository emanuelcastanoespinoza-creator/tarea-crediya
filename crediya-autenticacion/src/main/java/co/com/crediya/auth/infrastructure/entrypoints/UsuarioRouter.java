package co.com.crediya.auth.infrastructure.entrypoints;

import co.com.crediya.auth.infrastructure.entrypoints.dto.CrearUsuarioRequest;
import co.com.crediya.auth.infrastructure.entrypoints.dto.UsuarioResponse;
import co.com.crediya.auth.infrastructure.entrypoints.handler.UsuarioHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class UsuarioRouter {

    @Bean
    @RouterOperation(
            path = "/api/v1/usuarios",
            method = org.springframework.web.bind.annotation.RequestMethod.POST,
            beanClass = UsuarioHandler.class,
            beanMethod = "crear",
            operation = @Operation(
                    operationId = "crearUsuario",
                    summary = "Registrar un usuario",
                    requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = CrearUsuarioRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Usuario creado",
                                    content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
                            @ApiResponse(responseCode = "409", description = "Correo o documento ya registrado")
                    }))
    public RouterFunction<ServerResponse> usuarioRoutes(UsuarioHandler handler) {
        return RouterFunctions.route()
                .POST("/api/v1/usuarios", org.springframework.web.reactive.function.server.RequestPredicates.accept(MediaType.APPLICATION_JSON), handler::crear)
                .build();
    }
}
