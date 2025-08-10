package com.payroll;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PayrollGUI extends JFrame {
    private EmployeeDAO dao = new EmployeeDAO();

    public PayrollGUI() {
        setTitle("Payroll System");
        setSize(450, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add Employee", createAddPanel());
        tabs.addTab("View Employee", createViewPanel());
        tabs.addTab("Delete Employee", createDeletePanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createAddPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField baseSalaryField = new JTextField();
        JTextField hourlyRateField = new JTextField();

        String[] types = {"Full", "Part", "Contract"};
        JComboBox<String> typeBox = new JComboBox<>(types);

        typeBox.addActionListener(e -> {
            String selected = (String) typeBox.getSelectedItem();
            if ("Full".equalsIgnoreCase(selected) || "Contract".equalsIgnoreCase(selected)) {
                baseSalaryField.setEnabled(true);
                hourlyRateField.setEnabled(false);
                hourlyRateField.setText("");
            } else if ("Part".equalsIgnoreCase(selected)) {
                baseSalaryField.setEnabled(false);
                baseSalaryField.setText("");
                hourlyRateField.setEnabled(true);
            }
        });

        typeBox.setSelectedIndex(0);
        baseSalaryField.setEnabled(true);
        hourlyRateField.setEnabled(false);

        JButton addBtn = new JButton("Add");

        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Base Salary (Full / Contract):"));
        panel.add(baseSalaryField);
        panel.add(new JLabel("Hourly Rate (Part-Time):"));
        panel.add(hourlyRateField);
        panel.add(new JLabel("Type:"));
        panel.add(typeBox);
        panel.add(new JLabel(""));
        panel.add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                String type = (String) typeBox.getSelectedItem();

                if ("Full".equalsIgnoreCase(type) || "Contract".equalsIgnoreCase(type)) {
                    if (baseSalaryField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter Base Salary / Contract Amount.");
                        return;
                    }
                } else if ("Part".equalsIgnoreCase(type)) {
                    if (hourlyRateField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter Hourly Rate.");
                        return;
                    }
                }

                Employee emp = null;
                switch (type.toLowerCase()) {
                    case "full":
                        emp = new FullTimeEmployee(id, name, Double.parseDouble(baseSalaryField.getText().trim()));
                        break;
                    case "part":
                        emp = new PartTimeEmployee(id, name, Double.parseDouble(hourlyRateField.getText().trim()));
                        break;
                    case "contract":
                        emp = new ContractEmployee(id, name, Double.parseDouble(baseSalaryField.getText().trim()));
                        break;
                    default:
                        JOptionPane.showMessageDialog(this, "Invalid employee type.");
                        return;
                }

                dao.addEmployee(emp);
                JOptionPane.showMessageDialog(this, "Employee added successfully!");

                idField.setText("");
                nameField.setText("");
                baseSalaryField.setText("");
                hourlyRateField.setText("");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for ID and salary/rate.");
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(this, "Database error: " + sqle.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextField idField = new JTextField();
        JButton viewBtn = new JButton("View");
        JTextArea output = new JTextArea();
        output.setEditable(false);

        JPanel top = new JPanel(new GridLayout(1, 3));
        top.add(new JLabel("Employee ID:"));
        top.add(idField);
        top.add(viewBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);

        viewBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                Employee emp = dao.getEmployeeById(id);
                if (emp != null) {
                    double salary = 0;
                    if (emp instanceof FullTimeEmployee) {
                        String input = JOptionPane.showInputDialog(this, "Enter days worked (out of 30):");
                        if (input == null) return;
                        int days = Integer.parseInt(input.trim());
                        salary = emp.calculateSalary(days);
                    } else if (emp instanceof PartTimeEmployee) {
                        String input = JOptionPane.showInputDialog(this, "Enter hours worked:");
                        if (input == null) return;
                        int hours = Integer.parseInt(input.trim());
                        salary = emp.calculateSalary(hours);
                    } else if (emp instanceof ContractEmployee) {
                        salary = emp.calculateSalary(0);
                    }

                    output.setText(
                        "ID: " + emp.getId() +
                        "\nName: " + emp.getName() +
                        "\nType: " + emp.getClass().getSimpleName() +
                        String.format("\nCalculated Salary: ₹%.2f", salary)
                    );
                } else {
                    output.setText("Employee not found.");
                }
            } catch (SQLException ex) {
                output.setText("Database error: " + ex.getMessage());
            } catch (NumberFormatException nfe) {
                output.setText("Please enter valid numeric values.");
            }
        });

        return panel;
    }

    private JPanel createDeletePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));

        JTextField idField = new JTextField();
        JButton deleteBtn = new JButton("Delete");

        panel.add(new JLabel("Employee ID:"));
        panel.add(idField);
        panel.add(new JLabel(""));
        panel.add(deleteBtn);

        deleteBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                dao.deleteEmployee(id);
                JOptionPane.showMessageDialog(this, "Employee deleted!");
                idField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric ID.");
            }
        });

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PayrollGUI().setVisible(true));
    }
}
