import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A06 - Advanced (real world): A mini web framework like Spring MVC.
 *
 *  @Controller("/students")          base path of a controller class
 *  @GetMapping("/all") / @PostMapping("/add")   method handles a URL
 *  @Secured("ADMIN")                 only users with this role may call it
 *
 * At start-up the framework scans the controllers once and builds a
 * routing table:  "GET /students/all" -> method. Each request is then
 * looked up and the method is called with reflection.
 *
 * @author sandeeprsuthar
 */
public class A06_RequestMappingRouter {

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)   @interface Controller  { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface GetMapping  { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface PostMapping { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface Secured     { String value(); }

    // ---------- Application code: only annotations, no routing code ----------
    @Controller("/students")
    public static class StudentController {
        private final Map<Integer, String> db = new LinkedHashMap<>();
        public StudentController() { db.put(1, "Rahul"); db.put(2, "Priya"); }

        @GetMapping("/all")
        public String all(Map<String, String> params) { return "200 OK " + db; }

        @GetMapping("/find")
        public String find(Map<String, String> params) {
            String name = db.get(Integer.parseInt(params.getOrDefault("id", "0")));
            return name == null ? "404 Not Found" : "200 OK " + name;
        }

        @PostMapping("/add") @Secured("ADMIN")
        public String add(Map<String, String> params) {
            db.put(db.size() + 1, params.get("name"));
            return "201 Created " + params.get("name");
        }
    }

    @Controller("/health")
    public static class HealthController {
        @GetMapping("")
        public String status(Map<String, String> params) { return "200 OK UP"; }
    }

    // ---------- The framework ----------
    static class Route { final Object controller; final Method method; Route(Object c, Method m) { controller = c; method = m; } }

    static class Dispatcher {
        private final Map<String, Route> routes = new LinkedHashMap<>();

        Dispatcher(Class<?>... controllerClasses) throws Exception {
            for (Class<?> cls : controllerClasses) {
                Controller c = cls.getAnnotation(Controller.class);
                if (c == null) continue;
                Object instance = cls.getDeclaredConstructor().newInstance();
                Method[] methods = cls.getDeclaredMethods();
                Arrays.sort(methods, (a, b) -> a.getName().compareTo(b.getName()));
                for (Method m : methods) {
                    if (m.isAnnotationPresent(GetMapping.class))
                        routes.put("GET " + c.value() + m.getAnnotation(GetMapping.class).value(), new Route(instance, m));
                    if (m.isAnnotationPresent(PostMapping.class))
                        routes.put("POST " + c.value() + m.getAnnotation(PostMapping.class).value(), new Route(instance, m));
                }
            }
        }

        void printRoutes() {
            System.out.println("Routing table built from annotations:");
            routes.forEach((k, r) -> System.out.printf("  %-24s -> %s.%s()%s%n", k,
                    r.controller.getClass().getSimpleName(), r.method.getName(),
                    r.method.isAnnotationPresent(Secured.class) ? "  [role " + r.method.getAnnotation(Secured.class).value() + "]" : ""));
        }

        String handle(String httpMethod, String url, String userRole) {
            String path = url.contains("?") ? url.substring(0, url.indexOf('?')) : url;
            Map<String, String> params = new HashMap<>();
            if (url.contains("?")) {
                for (String pair : url.substring(url.indexOf('?') + 1).split("&")) {
                    String[] kv = pair.split("=");
                    params.put(kv[0], kv.length > 1 ? kv[1] : "");
                }
            }
            Route r = routes.get(httpMethod + " " + path);
            if (r == null) return "404 Not Found";
            Secured s = r.method.getAnnotation(Secured.class);
            if (s != null && !s.value().equals(userRole)) return "403 Forbidden (needs " + s.value() + ")";
            try {
                return (String) r.method.invoke(r.controller, params);
            } catch (Exception e) {
                return "500 Internal Server Error";
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Dispatcher app = new Dispatcher(StudentController.class, HealthController.class);
        app.printRoutes();

        String[][] requests = {
                {"GET", "/students/all", "USER"},
                {"GET", "/students/find?id=2", "USER"},
                {"GET", "/students/find?id=9", "USER"},
                {"POST", "/students/add?name=Karan", "USER"},
                {"POST", "/students/add?name=Karan", "ADMIN"},
                {"GET", "/students/all", "USER"},
                {"GET", "/health", "GUEST"},
                {"DELETE", "/students/1", "ADMIN"}};

        System.out.println("\nRequests:");
        for (String[] r : requests) {
            System.out.printf("  %-6s %-26s (%-5s) => %s%n", r[0], r[1], r[2], app.handle(r[0], r[1], r[2]));
        }
    }
}
