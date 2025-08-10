package com.payroll;

public class ContractEmployee extends Employee {
    private static final double DEDUCTION_RATE = 0.10;
    private double contractAmount;

    public ContractEmployee(int id, String name, double contractAmount) {
        super(id, name, 0);
        this.contractAmount = contractAmount;
    }

    @Override
    public double calculateSalary(int ignored) {
        double deductions = contractAmount * DEDUCTION_RATE;
        return contractAmount - deductions;
    }

    public double getContractAmount() {
        return contractAmount;
    }
}
