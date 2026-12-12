import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RW04 - Real world: Core banking system.
 *
 *   Abstract class   Account holds balance, history and the common withdraw() steps
 *   Inheritance      SavingsAccount, CurrentAccount, FixedDeposit
 *   Polymorphism     each account has its own withdrawal limit and interest rule
 *   Interfaces       InterestBearing, Overdraftable (abilities, not every account has them)
 *   Factory          AccountFactory.open(type, ...)
 *   Singleton        Bank (one bank object holds all accounts)
 *   Facade           BankingFacade: transfer, month-end processing, mini statement
 *   Observer         SMS alerts on every transaction
 *
 * @author sandeeprsuthar
 */
public class RW04_BankingSystem {

    interface InterestBearing { double monthlyInterest(); }
    interface Overdraftable   { double overdraftLimit(); }
    interface TransactionListener { void onTransaction(Account a, String type, double amount); }

    // ---------- Abstract base ----------
    static abstract class Account {
        final String number, holder;
        protected double balance;
        final List<String> history = new ArrayList<>();
        private final List<TransactionListener> listeners = new ArrayList<>();

        Account(String number, String holder, double opening) { this.number = number; this.holder = holder; this.balance = opening; }

        void addListener(TransactionListener l) { listeners.add(l); }
        protected void record(String type, double amt) {
            history.add(String.format("%-14s %10.2f  bal %10.2f", type, amt, balance));
            for (TransactionListener l : listeners) l.onTransaction(this, type, amt);
        }

        void deposit(double amt) {
            if (amt <= 0) throw new IllegalArgumentException("amount must be positive");
            balance += amt; record("DEPOSIT", amt);
        }

        // Template method: common steps, account-specific limit
        final void withdraw(double amt) {
            if (amt <= 0) throw new IllegalArgumentException("amount must be positive");
            if (amt > available()) throw new IllegalStateException(holder + ": insufficient funds (available " + available() + ")");
            balance -= amt; record("WITHDRAW", amt);
        }
        protected double available() { return balance; }
        abstract String type();
    }

    static class SavingsAccount extends Account implements InterestBearing {
        static final double MIN_BALANCE = 1000;
        SavingsAccount(String n, String h, double o) { super(n, h, o); }
        @Override protected double available() { return balance - MIN_BALANCE; }
        public double monthlyInterest() { return balance * 0.035 / 12; }
        String type() { return "Savings"; }
    }

    static class CurrentAccount extends Account implements Overdraftable {
        CurrentAccount(String n, String h, double o) { super(n, h, o); }
        public double overdraftLimit() { return 50000; }
        @Override protected double available() { return balance + overdraftLimit(); }
        String type() { return "Current"; }
    }

    static class FixedDeposit extends Account implements InterestBearing {
        FixedDeposit(String n, String h, double o) { super(n, h, o); }
        @Override protected double available() { return 0; }            // locked until maturity
        public double monthlyInterest() { return balance * 0.072 / 12; }
        String type() { return "FixedDeposit"; }
    }

    // ---------- Factory ----------
    static class AccountFactory {
        private static int next = 100001;
        static Account open(String type, String holder, double opening) {
            String no = "AC" + next++;
            switch (type) {
                case "SAVINGS": return new SavingsAccount(no, holder, opening);
                case "CURRENT": return new CurrentAccount(no, holder, opening);
                case "FD":      return new FixedDeposit(no, holder, opening);
                default: throw new IllegalArgumentException("Unknown account type");
            }
        }
    }

    // ---------- Singleton ----------
    enum Bank {
        INSTANCE;
        final Map<String, Account> accounts = new LinkedHashMap<>();
        final TransactionListener smsAlert = (a, type, amt) ->
                System.out.printf("      SMS to %s: %s Rs.%.2f on %s, bal Rs.%.2f%n", a.holder, type, amt, a.number, a.balance);

        Account open(String type, String holder, double opening) {
            Account a = AccountFactory.open(type, holder, opening);
            a.addListener(smsAlert);
            accounts.put(a.number, a);
            System.out.println("  Opened " + a.type() + " " + a.number + " for " + holder + " with Rs." + opening);
            return a;
        }
    }

    // ---------- Facade ----------
    static class BankingFacade {
        private final Bank bank = Bank.INSTANCE;

        void transfer(String from, String to, double amt) {
            Account a = bank.accounts.get(from), b = bank.accounts.get(to);
            System.out.println("  transfer Rs." + amt + " " + from + " -> " + to);
            try {
                a.withdraw(amt);
                b.deposit(amt);
            } catch (RuntimeException e) {
                System.out.println("      FAILED: " + e.getMessage());
            }
        }

        void monthEnd() {
            System.out.println("  Month-end interest:");
            for (Account a : bank.accounts.values()) {
                if (a instanceof InterestBearing) {
                    double i = ((InterestBearing) a).monthlyInterest();
                    a.balance += i;
                    a.record("INTEREST", i);
                }
            }
        }

        void miniStatement(String number) {
            Account a = bank.accounts.get(number);
            System.out.println("  Mini statement " + a.number + " (" + a.type() + ", " + a.holder + ")");
            a.history.forEach(h -> System.out.println("    " + h));
        }
    }

    public static void main(String[] args) {
        Bank bank = Bank.INSTANCE;
        Account amit = bank.open("SAVINGS", "Amit", 15000);
        Account shop = bank.open("CURRENT", "Amit Traders", 5000);
        Account fd = bank.open("FD", "Amit", 100000);

        BankingFacade facade = new BankingFacade();
        System.out.println("\nTransactions:");
        facade.transfer(amit.number, shop.number, 4000);
        facade.transfer(shop.number, amit.number, 40000);      // uses overdraft
        facade.transfer(amit.number, shop.number, 60000);      // savings keeps min balance
        facade.transfer(fd.number, amit.number, 500);          // FD is locked

        System.out.println();
        facade.monthEnd();

        System.out.println();
        facade.miniStatement(amit.number);
        facade.miniStatement(shop.number);
    }
}
