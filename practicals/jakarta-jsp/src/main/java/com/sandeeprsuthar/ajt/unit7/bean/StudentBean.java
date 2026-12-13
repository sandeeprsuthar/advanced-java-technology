package com.sandeeprsuthar.ajt.unit7.bean;

import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * J07 - A bean with nested data to practise EL: simple, nested, list, array and map properties.
 *
 * @author sandeeprsuthar
 */
public class StudentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nested bean: ${student.address.city} */
    public static class Address implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String city, state; private final int pin;
        public Address(String city, String state, int pin) { this.city = city; this.state = state; this.pin = pin; }
        public String getCity() { return city; }
        public String getState() { return state; }
        public int getPin() { return pin; }
    }

    private String name = "Sandeep R. Suthar";
    private int semester = 5;
    private double cgpa = 8.45;
    private boolean hostel;
    private Address address = new Address("Nadiad", "Gujarat", 387001);
    private List<String> skills = Arrays.asList("Java", "SQL", "Spring Boot", "Git");
    private int[] semesterMarks = {78, 81, 85, 88, 0};
    private Map<String, Integer> marks = new LinkedHashMap<>();

    public StudentBean() {
        marks.put("AJT", 88);
        marks.put("DBMS", 79);
        marks.put("CN", 72);
        marks.put("SE", 91);
    }

    public String getName() { return name; }
    public int getSemester() { return semester; }
    public double getCgpa() { return cgpa; }
    public boolean isHostel() { return hostel; }
    public Address getAddress() { return address; }
    public List<String> getSkills() { return skills; }
    public int[] getSemesterMarks() { return semesterMarks; }
    public Map<String, Integer> getMarks() { return marks; }
    public String getMiddleName() { return null; }                // to show EL null-safety
}
