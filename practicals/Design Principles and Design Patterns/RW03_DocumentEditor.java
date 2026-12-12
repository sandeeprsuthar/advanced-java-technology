import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * RW03 - Real world: A document editor (Google Docs / MS Word style).
 *
 *   Prototype   new documents are cloned from templates (Resume, Letter)
 *   Iterator    walk the document's paragraphs, or only the headings (table of contents)
 *   Decorator   paragraph formatting: bold, italic, highlight - combinable
 *   Adapter     export through a third-party PDF library with a different API
 *   Abstract class + polymorphism  Element -> Heading, Paragraph, ImageElement
 *
 * @author sandeeprsuthar
 */
public class RW03_DocumentEditor {

    // ---------- Elements (abstract class + polymorphism) ----------
    static abstract class Element implements Cloneable {
        abstract String render();
        @Override public Element clone() {
            try { return (Element) super.clone(); } catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }
    }
    static class Heading extends Element {
        String text; final int level;
        Heading(String text, int level) { this.text = text; this.level = level; }
        String render() { return (level == 1 ? "# " : "## ") + text; }
    }
    static class Paragraph extends Element {
        String text;
        Paragraph(String text) { this.text = text; }
        String render() { return text; }
    }
    static class ImageElement extends Element {
        final String file;
        ImageElement(String file) { this.file = file; }
        String render() { return "[image: " + file + "]"; }
    }

    // ---------- Decorators for formatting ----------
    static abstract class Format extends Element {
        protected final Element inner;
        Format(Element inner) { this.inner = inner; }
    }
    static class Bold extends Format      { Bold(Element e) { super(e); }      String render() { return "**" + inner.render() + "**"; } }
    static class Italic extends Format    { Italic(Element e) { super(e); }    String render() { return "_" + inner.render() + "_"; } }
    static class Highlight extends Format { Highlight(Element e) { super(e); } String render() { return "==" + inner.render() + "=="; } }

    // ---------- Document (Prototype + Iterator) ----------
    static class Document implements Cloneable, Iterable<Element> {
        String title; List<Element> elements = new ArrayList<>();
        Document(String title) { this.title = title; }

        Document add(Element e) { elements.add(e); return this; }

        @Override public Document clone() {                       // deep copy
            try {
                Document d = (Document) super.clone();
                d.elements = new ArrayList<>();
                for (Element e : elements) d.elements.add(e.clone());
                return d;
            } catch (CloneNotSupportedException e) { throw new AssertionError(e); }
        }

        public Iterator<Element> iterator() { return elements.iterator(); }

        Iterator<Heading> headings() {                             // custom iterator: headings only
            return new Iterator<Heading>() {
                private int i = advance(0);
                private int advance(int from) { while (from < elements.size() && !(elements.get(from) instanceof Heading)) from++; return from; }
                public boolean hasNext() { return i < elements.size(); }
                public Heading next() { Heading h = (Heading) elements.get(i); i = advance(i + 1); return h; }
            };
        }
    }

    // ---------- Adapter for a third-party PDF library ----------
    static class ThirdPartyPdfLib {                                // incompatible API we cannot change
        private final StringBuilder buf = new StringBuilder();
        void beginPdf(String meta) { buf.append("%PDF-1.7 ").append(meta).append("\n"); }
        void writeLine(byte[] utf8) { buf.append("  ").append(new String(utf8)).append("\n"); }
        String endPdf() { return buf.append("%%EOF").toString(); }
    }

    interface Exporter { String export(Document d); }

    static class MarkdownExporter implements Exporter {
        public String export(Document d) {
            StringBuilder sb = new StringBuilder();
            for (Element e : d) sb.append(e.render()).append("\n");
            return sb.toString();
        }
    }

    static class PdfExporterAdapter implements Exporter {
        public String export(Document d) {
            ThirdPartyPdfLib pdf = new ThirdPartyPdfLib();
            pdf.beginPdf("Title=" + d.title);
            for (Element e : d) pdf.writeLine(e.render().getBytes());
            return pdf.endPdf();
        }
    }

    public static void main(String[] args) {
        // Templates (prototypes) built once
        Document resumeTemplate = new Document("Resume")
                .add(new Heading("Your Name", 1))
                .add(new Paragraph("email | phone | LinkedIn"))
                .add(new Heading("Education", 2))
                .add(new Paragraph("Degree, College, Year"))
                .add(new Heading("Skills", 2))
                .add(new Paragraph("List your skills"));

        // New document = clone + edit
        Document myResume = resumeTemplate.clone();
        myResume.title = "Sandeep_Resume";
        ((Heading) myResume.elements.get(0)).text = "Sandeep R. Suthar";
        ((Paragraph) myResume.elements.get(1)).text = "sandeep@mail.com | 98XXXXXX10 | linkedin.com/in/sandeeprsuthar";
        ((Paragraph) myResume.elements.get(3)).text = "B.E. Computer Engineering, GTU, 2027";
        myResume.elements.set(5, new Bold(new Paragraph("Java, Spring Boot, JDBC, SQL, Git")));
        myResume.add(new Heading("Projects", 2))
                .add(new Highlight(new Italic(new Paragraph("Library Management System - Java + MySQL"))))
                .add(new ImageElement("project-screenshot.png"));

        System.out.println("Template unchanged? first heading = \"" + ((Heading) resumeTemplate.elements.get(0)).text + "\"\n");

        System.out.println("Table of contents (heading iterator):");
        Iterator<Heading> toc = myResume.headings();
        int n = 1;
        while (toc.hasNext()) { Heading h = toc.next(); System.out.println("  " + (h.level == 1 ? "" : "  ") + (n++) + ". " + h.text); }

        System.out.println("\nExport as Markdown:");
        System.out.print(indent(new MarkdownExporter().export(myResume)));

        System.out.println("\nExport as PDF (through the adapter):");
        System.out.println(indent(new PdfExporterAdapter().export(myResume)));
    }

    static String indent(String s) { return "  " + s.replace("\n", "\n  "); }
}
