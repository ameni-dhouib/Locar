package tn.isims.location.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ImmatriculationValidator implements ConstraintValidator<Immatriculation, String> {
    private static final Pattern TUNISIE = Pattern.compile("^\\d{1,3}\\s?TU\\s?\\d{1,4}$");
    private static final Pattern EUROPE = Pattern.compile("^[A-Z]{2}-\\d{3}-[A-Z]{2}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext ctx) {
        if (value == null || value.isBlank()) return true; // @NotBlank s'en charge
        String v = value.trim().toUpperCase();
        return TUNISIE.matcher(v).matches() || EUROPE.matcher(v).matches();
    }
}
