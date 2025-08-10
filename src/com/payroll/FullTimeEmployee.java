package com.payroll;

public class FullTimeEmployee extends Employee {
    public FullTimeEmployee(int id, String name, double baseSalary) {
        super(id, name, baseSalary);
    }

    @Override
    public double calculateSalary(int daysWorked) {
        double gross = (baseSalary / 30) * daysWorked;
        double deductions = gross * 0.05;
        return gross - deductions;
    }
}
