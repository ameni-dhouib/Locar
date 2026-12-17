package tn.isims.location.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Exception métier : violation d'une règle de gestion (R1..R10). */
@Getter
public class BusinessException extends RuntimeException {
    private final String code;
    private final HttpStatus status;

    public BusinessException(String code, String message) {
        this(code, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public BusinessException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }
}
