package co.com.crediya.auth.domain.exception;

public class RolNoEncontradoException extends DomainException {
    public RolNoEncontradoException(String rol) {
        super("El rol no existe: " + rol);
    }
}
