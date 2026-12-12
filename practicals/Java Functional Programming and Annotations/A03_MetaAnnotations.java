import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;

/**
 * A03 - Intermediate: Meta-annotations (annotations used on annotations).
 *
 *  @Retention   how long it is kept
 *               SOURCE  - removed by the compiler (e.g. @Override)
 *               CLASS   - kept in the .class file, not visible at run time (default)
 *               RUNTIME - visible through reflection (needed by frameworks)
 *  @Target      where it can be used: TYPE, FIELD, METHOD, PARAMETER,
 *               CONSTRUCTOR, LOCAL_VARIABLE, TYPE_USE (Java 8) ...
 *  @Inherited   a class annotation is passed down to subclasses
 *  @Documented  shown in the generated Javadoc
 *  @Repeatable  (Java 8) the same annotation can be used more than once
 *
 * @author sandeeprsuthar
 */
public class A03_MetaAnnotations {

    @Retention(RetentionPolicy.SOURCE)  @interface SourceOnly { }
    @Retention(RetentionPolicy.CLASS)   @interface ClassOnly { }
    @Retention(RetentionPolicy.RUNTIME) @interface AtRuntime { }

    @SourceOnly @ClassOnly @AtRuntime
    static class RetentionTest { }

    // @Inherited: subclasses inherit this class-level annotation
    @Inherited @Documented
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
    @interface Secured { String role(); }

    @Secured(role = "ADMIN")
    static class AdminController { }
    static class SuperAdminController extends AdminController { }   // no annotation written here

    // @Repeatable: needs a container annotation that holds an array
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    @interface Schedules { Schedule[] value(); }

    @Repeatable(Schedules.class)
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    @interface Schedule { String day(); String time(); }

    static class Jobs {
        @Schedule(day = "Mon", time = "09:00")
        @Schedule(day = "Wed", time = "09:00")
        @Schedule(day = "Fri", time = "18:30")
        void backupDatabase() { }
    }

    // @Target restricts where it can be used
    @Retention(RetentionPolicy.RUNTIME) @Target({ElementType.FIELD, ElementType.PARAMETER})
    @interface NotBlank { }

    static class Form {
        @NotBlank String username;
        // @NotBlank void submit() { }   // COMPILE error: @NotBlank is not allowed on methods
        void submit(@NotBlank String captcha) { }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("@Retention - what survives until run time:");
        System.out.println("  SOURCE  visible? " + RetentionTest.class.isAnnotationPresent(SourceOnly.class));
        System.out.println("  CLASS   visible? " + RetentionTest.class.isAnnotationPresent(ClassOnly.class));
        System.out.println("  RUNTIME visible? " + RetentionTest.class.isAnnotationPresent(AtRuntime.class));

        System.out.println("\n@Inherited:");
        Secured s = SuperAdminController.class.getAnnotation(Secured.class);
        System.out.println("  SuperAdminController inherits @Secured(role=" + (s == null ? "none" : s.role()) + ")");

        System.out.println("\n@Repeatable:");
        Schedule[] times = Jobs.class.getDeclaredMethod("backupDatabase").getAnnotationsByType(Schedule.class);
        for (Schedule t : times) System.out.println("  backupDatabase runs on " + t.day() + " at " + t.time());

        System.out.println("\n@Target(FIELD, PARAMETER):");
        System.out.println("  field 'username' has @NotBlank? "
                + Form.class.getDeclaredField("username").isAnnotationPresent(NotBlank.class));
        System.out.println("  parameter annotations of submit(): "
                + Arrays.deepToString(Form.class.getDeclaredMethod("submit", String.class).getParameterAnnotations()));
    }
}
