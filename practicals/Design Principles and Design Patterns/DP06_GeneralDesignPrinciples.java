import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DP06 - Intermediate: Other key design principles, each shown bad vs good.
 *
 *  1. Encapsulation            - hide data, expose behaviour; protect invariants
 *  2. DRY (Don't Repeat Yourself) - one place for each piece of logic
 *  3. KISS (Keep It Simple)    - the simplest code that works
 *  4. Program to an interface  - declare variables by interface type
 *  5. Law of Demeter           - talk only to your direct friends (no a.getB().getC().doX())
 *  6. YAGNI                    - do not build features "just in case"
 *  (Favour composition over inheritance is shown in O06.)
 *
 * @author sandeeprsuthar
 */
public class DP06_GeneralDesignPrinciples {

    // 1) Encapsulation
    static class BadAccount { public double balance; }                  // anyone can set -5000

    static class Account {
        private double balance;
        private final List<String> history = new ArrayList<>();

        void deposit(double amt) {
            if (amt <= 0) throw new IllegalArgumentException("Deposit must be positive");
            balance += amt; history.add("+" + amt);
        }
        void withdraw(double amt) {
            if (amt > balance) throw new IllegalStateException("Insufficient balance");
            balance -= amt; history.add("-" + amt);
        }
        double getBalance()        { return balance; }
        List<String> getHistory()  { return Collections.unmodifiableList(history); }   // no outside edits
    }

    // 2) DRY
    static double badPriceA(double p) { return p + p * 0.18 - (p + p * 0.18) * 0.10; }   // same formula copied
    static double badPriceB(double p) { return p + p * 0.18 - (p + p * 0.18) * 0.10; }   // in two places
    static double withGst(double p)   { return p * 1.18; }
    static double finalPrice(double p) { return withGst(p) * 0.90; }                    // single source of truth

    // 3) KISS
    static boolean isEvenComplicated(int n) { return Integer.toBinaryString(n).endsWith("0") ? true : false; }
    static boolean isEven(int n)            { return n % 2 == 0; }

    // 5) Law of Demeter
    static class Wallet   { private double cash = 500; double getCash() { return cash; } void pay(double a) { cash -= a; } }
    static class Customer {
        private final Wallet wallet = new Wallet();
        Wallet getWallet() { return wallet; }                 // exposes internals (bad use below)
        boolean pay(double amount) {                          // good: customer decides how to pay
            if (wallet.getCash() < amount) return false;
            wallet.pay(amount);
            return true;
        }
    }

    public static void main(String[] args) {
        System.out.println("1) Encapsulation");
        BadAccount bad = new BadAccount();
        bad.balance = -5000;
        System.out.println("   public field allows an invalid balance: " + bad.balance);
        Account acc = new Account();
        acc.deposit(1000);
        try { acc.withdraw(5000); } catch (IllegalStateException e) { System.out.println("   private field + methods block it: " + e.getMessage()); }
        try { acc.getHistory().add("hack"); } catch (UnsupportedOperationException e) { System.out.println("   history cannot be edited from outside"); }

        System.out.println("\n2) DRY: " + badPriceA(1000) + " == " + finalPrice(1000) + " but now the formula lives in one place");

        System.out.println("\n3) KISS: isEven(10) -> " + isEvenComplicated(10) + " vs " + isEven(10) + " (same result, simpler code)");

        System.out.println("\n4) Program to an interface");
        List<String> names = new ArrayList<>();                  // declared as List, not ArrayList
        names.add("Amit");
        names = new java.util.LinkedList<>(names);               // implementation swapped, rest of code unchanged
        System.out.println("   names is now a " + names.getClass().getSimpleName() + ": " + names);

        System.out.println("\n5) Law of Demeter");
        Customer c = new Customer();
        c.getWallet().pay(100);                                   // shopkeeper reaching into the customer's wallet - avoid
        System.out.println("   bad : shop.getWallet().pay(...) -> wallet now " + c.getWallet().getCash());
        System.out.println("   good: customer.pay(1000) -> " + c.pay(1000) + " (the customer handles their own wallet)");

        System.out.println("\n6) YAGNI: build the CSV export the client asked for today,"
                + "\n   not an XML/JSON/PDF plug-in system nobody has requested.");
    }
}
