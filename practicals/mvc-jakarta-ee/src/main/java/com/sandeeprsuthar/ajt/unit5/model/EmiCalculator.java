package com.sandeeprsuthar.ajt.unit5.model;

import java.util.ArrayList;
import java.util.List;

/**
 * P02 - Model for the loan EMI calculator (business logic only, no HTTP and no HTML).
 *
 *   EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
 *   P = principal, r = monthly interest rate, n = number of months
 *
 * @author sandeeprsuthar
 */
public class EmiCalculator {

    /** One row of the repayment schedule. */
    public static class Row {
        private final int month; private final double emi, interest, principal, balance;
        Row(int month, double emi, double interest, double principal, double balance) {
            this.month = month; this.emi = emi; this.interest = interest; this.principal = principal; this.balance = balance;
        }
        public int getMonth() { return month; }
        public double getEmi() { return emi; }
        public double getInterest() { return interest; }
        public double getPrincipal() { return principal; }
        public double getBalance() { return balance; }
    }

    private final double principal, annualRate; private final int months;

    public EmiCalculator(double principal, double annualRate, int months) {
        if (principal <= 0 || annualRate < 0 || months <= 0) throw new IllegalArgumentException("Amount, rate and months must be positive");
        this.principal = principal; this.annualRate = annualRate; this.months = months;
    }

    public double getEmi() {
        double r = annualRate / 12 / 100;
        if (r == 0) return round(principal / months);
        double f = Math.pow(1 + r, months);
        return round(principal * r * f / (f - 1));
    }

    public double getTotalPayment() { return round(getEmi() * months); }
    public double getTotalInterest() { return round(getTotalPayment() - principal); }
    public double getPrincipal() { return principal; }
    public double getAnnualRate() { return annualRate; }
    public int getMonths() { return months; }

    /** First 12 months of the amortisation schedule. */
    public List<Row> getSchedule() {
        List<Row> rows = new ArrayList<>();
        double balance = principal, r = annualRate / 12 / 100, emi = getEmi();
        for (int m = 1; m <= Math.min(12, months); m++) {
            double interest = round(balance * r);
            double princ = round(emi - interest);
            balance = round(Math.max(0, balance - princ));
            rows.add(new Row(m, emi, interest, princ, balance));
        }
        return rows;
    }

    private static double round(double v) { return Math.round(v * 100) / 100.0; }
}
