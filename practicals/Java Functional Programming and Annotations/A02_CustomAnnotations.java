import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * A02 - Intermediate: Creating your own annotations and reading them with reflection.
 *
 * Declare an annotation with @interface. Its "elements" look like methods
 * and may have default values. Allowed element types: primitives, String,
 * Class, enums, other annotations, and arrays of these.
 *
 * Three kinds:
 *   Marker          no elements                      @Entity
 *   Single-value    one element named value()        @Table("students")
 *   Multi-value     several elements                 @Column(name = "x", length = 50)
 *
 * @author sandeeprsuthar
 */
public class A02_CustomAnnotations {

    // Marker annotation
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Entity { }

    // Single-value annotation: "value" can be written without the name
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Table { String value(); }

    // Multi-value annotation with defaults
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Column {
        String name() default "";
        int length() default 255;
        boolean nullable() default true;
        boolean primaryKey() default false;
    }

    enum Priority { LOW, MEDIUM, HIGH }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Todo {
        String task();
        Priority priority() default Priority.MEDIUM;
        String[] assignedTo() default {};
    }

    // ---------- An annotated class ----------
    @Entity
    @Table("students")
    static class Student {
        @Column(name = "roll_no", primaryKey = true, nullable = false)
        int roll;

        @Column(length = 50, nullable = false)
        String name;

        @Column(name = "cgpa")
        double cgpa;

        String tempNote;        // not a column

        @Todo(task = "Add email validation", priority = Priority.HIGH, assignedTo = {"Amit", "Neha"})
        void save() { }

        @Todo(task = "Write unit tests")
        void delete() { }
    }

    // Generates a CREATE TABLE statement from the annotations - what JPA/Hibernate does
    static String createTableSql(Class<?> cls) {
        if (!cls.isAnnotationPresent(Entity.class)) return "-- " + cls.getSimpleName() + " is not an @Entity";
        String table = cls.isAnnotationPresent(Table.class) ? cls.getAnnotation(Table.class).value() : cls.getSimpleName();

        StringBuilder sql = new StringBuilder("CREATE TABLE " + table + " (\n");
        for (Field f : cls.getDeclaredFields()) {
            Column col = f.getAnnotation(Column.class);
            if (col == null) continue;                               // skip non-columns
            String colName = col.name().isEmpty() ? f.getName() : col.name();
            String type = f.getType() == int.class ? "INT"
                        : f.getType() == double.class ? "DOUBLE"
                        : "VARCHAR(" + col.length() + ")";
            sql.append("    ").append(colName).append(" ").append(type);
            if (!col.nullable()) sql.append(" NOT NULL");
            if (col.primaryKey()) sql.append(" PRIMARY KEY");
            sql.append(",\n");
        }
        sql.setLength(sql.length() - 2);
        return sql.append("\n);").toString();
    }

    public static void main(String[] args) {
        System.out.println("Generated from annotations:\n" + createTableSql(Student.class));

        System.out.println("\n@Todo list from methods:");
        for (Method m : Student.class.getDeclaredMethods()) {
            Todo t = m.getAnnotation(Todo.class);
            if (t != null) {
                System.out.printf("  %-8s [%s] %s -> %s%n", m.getName() + "()", t.priority(), t.task(),
                        t.assignedTo().length == 0 ? "unassigned" : String.join(", ", t.assignedTo()));
            }
        }
        System.out.println("\nString is an @Entity? " + String.class.isAnnotationPresent(Entity.class));
    }
}
