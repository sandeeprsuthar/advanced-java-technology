package com.sandeeprsuthar.ajt.unit7.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * J14 - A student's semester result: list of subject rows plus calculated totals.
 * Grade points follow a common 10-point scale (illustrative):
 *   90+ O(10)  80+ A+(9)  70+ A(8)  60+ B+(7)  50+ B(6)  45+ C(5)  40+ P(4)  below 40 F(0)
 *
 * @author sandeeprsuthar
 */
public class ResultBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** One subject line of the marksheet. */
    public static class SubjectRow implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String code, name; private final int credits, internal, external;
        public SubjectRow(String code, String name, int credits, int internal, int external) {
            this.code = code; this.name = name; this.credits = credits; this.internal = internal; this.external = external;
        }
        public String getCode() { return code; }
        public String getName() { return name; }
        public int getCredits() { return credits; }
        public int getInternal() { return internal; }
        public int getExternal() { return external; }
        public int getTotal() { return internal + external; }
        /** External exam needs 24/60 and total 40/100 to pass. */
        public boolean isPassed() { return external >= 24 && getTotal() >= 40; }
        public int getGradePoint() {
            if (!isPassed()) return 0;
            int t = getTotal();
            return t >= 90 ? 10 : t >= 80 ? 9 : t >= 70 ? 8 : t >= 60 ? 7 : t >= 50 ? 6 : t >= 45 ? 5 : 4;
        }
        public String getGrade() {
            switch (getGradePoint()) {
                case 10: return "O"; case 9: return "A+"; case 8: return "A"; case 7: return "B+";
                case 6: return "B"; case 5: return "C"; case 4: return "P"; default: return "F";
            }
        }
    }

    private String enrollment, name, branch;
    private int semester;
    private final List<SubjectRow> subjects = new ArrayList<>();
    private int rank;

    public String getEnrollment() { return enrollment; }
    public void setEnrollment(String enrollment) { this.enrollment = enrollment; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public List<SubjectRow> getSubjects() { return subjects; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public int getTotalMarks() { return subjects.stream().mapToInt(SubjectRow::getTotal).sum(); }
    public int getMaxMarks() { return subjects.size() * 100; }
    public double getPercentage() { return subjects.isEmpty() ? 0 : getTotalMarks() * 100.0 / getMaxMarks(); }
    public int getTotalCredits() { return subjects.stream().mapToInt(SubjectRow::getCredits).sum(); }
    public int getBacklogs() { return (int) subjects.stream().filter(s -> !s.isPassed()).count(); }
    public boolean isPassed() { return getBacklogs() == 0; }

    /** SGPA = sum(credits x grade point) / sum(credits) */
    public double getSgpa() {
        int credits = getTotalCredits();
        if (credits == 0) return 0;
        double points = subjects.stream().mapToDouble(s -> s.getCredits() * s.getGradePoint()).sum();
        return Math.round(points / credits * 100) / 100.0;
    }

    public String getResultClass() {
        if (!isPassed()) return "FAIL (" + getBacklogs() + " backlog" + (getBacklogs() > 1 ? "s" : "") + ")";
        double s = getSgpa();
        return s >= 8.5 ? "First Class with Distinction" : s >= 7 ? "First Class" : s >= 6 ? "Second Class" : "Pass Class";
    }
}
