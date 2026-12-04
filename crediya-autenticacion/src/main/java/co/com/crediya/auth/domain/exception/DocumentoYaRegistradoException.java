package co.com.crediya.auth.domain.exception;

public class DocumentoYaRegistradoException extends DomainException {
    public DocumentoYaRegistradoException(String documento) {
        super("El documento de identidad ya está registrado: " + documento);
    }
}
