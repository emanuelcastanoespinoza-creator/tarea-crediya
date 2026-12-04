package co.com.crediya.auth.domain.exception;

public class CorreoYaRegistradoException extends DomainException {
    public CorreoYaRegistradoException(String correo) {
        super("El correo electrónico ya está registrado: " + correo);
    }
}
