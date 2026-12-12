import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * A04 - Advanced (real world): A mini validation framework, like
 * Bean Validation / Hibernate Validator (@NotNull, @Size, @Email ...).
 *
 * You put annotations on fields; a generic Validator reads them with
 * reflection and checks ANY object, so no validation code is written per class.
 *
 * @author sandeeprsuthar
 */
public class A04_ValidationFramework {

    // ---------- The annotations ----------
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    @interface NotBlank { String message() default "must not be blank"; }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    @interface Size { int min() default 0; int max() default Integer.MAX_VALUE; }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    @interface Range { int min(); int max(); }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    @interface Email { }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    @interface Pattern { String regex(); String message(); }

    // ---------- The generic validator ----------
    static List<String> validate(Object obj) {
        List<String> errors = new ArrayList<>();
        for (Field f : obj.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            Object value;
            try { value = f.get(obj); } catch (IllegalAccessException e) { continue; }
            String name = f.getName();

            NotBlank nb = f.getAnnotation(NotBlank.class);
            if (nb != null && (value == null || value.toString().trim().isEmpty())) {
                errors.add(name + ": " + nb.message());
                continue;                       // no point checking further
            }
            Size size = f.getAnnotation(Size.class);
            if (size != null && value != null) {
                int len = value.toString().length();
                if (len < size.min() || len > size.max())
                    errors.add(name + ": length must be " + size.min() + "-" + size.max() + " (was " + len + ")");
            }
            Range range = f.getAnnotation(Range.class);
            if (range != null && value instanceof Integer) {
                int v = (Integer) value;
                if (v < range.min() || v > range.max())
                    errors.add(name + ": must be between " + range.min() + " and " + range.max() + " (was " + v + ")");
            }
            if (f.isAnnotationPresent(Email.class) && value != null
                    && !value.toString().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
                errors.add(name + ": '" + value + "' is not a valid email");
            }
            Pattern p = f.getAnnotation(Pattern.class);
            if (p != null && value != null && !value.toString().matches(p.regex())) {
                errors.add(name + ": " + p.message());
            }
        }
        return errors;
    }

    // ---------- Classes that just use the annotations ----------
    static class Registration {
        @NotBlank @Size(min = 3, max = 20)
        String username;

        @NotBlank(message = "is required for login") @Email
        String email;

        @Range(min = 18, max = 60)
        int age;

        @Pattern(regex = "[6-9]\\d{9}", message = "must be a 10-digit Indian mobile number")
        String mobile;

        Registration(String username, String email, int age, String mobile) {
            this.username = username; this.email = email; this.age = age; this.mobile = mobile;
        }
    }

    static class Product {
        @NotBlank String name;
        @Range(min = 1, max = 100000) int price;
        Product(String name, int price) { this.name = name; this.price = price; }
    }

    static void check(String label, Object o) {
        List<String> errs = validate(o);
        System.out.println(label + (errs.isEmpty() ? " -> VALID" : " -> " + errs.size() + " error(s)"));
        errs.forEach(e -> System.out.println("    - " + e));
    }

    public static void main(String[] args) {
        check("Registration 1", new Registration("sandeep", "sandeep@mail.com", 22, "9876543210"));
        check("Registration 2", new Registration("ab", "wrong-email", 15, "12345"));
        check("Registration 3", new Registration("  ", null, 30, "9123456780"));
        check("Product 1     ", new Product("Laptop", 55000));
        check("Product 2     ", new Product("", 0));
    }
}
