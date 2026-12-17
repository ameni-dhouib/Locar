package tn.isims.location.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, Object id) {
        super(ressource + " introuvable (id = " + id + ")");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
