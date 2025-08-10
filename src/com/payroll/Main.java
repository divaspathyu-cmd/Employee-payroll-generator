package com.payroll;

import java.util.Scanner;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EmployeeDAO dao = new EmployeeDAO();

        while (true) {
            System.out.println("\n=== Employee Payroll Menu ===");
            System.out.println("1. Add Employee");
            System.out.println("2. Generate Payslip");
            System.out.println("3. Delete Employee");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
                continue;
            }
            int choice = sc.nextInt();

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter ID: ");
                        int id = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Employee Type (full/part/contract): ");
                        String type = sc.next().trim().toLowerCase();

                        Employee e = null;
                        if (type.equals("full")) {
                            System.out.print("Enter Monthly Base Salary: ");
                            double baseSalary = sc.nextDouble();
                            e = new FullTimeEmployee(id, name, baseSalary);
                        } 
                        else if (type.equals("part")) {
                            System.out.print("Enter Hourly Rate: ");
                            double hourlyRate = sc.nextDouble();
                            e = new PartTimeEmployee(id, name, hourlyRate);
                        } 
                        else if (type.equals("contract")) {
                            System.out.print("Enter Contract Amount: ");
                            double contractAmount = sc.nextDouble();
                            e = new ContractEmployee(id, name, contractAmount);
                        } 
                        else {
                            System.out.println("Invalid employee type.");
                        }
                        if (e != null) dao.addEmployee(e);
                    }
                    case 2 -> {
                        System.out.print("Enter Employee ID: ");
                        int id = sc.nextInt();
                        Employee emp = dao.getEmployeeById(id);
                        if (emp != null) {
                            double salary = 0;
                            if (emp instanceof FullTimeEmployee) {
                                System.out.print("Enter Days Worked (out of 30): ");
                                int days = sc.nextInt();
                                salary = emp.calculateSalary(days);
                            } 
                            else if (emp instanceof PartTimeEmployee) {
                                System.out.print("Enter Hours Worked: ");
                                int hours = sc.nextInt();
                                salary = emp.calculateSalary(hours);
                            }
                            else if (emp instanceof ContractEmployee) {
                                salary = emp.calculateSalary(0);
                            }
                            Payslip.generate(emp, salary);
                        } else {
                            System.out.println("Employee not found.");
                        }
                    }
                    case 3 -> {
                        System.out.print("Enter Employee ID to delete: ");
                        int id = sc.nextInt();
                        dao.deleteEmployee(id);
                    }
                    case 4 -> {
                        System.out.println("Exiting...");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
