package com.payroll;

import java.sql.*;

public class EmployeeDAO {

    public void addEmployee(Employee emp) throws SQLException {
        String sql = "INSERT INTO employees (id, name, baseSalary, hourlyRate, employee_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emp.getId());
            stmt.setString(2, emp.getName());

            if (emp instanceof FullTimeEmployee) {
                stmt.setDouble(3, emp.getBaseSalary());
                stmt.setNull(4, Types.DOUBLE);
                stmt.setString(5, "full");
            } else if (emp instanceof PartTimeEmployee) {
                stmt.setNull(3, Types.DOUBLE);
                stmt.setDouble(4, ((PartTimeEmployee) emp).getHourlyRate());
                stmt.setString(5, "part");
            } else if (emp instanceof ContractEmployee) {
                stmt.setDouble(3, ((ContractEmployee) emp).getContractAmount());
                stmt.setNull(4, Types.DOUBLE);
                stmt.setString(5, "contract");
            } else {
                stmt.setNull(3, Types.DOUBLE);
                stmt.setNull(4, Types.DOUBLE);
                stmt.setString(5, "unknown");
            }

            stmt.executeUpdate();
        }
    }

    public Employee getEmployeeById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String type = rs.getString("employee_type");
                String name = rs.getString("name");

                switch (type.toLowerCase()) {
                    case "full":
                        return new FullTimeEmployee(id, name, rs.getDouble("baseSalary"));
                    case "part":
                        return new PartTimeEmployee(id, name, rs.getDouble("hourlyRate"));
                    case "contract":
                        return new ContractEmployee(id, name, rs.getDouble("baseSalary"));
                    default:
                        return null;
                }
            }
            return null;
        }
    }

    public void deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
