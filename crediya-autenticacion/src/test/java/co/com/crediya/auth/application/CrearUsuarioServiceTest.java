package co.com.crediya.auth.application;

import co.com.crediya.auth.application.usecase.CrearUsuarioService;
import co.com.crediya.auth.domain.exception.*;
import co.com.crediya.auth.domain.model.Rol;
import co.com.crediya.auth.domain.model.Usuario;
import co.com.crediya.auth.domain.ports.out.RolRepositoryPort;
import co.com.crediya.auth.domain.ports.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CrearUsuarioServiceTest {

    private boolean correoExiste = false;
    private boolean docExiste = false;
    private Rol rol = new Rol(3L, "Cliente");

    private final UsuarioRepositoryPort usuarios = new UsuarioRepositoryPort() {
        public Mono<Usuario> guardar(Usuario u) {
            return Mono.just(new Usuario(1L, u.nombres(), u.apellidos(), u.documentoIdentidad(),
                    u.fechaNacimiento(), u.direccion(), u.telefono(), u.correoElectronico(), u.salarioBase(), u.idRol()));
        }
        public Mono<Boolean> existePorCorreo(String c) { return Mono.just(correoExiste); }
        public Mono<Boolean> existePorDocumento(String d) { return Mono.just(docExiste); }
    };
    private final RolRepositoryPort roles = n -> rol == null ? Mono.empty() : Mono.just(rol);
    private final CrearUsuarioService service = new CrearUsuarioService(usuarios, roles);

    private Usuario usuario(String correo, String salario) {
        return new Usuario(null, "Ana", "Pérez", "123", null, null, null, correo,
                salario == null ? null : new BigDecimal(salario), null);
    }

    @Test
    void creaUsuarioValido() {
        StepVerifier.create(service.ejecutar(usuario("Ana@Mail.com", "1000000"), "Cliente"))
                .assertNext(u -> {
                    assertEquals(1L, u.id());
                    assertEquals("ana@mail.com", u.correoElectronico());
                    assertEquals(3L, u.idRol());
                }).verifyComplete();
    }

    @Test
    void rechazaCorreoInvalido() {
        StepVerifier.create(service.ejecutar(usuario("no-es-correo", "1000"), "Cliente"))
                .expectError(ValidacionException.class).verify();
    }

    @Test
    void rechazaSalarioFueraDeRango() {
        StepVerifier.create(service.ejecutar(usuario("a@b.com", "15000001"), "Cliente"))
                .expectError(ValidacionException.class).verify();
        StepVerifier.create(service.ejecutar(usuario("a@b.com", "-1"), "Cliente"))
                .expectError(ValidacionException.class).verify();
    }

    @Test
    void rechazaCorreoDuplicado() {
        correoExiste = true;
        StepVerifier.create(service.ejecutar(usuario("a@b.com", "1000"), "Cliente"))
                .expectError(CorreoYaRegistradoException.class).verify();
    }

    @Test
    void rechazaDocumentoDuplicado() {
        docExiste = true;
        StepVerifier.create(service.ejecutar(usuario("a@b.com", "1000"), "Cliente"))
                .expectError(DocumentoYaRegistradoException.class).verify();
    }

    @Test
    void rechazaRolInexistente() {
        rol = null;
        StepVerifier.create(service.ejecutar(usuario("a@b.com", "1000"), "Otro"))
                .expectError(RolNoEncontradoException.class).verify();
    }
}
