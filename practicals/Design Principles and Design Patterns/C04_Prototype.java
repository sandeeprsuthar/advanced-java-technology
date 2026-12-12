import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * C04 - Intermediate: Prototype pattern (GoF creational).
 *
 * Intent: create new objects by COPYING an existing object (the prototype)
 * instead of building them from scratch. Useful when creation is costly
 * (database lookups, parsing, heavy setup) or when many objects differ
 * only slightly.
 *
 * Shallow copy: copies fields; objects inside (lists) are SHARED.
 * Deep copy   : also copies the objects inside, so the copy is independent.
 *
 * Real-world: an exam paper template (header, instructions, sections)
 * is loaded once; each subject's paper is a clone with small changes.
 *
 * @author sandeeprsuthar
 */
public class C04_Prototype {

    static class Section implements Cloneable {
        String title; List<String> questions = new ArrayList<>();
        Section(String title) { this.title = title; }
        @Override public Section clone() {
            try {
                Section s = (Section) super.clone();
                s.questions = new ArrayList<>(questions);     // deep copy of the list
                return s;
            } catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }
    }

    static class ExamPaper implements Cloneable {
        String university, subject, date; int maxMarks;
        List<String> instructions = new ArrayList<>();
        List<Section> sections = new ArrayList<>();

        ExamPaper() {
            // Pretend this is slow: reads the template from a database
            System.out.println("  (loading template from database... 2 seconds)");
            university = "Gujarat Technological University";
            maxMarks = 70;
            instructions.add("Attempt all questions.");
            instructions.add("Figures to the right indicate full marks.");
            sections.add(new Section("Q.1 (14 marks)"));
            sections.add(new Section("Q.2 (14 marks)"));
        }

        // Shallow: lists are shared with the original
        ExamPaper shallowCopy() {
            try { return (ExamPaper) super.clone(); }
            catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }

        // Deep: every list and section is copied
        @Override public ExamPaper clone() {
            ExamPaper copy = shallowCopy();
            copy.instructions = new ArrayList<>(instructions);
            copy.sections = new ArrayList<>();
            for (Section s : sections) copy.sections.add(s.clone());
            return copy;
        }

        void print() {
            System.out.println("  " + university + " | " + subject + " | " + date + " | Max " + maxMarks);
            System.out.println("    Instructions: " + instructions);
            for (Section s : sections) System.out.println("    " + s.title + " " + s.questions);
        }
    }

    // Prototype registry: ready-made templates by name
    static class PaperRegistry {
        private final Map<String, ExamPaper> prototypes = new HashMap<>();
        void add(String key, ExamPaper p) { prototypes.put(key, p); }
        ExamPaper get(String key) { return prototypes.get(key).clone(); }    // always hand out a copy
    }

    public static void main(String[] args) {
        System.out.println("Create the template once:");
        ExamPaper template = new ExamPaper();

        System.out.println("\nShallow copy problem:");
        ExamPaper shallow = template.shallowCopy();
        shallow.instructions.add("Use of calculator is NOT allowed.");
        System.out.println("  added an instruction to the COPY, template now has " + template.instructions.size()
                + " instructions  <- template was changed by mistake!");
        template.instructions.remove(2);

        System.out.println("\nDeep copies (fast, no database call):");
        ExamPaper ajt = template.clone();
        ajt.subject = "Advanced Java (3160707)"; ajt.date = "05-12-2026";
        ajt.sections.get(0).questions.add("Explain JDBC architecture.");
        ajt.sections.get(1).questions.add("Write a program using PreparedStatement.");

        ExamPaper dbms = template.clone();
        dbms.subject = "DBMS (3130703)"; dbms.date = "08-12-2026";
        dbms.instructions.add("Draw ER diagrams neatly.");
        dbms.sections.get(0).questions.add("Explain normalization up to BCNF.");

        ajt.print();
        dbms.print();
        System.out.println("  Template is unchanged: sections " + template.sections.get(0).questions + ", "
                + template.instructions.size() + " instructions");

        System.out.println("\nPrototype registry:");
        PaperRegistry registry = new PaperRegistry();
        registry.add("MID-SEM", template);
        ExamPaper midsem = registry.get("MID-SEM");
        midsem.maxMarks = 30; midsem.subject = "Operating Systems"; midsem.date = "15-09-2026";
        midsem.print();
    }
}
