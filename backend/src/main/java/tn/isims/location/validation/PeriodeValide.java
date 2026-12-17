package tn.isims.location.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Contrainte personnalisée (niveau classe) : la date de fin doit suivre strictement la date de début.
 * Les noms des propriétés sont paramétrables.
 */
@Documented
@Constraint(validatedBy = PeriodeValideValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PeriodeValide {
    String message() default "La date de fin doit être postérieure à la date de début";

    String debut() default "dateDebut";

    String fin() default "dateFin";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
