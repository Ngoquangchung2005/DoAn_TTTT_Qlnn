package com.company.internal_management.model;

import jakarta.persistence.*;

@Entity
@Table(name = "salary")
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int employeeId;

    private int leaveDays;

    private double bonus;

    private double totalSalary;
    private String month;

    public Salary() {}

    public Salary(int employeeId, int leaveDays, double bonus, double totalSalary) {
        this.employeeId = employeeId;
        this.leaveDays = leaveDays;
        this.bonus = bonus;
        this.totalSalary = totalSalary;
    }

    // Getter & Setter

    public int getId() { return id; }

    public int getEmployeeId() { return employeeId; }

    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public int getLeaveDays() { return leaveDays; }

    public void setLeaveDays(int leaveDays) { this.leaveDays = leaveDays; }

    public double getBonus() { return bonus; }

    public void setBonus(double bonus) { this.bonus = bonus; }

    public double getTotalSalary() { return totalSalary; }

    public void setTotalSalary(double totalSalary) { this.totalSalary = totalSalary; }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }
}

