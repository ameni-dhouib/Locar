package tn.isims.location.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Method;

public class PeriodeValideValidator implements ConstraintValidator<PeriodeValide, Object> {
    private String debut;
    private String fin;
    private String message;

    @Override
    public void initialize(PeriodeValide annotation) {
        this.debut = annotation.debut();
        this.fin = annotation.fin();
        this.message = annotation.message();
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public boolean isValid(Object value, ConstraintValidatorContext ctx) {
        if (value == null) return true;
        Object d = lire(value, debut);
        Object f = lire(value, fin);
        if (d == null || f == null) return true; // @NotNull s'en charge
        boolean ok = ((Comparable) f).compareTo(d) > 0;
        if (!ok) {
            ctx.disableDefaultConstraintViolation();
            ctx.buildConstraintViolationWithTemplate(message).addPropertyNode(fin).addConstraintViolation();
        }
        return ok;
    }

    /** Lit une propriété d'un record (accesseur "dateDebut()") ou d'un bean (getter "getDateDebut()"). */
    private static Object lire(Object bean, String propriete) {
        String getter = "get" + Character.toUpperCase(propriete.charAt(0)) + propriete.substring(1);
        for (String nom : new String[]{propriete, getter}) {
            try {
                Method m = bean.getClass().getMethod(nom);
                return m.invoke(bean);
            } catch (NoSuchMethodException ignored) {
                // essai suivant
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("Propriété introuvable : " + propriete);
    }
}
