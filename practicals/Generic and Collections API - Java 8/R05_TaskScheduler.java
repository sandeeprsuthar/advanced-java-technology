import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * R05 - Real world: To-do list / task scheduler (like Jira or Google Tasks).
 *
 *   PriorityQueue<Task>               next task to work on: priority, then due date
 *   EnumMap<Priority, List<Task>>     tasks grouped by priority
 *   List<Task>                        completed tasks
 *
 * @author sandeeprsuthar
 */
public class R05_TaskScheduler {

    enum Priority { CRITICAL, HIGH, MEDIUM, LOW }      // declaration order = importance

    static class Task {
        final String title; final Priority priority; final LocalDate due;
        Task(String title, Priority priority, LocalDate due) {
            this.title = title; this.priority = priority; this.due = due;
        }
        public String toString() { return String.format("%-26s %-8s due %s", title, priority, due); }
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 12);   // fixed date so the output is repeatable

        Comparator<Task> order = Comparator.comparing((Task t) -> t.priority)   // enum order
                .thenComparing(t -> t.due);                                   // earlier first
        PriorityQueue<Task> queue = new PriorityQueue<>(order);

        queue.add(new Task("Write AJT practical file", Priority.HIGH,     today.plusDays(2)));
        queue.add(new Task("Fix login bug",            Priority.CRITICAL, today.plusDays(1)));
        queue.add(new Task("Update resume",            Priority.LOW,      today.plusDays(10)));
        queue.add(new Task("Prepare DBMS viva",        Priority.HIGH,     today.plusDays(1)));
        queue.add(new Task("Pay college fees",         Priority.CRITICAL, today));
        queue.add(new Task("Read Spring docs",         Priority.MEDIUM,   today.plusDays(5)));
        queue.add(new Task("Submit assignment",        Priority.MEDIUM,   today.minusDays(1)));

        // Grouped view
        Map<Priority, List<Task>> grouped = new EnumMap<>(Priority.class);
        for (Task t : queue) grouped.computeIfAbsent(t.priority, k -> new ArrayList<>()).add(t);
        System.out.println("Tasks by priority:");
        grouped.forEach((p, list) -> System.out.println("  " + p + " -> " + list.size() + " task(s)"));

        // Overdue check
        System.out.println("\nOverdue:");
        for (Task t : queue) if (t.due.isBefore(today)) System.out.println("  ! " + t);

        // Work through tasks in priority order, 3 per day
        List<Task> done = new ArrayList<>();
        int day = 1;
        while (!queue.isEmpty()) {
            System.out.println("\nDay " + day + " plan:");
            for (int i = 0; i < 3 && !queue.isEmpty(); i++) {
                Task t = queue.poll();
                done.add(t);
                System.out.println("  " + (i + 1) + ". " + t);
            }
            day++;
        }
        System.out.println("\nCompleted " + done.size() + " tasks in " + (day - 1) + " days.");
    }
}
