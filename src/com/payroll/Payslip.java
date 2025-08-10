package com.payroll;

public class Payslip {
    public static void generate(Employee e, double salary) {
        System.out.println("\n=== Payslip ===");
        System.out.println("ID: " + e.getId());
        System.out.println("Name: " + e.getName());

        if (e instanceof FullTimeEmployee) {
            System.out.println("Base Salary: ₹" + String.format("%.2f", e.getBaseSalary()));
        } 
        else if (e instanceof PartTimeEmployee) {
            System.out.println("Hourly Rate: ₹" + String.format("%.2f", ((PartTimeEmployee) e).getHourlyRate()));
        }
        else if (e instanceof ContractEmployee) {
            System.out.println("Contract Amount: ₹" + String.format("%.2f", ((ContractEmployee) e).getContractAmount()));
        }

        System.out.println("Net Salary: ₹" + String.format("%.2f", salary));
        System.out.println("================\n");
    }
}
