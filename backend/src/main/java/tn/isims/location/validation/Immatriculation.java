package tn.isims.location.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Contrainte personnalisée : format d'immatriculation.
 * Formats acceptés : tunisien "123 TU 4567" / "123TU4567", ou européen "AB-123-CD".
 */
@Documented
@Constraint(validatedBy = ImmatriculationValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Immatriculation {
    String message() default "Format d'immatriculation invalide (ex. 123 TU 4567 ou AB-123-CD)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
