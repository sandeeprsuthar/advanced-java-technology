import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * R04 - Real world: Bank account with transaction history and UNDO.
 *
 *   Map<String, Account>           accounts by account number
 *   List<Transaction>              full statement (permanent record)
 *   Deque<Transaction> (stack)     undo stack - the last transaction is undone first
 *   EnumMap<Type, Double>          totals per transaction type
 *
 * @author sandeeprsuthar
 */
public class R04_BankTransactions {

    enum Type { DEPOSIT, WITHDRAW, TRANSFER_OUT, TRANSFER_IN, REVERSAL }

    static class Transaction {
        private static int counter = 1000;
        final int id; final Type type; final double amount; final String note;
        Transaction(Type type, double amount, String note) {
            this.id = ++counter; this.type = type; this.amount = amount; this.note = note;
        }
        public String toString() { return String.format("#%d %-12s %9.2f  %s", id, type, amount, note); }
    }

    static class Account {
        final String number, holder;
        private double balance;
        final List<Transaction> statement = new ArrayList<>();
        private final Deque<Transaction> undoStack = new ArrayDeque<>();

        Account(String number, String holder) { this.number = number; this.holder = holder; }

        double getBalance() { return balance; }

        private void record(Transaction t, boolean undoable) {
            statement.add(t);
            if (undoable) undoStack.push(t);
        }

        void deposit(double amt) {
            balance += amt;
            record(new Transaction(Type.DEPOSIT, amt, "Cash deposit"), true);
        }

        boolean withdraw(double amt) {
            if (amt > balance) {
                System.out.println("  x " + holder + ": insufficient balance for " + amt);
                return false;
            }
            balance -= amt;
            record(new Transaction(Type.WITHDRAW, amt, "ATM withdrawal"), true);
            return true;
        }

        void undoLast() {
            Transaction t = undoStack.poll();
            if (t == null) { System.out.println("  Nothing to undo"); return; }
            if (t.type == Type.DEPOSIT) balance -= t.amount; else balance += t.amount;
            record(new Transaction(Type.REVERSAL, t.amount, "Reversal of #" + t.id), false);
            System.out.println("  Undo: reversed #" + t.id + " (" + t.type + ")");
        }
    }

    static class Bank {
        final Map<String, Account> accounts = new HashMap<>();

        Account open(String number, String holder) {
            Account a = new Account(number, holder);
            accounts.put(number, a);
            return a;
        }

        void transfer(String from, String to, double amt) {
            Account a = accounts.get(from), b = accounts.get(to);
            if (a == null || b == null) { System.out.println("  x Invalid account"); return; }
            if (amt > a.getBalance()) { System.out.println("  x Transfer failed: insufficient balance"); return; }
            a.balance -= amt;
            b.balance += amt;
            a.record(new Transaction(Type.TRANSFER_OUT, amt, "To " + b.holder), false);
            b.record(new Transaction(Type.TRANSFER_IN, amt, "From " + a.holder), false);
            System.out.println("  Transferred " + amt + " from " + a.holder + " to " + b.holder);
        }
    }

    static void printStatement(Account a) {
        System.out.println("\nStatement for " + a.holder + " (" + a.number + ")");
        a.statement.forEach(t -> System.out.println("  " + t));
        Map<Type, Double> totals = new EnumMap<>(Type.class);
        for (Transaction t : a.statement) totals.merge(t.type, t.amount, Double::sum);
        System.out.println("  Totals by type : " + totals);
        System.out.printf("  Closing balance: %.2f%n", a.getBalance());
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        Account amit = bank.open("SB-101", "Amit");
        Account neha = bank.open("SB-102", "Neha");

        System.out.println("Activity:");
        amit.deposit(10000);
        amit.withdraw(2500);
        amit.deposit(500);
        amit.undoLast();                    // wrong deposit of 500 reversed
        amit.withdraw(20000);               // fails
        bank.transfer("SB-101", "SB-102", 3000);
        neha.deposit(1000);

        printStatement(amit);
        printStatement(neha);
    }
}
