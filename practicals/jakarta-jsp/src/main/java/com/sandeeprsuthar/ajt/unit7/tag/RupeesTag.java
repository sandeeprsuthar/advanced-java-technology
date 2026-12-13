package com.sandeeprsuthar.ajt.unit7.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;

/**
 * J12 - Custom tag  <ajt:rupees amount="125000" words="true"/>
 * Formats money in the Indian system (1,25,000.00) and can also write it in words
 * ("One Lakh Twenty Five Thousand Rupees Only"), as printed on cheques and fee receipts.
 *
 * @author sandeeprsuthar
 */
public class RupeesTag extends SimpleTagSupport {

    private static final String[] ONES = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
    private static final String[] TENS = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

    private double amount;
    private boolean words;

    public void setAmount(double amount) { this.amount = amount; }
    public void setWords(boolean words) { this.words = words; }

    @Override
    public void doTag() throws JspException, IOException {
        String text = "Rs. " + indian(amount);
        if (words) text += " (" + inWords((long) Math.floor(amount)) + " Rupees Only)";
        getJspContext().getOut().write(text);
    }

    /** 12345678.5 -> 1,23,45,678.50 */
    static String indian(double value) {
        String s = String.format("%.2f", Math.abs(value));
        String whole = s.substring(0, s.indexOf('.')), dec = s.substring(s.indexOf('.'));
        StringBuilder out = new StringBuilder();
        int len = whole.length();
        if (len <= 3) out.append(whole);
        else {
            String last3 = whole.substring(len - 3), rest = whole.substring(0, len - 3);
            StringBuilder r = new StringBuilder();
            for (int i = rest.length(); i > 0; i -= 2) r.insert(0, rest.substring(Math.max(0, i - 2), i) + (r.length() > 0 ? "," : ""));
            out.append(r).append(',').append(last3);
        }
        return (value < 0 ? "-" : "") + out + dec;
    }

    static String inWords(long n) {
        if (n == 0) return "Zero";
        StringBuilder sb = new StringBuilder();
        long[] units = {10000000, 100000, 1000, 100};
        String[] names = {"Crore", "Lakh", "Thousand", "Hundred"};
        for (int i = 0; i < units.length; i++) {
            if (n >= units[i]) {
                sb.append(below100((int) (n / units[i]))).append(' ').append(names[i]).append(' ');
                n %= units[i];
            }
        }
        if (n > 0) sb.append(below100((int) n));
        return sb.toString().trim();
    }

    private static String below100(int n) {
        if (n >= 100) return inWords(n);
        return n < 20 ? ONES[n] : (TENS[n / 10] + (n % 10 > 0 ? " " + ONES[n % 10] : ""));
    }
}
