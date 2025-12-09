package app;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SchoolPaymentSystem {

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name, email, class, section, balance) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getClassName());
            pstmt.setString(5, student.getSection());
            pstmt.setDouble(6, student.getBalance());
            pstmt.executeUpdate();
            System.out.println("Student added successfully.");
            return true;
        } catch (SQLException e) {
            System.out.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    public void makePayment(Payment payment) {
        String insertSQL = "INSERT INTO payments (payment_id, student_id, payment_date, amount) VALUES (?, ?, ?, ?)";
        String updateSQL = "UPDATE students SET balance = balance - ? WHERE student_id = ?";
        String selectSQL = "SELECT balance FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
             PreparedStatement selectStmt = conn.prepareStatement(selectSQL)) {

            conn.setAutoCommit(false);

            // check student exists and balance
            selectStmt.setString(1, payment.getStudentId());
            try (ResultSet rs = selectStmt.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Student not found. Payment aborted.");
                    return;
                }
                double currentBalance = rs.getDouble("balance");
                if (payment.getAmount() <= 0) {
                    System.out.println("Payment amount must be positive.");
                    return;
                }
                if (payment.getAmount() > currentBalance) {
                    System.out.println("Insufficient balance. Payment aborted.");
                    return;
                }
            }

            insertStmt.setString(1, payment.getPaymentId());
            insertStmt.setString(2, payment.getStudentId());
            insertStmt.setTimestamp(3, new Timestamp(payment.getPaymentDate().getTime()));
            insertStmt.setDouble(4, payment.getAmount());
            insertStmt.executeUpdate();

            updateStmt.setDouble(1, payment.getAmount());
            updateStmt.setString(2, payment.getStudentId());
            updateStmt.executeUpdate();

            conn.commit();

            System.out.println("Payment recorded successfully.");

            // generate receipt
            generateReceipt(payment.getStudentId(), payment);

        } catch (SQLException e) {
            System.out.println("Error making payment: " + e.getMessage());
        }
    }

    public double getBalance(String studentId) {
        String sql = "SELECT balance FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                } else {
                    System.out.println("Student not found.");
                    return -1;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving balance: " + e.getMessage());
            return -1;
        }
    }

    public void generateReport() {
        String sql = "SELECT p.payment_id, p.student_id, p.payment_date, p.amount, s.name FROM payments p JOIN students s ON p.student_id = s.student_id ORDER BY p.payment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\nPayment Report:");
            System.out.println("---------------------------------------------------------");
            System.out.printf("%-15s %-12s %-20s %-10s %-20s%n", "Payment ID", "Student ID", "Date", "Amount", "Student Name");
            System.out.println("---------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-15s %-12s %-20s %-10.2f %-20s%n",
                        rs.getString("payment_id"),
                        rs.getString("student_id"),
                        rs.getTimestamp("payment_date"),
                        rs.getDouble("amount"),
                        rs.getString("name"));
            }
        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }

    public List<Student> listAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Student s = new Student(
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getDouble("balance"),
                        rs.getString("email"),
                        rs.getString("class"),
                        rs.getString("section")
                );
                students.add(s);
            }
        } catch (SQLException e) {
            System.out.println("Error listing students: " + e.getMessage());
        }
        return students;
    }

    private void generateReceipt(String studentId, Payment payment) {
        try {
            double remaining = getBalance(studentId);
            String receiptsDir = "receipts";
            File dir = new File(receiptsDir);
            if (!dir.exists()) dir.mkdirs();
            String fileName = receiptsDir + File.separator + "receipt_" + payment.getPaymentId() + ".txt";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
                writer.write("---- Payment Receipt ----\n");
                writer.write("Payment ID: " + payment.getPaymentId() + "\n");
                writer.write("Student ID: " + payment.getStudentId() + "\n");
                writer.write("Date: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(payment.getPaymentDate()) + "\n");
                writer.write(String.format("Amount: %.2f\n", payment.getAmount()));
                writer.write(String.format("Remaining Balance: %.2f\n", remaining));
            }
            System.out.println("Receipt generated: " + fileName);
        } catch (Exception e) {
            System.out.println("Failed to generate receipt: " + e.getMessage());
        }
    }
}