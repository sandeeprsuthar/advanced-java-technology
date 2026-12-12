import java.util.Arrays;
import java.util.List;

/**
 * O02 - Basic: Abstract classes.
 *
 * An abstract class is a PARTIAL class: it can have fields, constructors,
 * fully written methods AND abstract methods that subclasses must fill in.
 * It cannot be instantiated with 'new'.
 *
 * Use it when related classes share STATE and COMMON CODE.
 * Real-world: every employee has an id, name and payslip format (shared),
 * but salary is calculated differently for each type.
 *
 * @author sandeeprsuthar
 */
public class O02_AbstractClass {

    static abstract class Employee {
        private static int nextId = 1001;
        protected final int id;
        protected final String name;

        Employee(String name) {                     // abstract classes CAN have constructors
            this.id = nextId++;
            this.name = name;
        }

        abstract double monthlySalary();            // each subclass decides
        abstract String type();

        double pf() { return monthlySalary() * 0.12; }     // shared, can be overridden

        // Template method: fixed format, uses the abstract parts
        final void printPayslip() {
            double gross = monthlySalary();
            System.out.printf("  #%d %-7s %-11s gross %9.2f  PF %8.2f  net %9.2f%n",
                    id, name, type(), gross, pf(), gross - pf());
        }
    }

    static class PermanentEmployee extends Employee {
        private final double basic;
        PermanentEmployee(String name, double basic) { super(name); this.basic = basic; }
        double monthlySalary() { return basic + basic * 0.40 + 2000; }   // basic + HRA + allowance
        String type() { return "Permanent"; }
    }

    static class ContractEmployee extends Employee {
        private final double hourlyRate; private final int hours;
        ContractEmployee(String name, double rate, int hours) { super(name); hourlyRate = rate; this.hours = hours; }
        double monthlySalary() { return hourlyRate * hours; }
        String type() { return "Contract"; }
        @Override double pf() { return 0; }                              // contractors have no PF
    }

    static class Intern extends Employee {
        Intern(String name) { super(name); }
        double monthlySalary() { return 15000; }
        String type() { return "Intern"; }
        @Override double pf() { return 0; }
    }

    static class SalesExecutive extends PermanentEmployee {              // extends a concrete subclass
        private final double sales;
        SalesExecutive(String name, double basic, double sales) { super(name, basic); this.sales = sales; }
        @Override double monthlySalary() { return super.monthlySalary() + sales * 0.02; }   // + 2% commission
        @Override String type() { return "Sales"; }
    }

    public static void main(String[] args) {
        // Employee e = new Employee("X");          // COMPILE error: Employee is abstract
        List<Employee> staff = Arrays.asList(
                new PermanentEmployee("Amit", 40000),
                new ContractEmployee("Neha", 350, 160),
                new Intern("Ravi"),
                new SalesExecutive("Pooja", 30000, 500000));

        System.out.println("PAYROLL - NOV 2026");
        staff.forEach(Employee::printPayslip);

        double total = 0;
        for (Employee e : staff) total += e.monthlySalary();
        System.out.printf("  Total monthly payroll: Rs.%.2f%n", total);
    }
}
