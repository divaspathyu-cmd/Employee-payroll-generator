package com.payroll;

public class PartTimeEmployee extends Employee {
    private double hourlyRate;

    public PartTimeEmployee(int id, String name, double hourlyRate) {
        super(id, name, 0);
        this.hourlyRate = hourlyRate;
    }

    @Override
    public double calculateSalary(int hoursWorked) {
        double gross = hourlyRate * hoursWorked;
        double deductions = gross * 0.02;
        return gross - deductions;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }
}
